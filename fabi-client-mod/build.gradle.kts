plugins {
    id("dev.kikugie.loom-back-compat")
}

sc.properties.load(rootProject.file("stonecutter.properties.toml"))
sc.properties.tags(sc.current.project)

val modId = sc.properties["mod.id"]
val modName = sc.properties["mod.name"]
val modGroup = sc.properties["mod.group"]
val modVersion = sc.properties["mod.version"]
val mcVersion = sc.current.version
val mcRange = sc.properties["mod.mc_range"]
val fabricLoader = sc.properties["deps.fabric_loader"]
val fabricApi = sc.properties["deps.fabric_api"]
val javaVer = sc.properties.getAs<Int>("mod.java")

group = modGroup
version = "$modVersion+mc$mcVersion"
base.archivesName.set(modId)

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaVer))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVer)
}

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/") { name = "FabricMC" }
}

dependencies {
    "minecraft"("com.mojang:minecraft:$mcVersion")
    loomx.applyMojangMappings()
    "modImplementation"("net.fabricmc:fabric-loader:$fabricLoader")
    "modImplementation"("net.fabricmc.fabric-api:fabric-api:$fabricApi")
}

tasks.processResources {
    val props = mapOf(
        "id" to modId,
        "name" to modName,
        "version" to project.version.toString(),
        "mc_range" to mcRange,
        "fabric_loader" to fabricLoader,
        "java_ver" to javaVer.toString(),
    )
    inputs.properties(props)
    filesMatching(listOf("fabric.mod.json", "fabiclient.mixins.json")) {
        expand(props)
    }
}

tasks.named<Jar>("jar") {
    from(rootProject.file("../LICENSE")) {
        rename { "${it}_$modId" }
    }
}
