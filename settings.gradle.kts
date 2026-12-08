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
        maven("https://jitpack.io")
    }
}
rootProject.name = "Hermes"
include(":app")

includeBuild("../forma") {
    dependencySubstitution {
        substitute(module("net.meekorah.forma:forma-core")).using(project(":forma-core"))
        substitute(module("net.meekorah.forma:forma-theme")).using(project(":forma-theme"))
        substitute(module("net.meekorah.forma:forma-components")).using(project(":forma-components"))
        substitute(module("net.meekorah.forma:forma-screens")).using(project(":forma-screens"))
        substitute(module("net.meekorah.forma:forma-provider")).using(project(":forma-provider"))
    }
}
