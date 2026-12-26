pluginManagement {
    includeBuild("redstone-gradle")
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "redstone"

include("redstone-core", "redstone-paper", "redstone-database", "redstone-nms", "redstone-test", "redstone-example")

// The server code of each version is inside redstone-nms.
include("redstone-nms-v26_3")
project(":redstone-nms-v26_3").projectDir = file("redstone-nms/v26_3")
