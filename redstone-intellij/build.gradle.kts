plugins {
    kotlin("jvm") version "2.4.21"
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "io.github.mrjimin"
version = "1.0.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    intellijPlatform {
        // Built against the oldest supported IDE, so that no newer API slips in. 2025.2 is the first with Java 25.
        // -PidePath="..." builds against an installed IDE instead, for trying the plugin in it.
        val idePath = providers.gradleProperty("idePath")
        if (idePath.isPresent) local(idePath) else intellijIdeaCommunity("2025.2")
        bundledPlugin("com.intellij.java")
    }
}

intellijPlatform {
    buildSearchableOptions = false
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "252"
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
