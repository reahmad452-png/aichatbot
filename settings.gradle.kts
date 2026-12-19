pluginManagement {
    repositories {
        // Reachable mirror for Google Maven / Maven Central / plugin-portal artifacts.
        // Kept first so plugin resolution does not stall on dl.google.com when it is
        // blocked; coordinates and versions are unchanged.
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
        // Reachable mirror for Google Maven/Maven Central artifacts. Keeping it
        // first avoids false "artifact not found" cache entries when dl.google.com
        // is blocked or times out; coordinates and versions remain unchanged.

        google()
        mavenCentral()
        maven(url = "https://maven.myket.ir")
        maven(url = "https://jitpack.io") {
            content { includeGroup("cz.adaptech.tesseract4android") }
        }

    }
}

rootProject.name = "Mokeb-Ai"
include(":app")
include(":smollm")
include(":core:common")
include(":core:domain")
include(":core:ai")
include(":core:database")
include(":core:data")
include(":core:design")
include(":core:latex")
include(":core:markdown")
include(":core:ui")
include(":core:chat")
include(":core:learning-ui")
include(":feature:chat")
include(":feature:health")
include(":feature:learning")
include(":feature:learning-practice")
include(":feature:learning-chat")
include(":feature:settings")
include(":feature:models")
include(":feature:library")
include(":macrobenchmark")
