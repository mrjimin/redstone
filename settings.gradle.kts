pluginManagement {
    includeBuild("redstone-gradle")
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "redstone"

include("redstone-core", "redstone-paper", "redstone-database", "redstone-nms", "redstone-test", "redstone-example")
