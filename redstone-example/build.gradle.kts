plugins {
    id("io.github.mrjimin.redstone")
}

redstone {
    database()
}

paper {
    name = "RedstoneExample"
    serverDependencies {
        register("Vault") { required = false }
    }
    permissions {
        register("redstone.reload") { default = "op" }
    }
}

// Inside this repository the Redstone modules come from source instead of Maven Central.
configurations.all {
    resolutionStrategy.dependencySubstitution {
        substitute(module("io.github.mrjimin:redstone-paper")).using(project(":redstone-paper"))
        substitute(module("io.github.mrjimin:redstone-database")).using(project(":redstone-database"))
    }
}
