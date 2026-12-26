plugins {
    kotlin("jvm")
    `java-library`
    id("com.vanniktech.maven.publish")
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    api(project(":redstone-paper"))
    paperweight.paperDevBundle("26.3.build.+")
}

mavenPublishing {
    publishToMavenCentral()

    val signingKeys = listOf("signingInMemoryKey", "signing.keyId")
    if (signingKeys.any { providers.gradleProperty(it).isPresent }) {
        signAllPublications()
    }
}
