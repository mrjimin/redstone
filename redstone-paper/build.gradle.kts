plugins {
    kotlin("jvm")
    `java-library`
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    api(project(":redstone-core"))
    implementation(kotlin("reflect"))
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}