pluginManagement {
    repositories {
        mavenCentral()
        google()
        gradlePluginPortal()
    }
}

plugins {
    id("com.anatero") version "2.5.0-1"
}

rootProject.name = "anatero-kmp-settings"

include(":settings")

val releaseVersion = providers.fileContents(layout.rootDirectory.file("version.properties")).asText.get()
    .lines().single { it.startsWith("version=") }.substringAfter('=').trim()
gradle.beforeProject { version = releaseVersion }
