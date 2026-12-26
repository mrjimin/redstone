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
    testRuntimeOnly("com.mysql:mysql-connector-j:9.7.0")
    testRuntimeOnly("org.mariadb.jdbc:mariadb-java-client:3.5.11")
    testRuntimeOnly("org.postgresql:postgresql:42.7.15")
}

tasks.test {
    useJUnitPlatform()
    jvmArgs("--enable-native-access=ALL-UNNAMED")
    // Without this, Gradle would reuse a result of a run that skipped the database servers.
    inputs.property("databases", providers.environmentVariable("REDSTONE_TEST_DATABASES").orElse(""))
}

mavenPublishing {
    publishToMavenCentral()

    val signingKeys = listOf("signingInMemoryKey", "signing.keyId")
    if (signingKeys.any { providers.gradleProperty(it).isPresent }) {
        signAllPublications()
    }
}
