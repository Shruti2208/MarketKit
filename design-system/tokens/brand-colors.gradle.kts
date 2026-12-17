import groovy.json.JsonSlurper
import java.io.File
import java.util.Locale
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

object BrandColorKotlin {
    private val brands = listOf("Bloom", "Mono", "Volt")
    private val modes = listOf("light", "dark")
    private val roles = listOf(
        "background", "surface", "subtle", "text", "muted", "action",
        "onAction", "accent", "onAccent", "border", "controlOutline", "error",
    )
    private val rgb = Regex("#[0-9A-Fa-f]{6}")

    fun render(json: File): String {
        val root = try {
            JsonSlurper().parse(json)
        } catch (error: Exception) {
            throw GradleException("Cannot read ${json.name} as JSON.", error)
        }
        val palettes = requireObject(root, json.name, brands)

        return buildString {
            appendLine("// Generated from brand-colors.json by generateBrandColors. Do not edit.")
            appendLine("package dev.marketkit.tokens")
            appendLine()
            appendLine("internal fun MarketKitBrand.generatedBrandColors(dark: Boolean): SemanticColors = when (this) {")
            for (brand in brands) {
                val name = brand.lowercase(Locale.ROOT)
                appendLine("    MarketKitBrand.$brand -> if (dark) ${name}DarkColors else ${name}LightColors")
            }
            appendLine("}")

            for (brand in brands) {
                val appearances = requireObject(palettes[brand], brand, modes)
                for (mode in modes) {
                    val path = "$brand.$mode"
                    val colors = requireObject(appearances[mode], path, roles)
                    val paletteName = brand.lowercase(Locale.ROOT) + mode.replaceFirstChar { it.uppercaseChar() }
                    appendLine()
                    appendLine("private val ${paletteName}Colors = SemanticColors(")
                    for (role in roles) {
                        val value = colors[role]
                        if (value !is String || !rgb.matches(value)) {
                            throw GradleException("$path.$role must be an RGB colour in #RRGGBB format.")
                        }
                        appendLine("    $role = 0x${value.substring(1).uppercase(Locale.ROOT)},")
                    }
                    appendLine(")")
                }
            }
        }
    }

    private fun requireObject(value: Any?, path: String, keys: List<String>): Map<*, *> {
        val map = value as? Map<*, *> ?: throw GradleException("$path must be a JSON object.")
        val missing = keys - map.keys
        val unexpected = map.keys - keys.toSet()
        if (missing.isNotEmpty() || unexpected.isNotEmpty()) {
            val changes = listOfNotNull(
                missing.takeIf { it.isNotEmpty() }?.joinToString(prefix = "missing "),
                unexpected.takeIf { it.isNotEmpty() }?.joinToString(prefix = "unexpected "),
            ).joinToString("; ")
            throw GradleException("Invalid keys in $path ($changes).")
        }
        return map
    }
}

@DisableCachingByDefault(because = "Writes a small checked-in Kotlin file")
abstract class GenerateBrandColors : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val paletteFile: RegularFileProperty

    @get:OutputFile
    abstract val kotlinFile: RegularFileProperty

    @TaskAction
    fun generate() {
        val generated = BrandColorKotlin.render(paletteFile.get().asFile)
        val destination = kotlinFile.get().asFile
        destination.parentFile.mkdirs()
        destination.writeText(generated)
    }
}

@DisableCachingByDefault(because = "Compares two small files and has no outputs")
abstract class CheckBrandColors : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val paletteFile: RegularFileProperty

    // A missing generated file should get the same fix instructions as stale content.
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val kotlinFile: RegularFileProperty

    @TaskAction
    fun checkGeneratedOutput() {
        val expected = BrandColorKotlin.render(paletteFile.get().asFile)
        val actual = kotlinFile.get().asFile.takeIf { it.isFile }?.readText()?.replace("\r\n", "\n")
        if (actual != expected) {
            throw GradleException("Generated brand colours are missing or stale. Run ./gradlew :design-system:tokens:generateBrandColors and commit the generated Kotlin.")
        }
    }
}

val palettes = layout.projectDirectory.file("brand-colors.json")
val generated = layout.projectDirectory.file("src/main/kotlin/dev/marketkit/tokens/GeneratedBrandColors.kt")

val generateBrandColors = tasks.register<GenerateBrandColors>("generateBrandColors") {
    group = "build"
    description = "Generate the Kotlin brand palettes from brand-colors.json."
    paletteFile.set(palettes)
    kotlinFile.set(generated)
}

val checkBrandColors = tasks.register<CheckBrandColors>("checkBrandColors") {
    group = "verification"
    description = "Fail if the checked-in Kotlin brand palettes differ from brand-colors.json."
    paletteFile.set(palettes)
    kotlinFile.set(generated)
    mustRunAfter(generateBrandColors)
}

tasks.named("compileKotlin") { mustRunAfter(generateBrandColors, checkBrandColors) }
tasks.named("check") { dependsOn(checkBrandColors) }
