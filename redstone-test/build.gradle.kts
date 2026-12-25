plugins {
    kotlin("jvm")
    `java-library`
    id("com.vanniktech.maven.publish")
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    api(project(":redstone-paper"))
    api("org.mockbukkit.mockbukkit:mockbukkit-v26.3:4.134.1")
    api("org.junit.jupiter:junit-jupiter-api:6.1.3")
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
}

mavenPublishing {
    publishToMavenCentral()

    val signingKeys = listOf("signingInMemoryKey", "signing.keyId")
    if (signingKeys.any { providers.gradleProperty(it).isPresent }) {
        signAllPublications()
    }
}
