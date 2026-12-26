plugins {
    id("io.github.mrjimin.redstone")
}

redstone {
    nms()
    database()
    language = "ko_kr"
    test()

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
        substitute(module("io.github.mrjimin:redstone-nms")).using(project(":redstone-nms"))
        substitute(module("io.github.mrjimin:redstone-nms-v26_3")).using(project(":redstone-nms-v26_3"))
        substitute(module("io.github.mrjimin:redstone-test")).using(project(":redstone-test"))
    }
}
