plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
rootProject.name = "redstone"
include("redstone-core")
include("redstone-paper")
include("redstone-example")