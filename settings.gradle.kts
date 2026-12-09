import org.gradle.api.initialization.resolve.RepositoriesMode.FAIL_ON_PROJECT_REPOS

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
    repositoriesMode.set(FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "Xenon Launcher"
include(":app")

// ── Xenon-Commons source toggle ────────────────────────────────────────────────────────────
// Same switch Notes and Todo use: build the library from the local checkout instead of the
// published JitPack artifact so unreleased Commons APIs are visible.
//
//   gradle.properties            xenonCommonsLocal=true|false
//   command line                 ./gradlew :app:assembleDebug -PxenonCommonsLocal=false
//
// The substitution must be explicit: the module publishes as `com.xenon.commons:mylibrary` while
// this app asks for `com.github.Dinico414:Xenon-Commons`, so Gradle's automatic coordinate match
// never fires.
val xenonCommonsLocal = providers.gradleProperty("xenonCommonsLocal")
    .map(String::toBoolean)
    .getOrElse(true)
val xenonCommonsPath = providers.gradleProperty("xenonCommonsPath")
    .getOrElse("D:/Dokumente/GitHub/Xenon-Commons")

if (xenonCommonsLocal) {
    includeBuild(xenonCommonsPath) {
        dependencySubstitution {
            substitute(module("com.github.Dinico414:Xenon-Commons"))
                .using(project(":app:mylibrary"))
        }
    }
}
