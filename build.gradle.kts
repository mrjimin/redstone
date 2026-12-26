plugins {
    base
    kotlin("jvm") version "2.4.21" apply false
    id("com.vanniktech.maven.publish") version "0.37.0" apply false
}

tasks.clean {
    delete(layout.projectDirectory.dir("target"))
}

// Separate Gradle build: it downloads IntelliJ IDEA, so `build` does not include it.
tasks.register<Exec>("intellij") {
    group = "build"
    description = "Builds the IntelliJ plugin into target/redstone-intellij.zip"
    val windows = System.getProperty("os.name").startsWith("Windows")
    val wrapper = layout.projectDirectory.file(if (windows) "gradlew.bat" else "gradlew").asFile.absolutePath
    commandLine(wrapper, "-p", "redstone-intellij", "buildPlugin")
}

subprojects {
    group = "io.github.mrjimin"
    version = providers.gradleProperty("redstoneVersion").get()

    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://repo.extendedclip.com/releases/") {
            content { includeGroup("me.clip") }
        }
    }

    plugins.withType<JavaBasePlugin> {
        val pluginJars = tasks.withType<Jar>().matching { it.name == "jar" || it.name == "shadowJar" }
        pluginJars.configureEach {
            destinationDirectory = layout.projectDirectory.dir("target")
        }

        val copyJars = tasks.register<Copy>("copyJars") {
            from(pluginJars)
            into(rootProject.layout.projectDirectory.dir("target"))
        }

        tasks.named("build") {
            dependsOn(copyJars)
        }

        tasks.named<Delete>("clean") {
            delete(layout.projectDirectory.dir("target"))
        }
    }
}