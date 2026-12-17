plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
}

android {
    namespace = "dev.marketkit.studio"
    compileSdk = 37
    defaultConfig {
        applicationId = "dev.marketkit.studio"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = libs.versions.marketkit.get()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions {
        screenshotTests.create("screenshotTest") {
            engineVersion = libs.versions.composeScreenshot.get()
            targetVariants.add("debug")
            dependencies {
                implementation(libs.compose.tooling)
                implementation(libs.compose.screenshot.validation)
            }
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":design-system:components"))
    implementation(libs.activity.compose)
    implementation(libs.compose.preview)
    debugImplementation(libs.compose.tooling)
    testImplementation(libs.test.junit)
    androidTestImplementation(libs.compose.test)
    androidTestImplementation(libs.test.android.junit)
    androidTestImplementation(libs.test.runner)
}
