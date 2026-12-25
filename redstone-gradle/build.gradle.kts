import java.util.Properties

plugins {
    `java-gradle-plugin`
    id("com.gradle.plugin-publish") version "2.2.1"
}

val redstoneVersion = Properties()
    .apply { file("../gradle.properties").inputStream().use(::load) }
    .getProperty("redstoneVersion")

group = "io.github.mrjimin"
version = redstoneVersion

repositories {
    gradlePluginPortal()
    mavenCentral()
}

java {
    // Gradle itself may run on an older JDK than the plugins it builds.
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    runtimeOnly("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
    runtimeOnly("org.jetbrains.kotlin:kotlin-allopen:2.4.21")
}

gradlePlugin {
    website = "https://github.com/mrjimin/redstone"
    vcsUrl = "https://github.com/mrjimin/redstone.git"
    plugins {
        create("redstone") {
            id = "io.github.mrjimin.redstone"
            implementationClass = "io.github.mrjimin.redstone.gradle.RedstonePlugin"
            displayName = "Redstone"
            description = "Builds Paper plugins written with the Redstone framework and generates paper-plugin.yml"
            tags = listOf("minecraft", "paper", "kotlin")
        }
    }
}

tasks.processResources {
    val values = mapOf("version" to redstoneVersion)
    inputs.properties(values)
    filesMatching("redstone-gradle.properties") { expand(values) }
}
