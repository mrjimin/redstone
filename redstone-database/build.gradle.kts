plugins {
    kotlin("jvm")
    `java-library`
    id("com.vanniktech.maven.publish")
}

kotlin {
    jvmToolchain(25)
}

val exposedVersion = "1.6.1"
val hikariVersion = "7.1.0"

dependencies {
    api(project(":redstone-paper"))
    compileOnlyApi("org.jetbrains.exposed:exposed-core:$exposedVersion")
    compileOnlyApi("org.jetbrains.exposed:exposed-jdbc:$exposedVersion")
    compileOnlyApi("org.jetbrains.exposed:exposed-dao:$exposedVersion")
    compileOnly("com.zaxxer:HikariCP:$hikariVersion")
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")

    testImplementation(kotlin("stdlib"))
    testImplementation(kotlin("reflect"))
    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    testImplementation("org.jetbrains.exposed:exposed-core:$exposedVersion")
    testImplementation("org.jetbrains.exposed:exposed-jdbc:$exposedVersion")
    testImplementation("org.jetbrains.exposed:exposed-dao:$exposedVersion")
    testImplementation("com.zaxxer:HikariCP:$hikariVersion")
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testRuntimeOnly("org.xerial:sqlite-jdbc:3.53.2.0")
}

tasks.test {
    useJUnitPlatform()
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

mavenPublishing {
    publishToMavenCentral()

    val signingKeys = listOf("signingInMemoryKey", "signing.keyId")
    if (signingKeys.any { providers.gradleProperty(it).isPresent }) {
        signAllPublications()
    }
}
