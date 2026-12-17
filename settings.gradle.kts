pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "marketkit-android"
include(":apps:store", ":apps:studio", ":design-system:tokens", ":design-system:foundation", ":design-system:components")

include(":tooling:lint")
