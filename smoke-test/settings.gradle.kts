// An empty project that uses Redstone the way a user does. CI builds it after publishToMavenLocal.
pluginManagement {
    includeBuild("../redstone-gradle")
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "smoke-test"
