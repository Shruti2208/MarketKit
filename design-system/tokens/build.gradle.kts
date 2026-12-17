plugins { alias(libs.plugins.kotlin.jvm) }
kotlin { jvmToolchain(17) }
dependencies { testImplementation(libs.test.junit) }

apply(from = "brand-colors.gradle.kts")
