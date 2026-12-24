plugins {
    base
    kotlin("jvm") version "2.4.21" apply false
    id("com.gradleup.shadow") version "9.2.2" apply false
}

tasks.clean {
    delete(layout.projectDirectory.dir("target"))
}

subprojects {
    group = "io.github.mrjimin"
    version = "0.1.0"

    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
    }

    plugins.withType<JavaBasePlugin> {
        tasks.withType<Jar>().configureEach {
            destinationDirectory = layout.projectDirectory.dir("target")
        }

        val copyJars = tasks.register<Copy>("copyJars") {
            from(tasks.withType<Jar>())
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