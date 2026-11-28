pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "create-lets-automate"

includeBuild("build-logic")

include("common")
include("neoforge")
// TODO(zoe): M10 adds include("fabric"). It targets MC 1.20.1, so it arrives behind a
// Stonecutter branch rather than as a sibling module in this 1.21.1 build.
