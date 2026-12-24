plugins {
    kotlin("jvm")
    id("com.gradleup.shadow")
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    implementation(project(":redstone-paper"))
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}

tasks.jar {
    enabled = false
}

tasks.shadowJar {
    archiveFileName = "RedstoneExample-${project.version}.jar"
}

tasks.build {
    dependsOn(tasks.shadowJar)
}