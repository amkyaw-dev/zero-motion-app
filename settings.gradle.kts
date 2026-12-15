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

rootProject.name = "zero-motion-app"

include(":app")

// core layers
include(":core:core-common")
include(":core:core-model")
include(":core:core-media")
include(":core:core-animation")
include(":core:core-engine")
include(":core:core-subtitle")
include(":core:core-import")
include(":core:core-export")
include(":core:core-storage")

// feature layers
include(":feature:feature-editor")
include(":feature:feature-subtitle")
include(":feature:feature-projects")
include(":feature:feature-export")

// design system
include(":ui")