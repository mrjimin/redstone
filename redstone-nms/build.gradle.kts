plugins {
    kotlin("jvm")
    `java-library`
    id("com.vanniktech.maven.publish")
}

kotlin {
    jvmToolchain(25)
}

// Code that needs the server itself is in the modules of each version, such as v26_3.
dependencies {
    api(project(":redstone-paper"))
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}

mavenPublishing {
    publishToMavenCentral()

    val signingKeys = listOf("signingInMemoryKey", "signing.keyId")
    if (signingKeys.any { providers.gradleProperty(it).isPresent }) {
        signAllPublications()
    }
}
