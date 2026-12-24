plugins {
    kotlin("jvm")
    `java-library`
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    api(project(":redstone-core"))
    api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")

    implementation(kotlin("reflect"))
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}