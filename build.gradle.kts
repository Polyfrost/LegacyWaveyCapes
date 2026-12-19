plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    publishing {
        displayName = "{version}"
        versionNumber = "v{version}"
    }
}

dependencies {
    // OneConfig is optional at runtime: the mod checks for it before touching its API
    compileOnly("org.polyfrost.oneconfig:mod-toggles:${polyfrost.prop("deps.oneconfig_mod_toggles")}")
    compileOnly("org.polyfrost.oneconfig:ui:${polyfrost.prop("deps.oneconfig")}") { isTransitive = false }
    compileOnly("org.quiltmc.parsers:json:${polyfrost.prop("deps.quilt_parsers")}")
}
