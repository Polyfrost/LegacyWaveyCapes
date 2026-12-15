plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.fabric.loom)
    alias(libs.plugins.ploceus)
    alias(libs.plugins.mod.publish)
}

ploceus.setIntermediaryGeneration(2)

group = "org.polyfrost"
version = libs.versions.waveycapes.get()

repositories {
    mavenCentral()
    maven("https://maven.cloverclient.com/releases")
    maven("https://maven.legacyfabric.net/")
    maven("https://repo.polyfrost.org/releases")
}

dependencies {
    minecraft(libs.minecraft)
    mappings(libs.legacy.yarn)

    modImplementation(libs.devauth.fabric)
    modImplementation(libs.fabric.loader)
    compileOnly(libs.oneconfig.mod.toggles)
    compileOnly(libs.oneconfig.ui) { isTransitive = false }
    compileOnly(libs.quilt.parsers.json)

    ploceus.dependOsl(libs.versions.osl.get())
}

tasks.processResources {
    inputs.property("version", project.version)

    filesMatching(listOf("fabric.mod.json")) {
        expand(mapOf("version" to version))
    }
}

kotlin {
    jvmToolchain(25)
}

loom {
    runs.named("client") {
        ideConfigGenerated(true)
        runDir("run")

        jvmArguments.add("-Ddevauth.enabled=true")
        jvmArguments.add("-Ddevauth.account=main")
    }
}

publishMods {
    val modrinthToken = providers.gradleProperty("publish.modrinth.token")
        .orElse(providers.gradleProperty("modrinth.token"))

    file = tasks.remapJar.flatMap { it.archiveFile }
    displayName = project.version.toString()
    version = "v${project.version}"
    changelog = rootProject.file("CHANGELOG.md").takeIf { it.exists() }?.readText() ?: "No changelog provided."
    type = if ("beta" in project.version.toString()) BETA else STABLE
    modLoaders.add("ornithe")
    dryRun = !modrinthToken.isPresent

    modrinth {
        projectId = "Hmd9emlf"
        accessToken = modrinthToken
        minecraftVersions.add("1.8.9")
        environment = CLIENT_ONLY
        requires("osl")
    }
}