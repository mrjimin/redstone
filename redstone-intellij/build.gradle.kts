plugins {
    kotlin("jvm") version "2.4.21"
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "io.github.mrjimin"
version = "0.6.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

kotlin {
    jvmToolchain(21)
}

fun installedIde(): String {
    val candidates = listOf(
        "/Applications/IntelliJ IDEA.app",
        "${System.getProperty("user.home")}/Applications/IntelliJ IDEA.app",
    )
    return candidates.firstOrNull { File(it).exists() } ?: candidates.first()
}

dependencies {
    intellijPlatform {
        // Builds against the IDE installed on this Mac. Override with -PidePath=...
        local(providers.gradleProperty("idePath").orElse(provider { installedIde() }))
        bundledPlugin("com.intellij.java")
    }
}

intellijPlatform {
    buildSearchableOptions = false
    pluginConfiguration {
        ideaVersion {
            untilBuild = provider { null }
        }
    }
}

// The plugin zip always lands at <project root>/target/redstone-intellij.zip
val copyPlugin = tasks.register<Copy>("copyPlugin") {
    from(tasks.named("buildPlugin"))
    into(layout.projectDirectory.dir("../target"))
    rename { "redstone-intellij.zip" }
}

tasks.named("buildPlugin") {
    finalizedBy(copyPlugin)
}

// Only needed for Marketplace releases. The keys come from the environment, never from a file in the project.
tasks.signPlugin {
    certificateChain.set(providers.environmentVariable("CERTIFICATE_CHAIN"))
    privateKey.set(providers.environmentVariable("PRIVATE_KEY"))
    password.set(providers.environmentVariable("PRIVATE_KEY_PASSWORD"))
    finalizedBy("copySignedPlugin")
}

tasks.register<Copy>("copySignedPlugin") {
    from(tasks.named("signPlugin"))
    into(layout.projectDirectory.dir("../target"))
    rename { "redstone-intellij-signed.zip" }
}

tasks.publishPlugin {
    token.set(providers.environmentVariable("PUBLISH_TOKEN"))
}
