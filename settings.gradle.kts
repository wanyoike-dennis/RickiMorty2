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

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "RickiMorty2"

include(":app")

include(":core:common")
include(":core:designsystem")
include(":core:network")
include(":core:database")
include(":core:testing")

include(":domain:model")
include(":domain:repository")
include(":domain:usecase")

include(":data:remote")
include(":data:local")
include(":data:mapper")
include(":data:repository")

include(":feature:home")
include(":feature:characters")
include(":feature:characterdetails")
include(":feature:locations")
include(":feature:episodes")
include(":feature:favourites")
include(":feature:settings")
