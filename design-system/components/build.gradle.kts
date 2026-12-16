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
