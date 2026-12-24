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

tasks.processResources {
    val values = mapOf("version" to project.version, "kotlinVersion" to "2.4.21", "coroutinesVersion" to "1.11.0")
    inputs.properties(values)
    filesMatching("plugin.yml") { expand(values) }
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
