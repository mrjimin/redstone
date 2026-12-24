plugins {
    id("io.github.mrjimin.redstone")
}

version = "1.0.0"

repositories {
    mavenLocal()
}

redstone {
    database("sqlite")
}

paper {
    name = "SmokeTest"
    serverDependencies {
        register("Vault") { required = false }
    }
}
