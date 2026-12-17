import com.android.build.api.artifact.ScopedArtifact
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import com.android.build.api.variant.ScopedArtifacts
import org.gradle.api.file.Directory
import org.gradle.api.file.RegularFile
import org.jetbrains.kotlin.abi.tools.AbiFilters
import org.jetbrains.kotlin.abi.tools.AbiTools

buildscript {
    repositories { mavenCentral() }
    dependencies {
        // Use the same Kotlin version to compile the components and read their binary signatures.
        val kotlinVersion = project.extensions.getByType<VersionCatalogsExtension>()
            .named("libs").findVersion("kotlin").get().requiredVersion
        classpath("org.jetbrains.kotlin:abi-tools:$kotlinVersion")
    }
}

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose)
}

android {
    namespace = "dev.marketkit.components"
    compileSdk = 37
    defaultConfig {
        minSdk = 26
        buildConfigField("String", "MARKETKIT_VERSION", "\"${libs.versions.marketkit.get()}\"")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

android.defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

dependencies {
    api(project(":design-system:foundation"))
    implementation(libs.compose.preview)
    debugImplementation(libs.compose.tooling)
    debugImplementation(libs.compose.test.manifest)
    androidTestImplementation(libs.compose.test)
    androidTestImplementation(libs.test.android.junit)
    androidTestImplementation(libs.test.runner)
}

// Turn the compiled classes into a text list of the signatures apps can call.
@DisableCachingByDefault(because = "Reads and dumps a small set of compiled classes")
abstract class DumpComponentApi : DefaultTask() {
    @get:Classpath
    abstract val jars: ListProperty<RegularFile>

    @get:Classpath
    abstract val directories: ListProperty<Directory>

    @get:OutputFile
    abstract val dumpFile: RegularFileProperty

    @TaskAction
    fun dump() {
        val classFiles = directories.get().flatMap { directory ->
            directory.asFile.walkTopDown().filter { it.isFile && it.extension == "class" }.toList()
        }
        val filters = AbiFilters(
            includedClasses = emptySet(),
            // These generated helpers are implementation details of this library.
            excludedClasses = setOf(
                "dev.marketkit.components.BuildConfig",
                "dev.marketkit.components.ComposableSingletons**",
            ),
            includedAnnotatedWith = emptySet(),
            excludedAnnotatedWith = emptySet(),
        )
        val signature = StringBuilder()
        AbiTools.getInstance().printJvmDump(signature, jars.get().map { it.asFile } + classFiles, filters)
        check(signature.isNotBlank()) { "The release component API dump is empty." }
        dumpFile.get().asFile.apply {
            parentFile.mkdirs()
            writeText(signature.toString().trimEnd() + "\n")
        }
    }
}

// Compare the current signatures with the baseline stored in Git and show any differences.
@DisableCachingByDefault(because = "Compares two small files and has no outputs")
abstract class CheckComponentApi : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val baseline: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val current: RegularFileProperty

    @TaskAction
    fun compare() {
        val reference = baseline.get().asFile
        if (!reference.isFile) {
            throw GradleException("Missing API baseline. Run ./gradlew :design-system:components:updateComponentApi.")
        }

        val diff = AbiTools.getInstance().filesDiff(reference, current.get().asFile) ?: return
        throw GradleException(
            "The public component API differs from api/components.api. Review the signature changes. " +
                "For an intentional change, run ./gradlew :design-system:components:updateComponentApi.\n$diff",
        )
    }
}

val dumpComponentApi = tasks.register<DumpComponentApi>("dumpComponentApi") {
    dumpFile.set(layout.buildDirectory.file("component-api/components.api"))
}

// Use the library’s own release classes so dependencies and debug code stay out of the baseline.
extensions.configure<LibraryAndroidComponentsExtension> {
    onVariants(selector().withBuildType("release")) { variant ->
        variant.artifacts.forScope(ScopedArtifacts.Scope.PROJECT)
            .use(dumpComponentApi)
            .toGet(ScopedArtifact.CLASSES, DumpComponentApi::jars, DumpComponentApi::directories)
    }
}

// Updating the file in Git is a separate command for intentional changes after review.
val updateComponentApi = tasks.register<Copy>("updateComponentApi") {
    group = "verification"
    description = "Update the shared component library's committed API baseline."
    from(dumpComponentApi.flatMap { it.dumpFile })
    into(layout.projectDirectory.dir("api"))
}

val checkComponentApi = tasks.register<CheckComponentApi>("checkComponentApi") {
    group = "verification"
    description = "Check the compiled release component API against the committed baseline."
    baseline.set(layout.projectDirectory.file("api/components.api"))
    current.set(dumpComponentApi.flatMap { it.dumpFile })
    mustRunAfter(updateComponentApi)
}

tasks.named("check") { dependsOn(checkComponentApi) }
