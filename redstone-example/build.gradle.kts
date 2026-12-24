plugins {
    id("io.github.mrjimin.redstone")
}

redstone {
    pluginName = "RedstoneExample"
    softDepend("Vault")
    database()
}

// Inside this repository the Redstone modules come from source instead of Maven Central.
configurations.all {
    resolutionStrategy.dependencySubstitution {
        substitute(module("io.github.mrjimin:redstone-paper")).using(project(":redstone-paper"))
        substitute(module("io.github.mrjimin:redstone-database")).using(project(":redstone-database"))
    }
}
