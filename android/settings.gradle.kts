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

rootProject.name = "FF-ESPORTS-STUDIO"

// Phase 0 modules only. Other modules from docs/01-architecture.md
// (core:common, core:network, core:database, core:renderer, data, domain,
// feature:auth, feature:admin, ...) are added in the phase that needs them.
include(":app")
include(":core:design")
include(":feature:home")
