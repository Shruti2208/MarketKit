plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
}

android {
    namespace = "dev.marketkit.store"
    compileSdk = 37
    defaultConfig {
        applicationId = "dev.marketkit.store"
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
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":design-system:components"))
    lintChecks(project(":tooling:lint"))
    implementation(libs.activity.compose)
    implementation(libs.compose.preview)
    debugImplementation(libs.compose.tooling)
    testImplementation(libs.test.junit)
    androidTestImplementation(libs.compose.test)
    androidTestImplementation(libs.test.android.junit)
    androidTestImplementation(libs.test.runner)
}

dependencies {
    implementation(libs.lifecycle.compose)
    implementation(libs.viewmodel.compose)
    implementation(libs.navigation.compose)
}
