plugins {
    kotlin("jvm")
    `java-library`
    id("com.vanniktech.maven.publish")
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    api(project(":redstone-core"))
    compileOnlyApi("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")
    compileOnly("me.clip:placeholderapi:2.12.3")

    testImplementation(kotlin("test"))
    testImplementation(kotlin("reflect"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    testImplementation("io.papermc.paper:paper-api:26.3.build.+")
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

mavenPublishing {
    publishToMavenCentral()

    val signingKeys = listOf("signingInMemoryKey", "signing.keyId")
    if (signingKeys.any { providers.gradleProperty(it).isPresent }) {
        signAllPublications()
    }
}
