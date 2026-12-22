pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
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

rootProject.name = "RotaryLauncher"
include(":app")
include(":core:model")
include(":core:data")
include(":core:apps")
include(":core:ui")
include(":feature:home")
include(":feature:dial")
include(":feature:search")
include(":feature:notepad")
include(":feature:gestures")
include(":feature:settings")
