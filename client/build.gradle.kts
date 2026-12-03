import com.replaymod.gradle.preprocess.PreprocessTask
import gg.essential.gradle.multiversion.excludeKotlinDefaultImpls
import gg.essential.gradle.multiversion.mergePlatformSpecifics
import gg.essential.gradle.util.noServerRunConfigs
import net.fabricmc.loom.LoomGradleExtension
import net.fabricmc.loom.configuration.providers.minecraft.library.LibraryProcessor
import net.fabricmc.loom.configuration.providers.minecraft.library.LibraryProcessorManager
import net.fabricmc.loom.configuration.providers.minecraft.library.processors.LWJGL3UpgradeLibraryProcessor
import net.fabricmc.loom.task.RemapJarTask
import su.plo.crowdin.CrowdinParams
import su.plo.voice.extension.expandMatching
import su.plo.voice.extension.slibPlatform
import java.net.URI

val mainProject = project(":client:${file("../mainProject").readText().trim()}")
val isMainProject = project == mainProject

plugins {
    kotlin("jvm")
    id("gg.essential.multi-version")
    id("gg.essential.defaults")
    id("su.plo.voice.shadow")
    alias(ft.plugins.relocate)
}

if (isMainProject) {
    apply(plugin = "su.plo.crowdin.plugin")
}

group = "$group.client"
base.archivesName.set("plasmovoice-${platform.loaderStr}-${platform.mcVersionStr}")

loom.noServerRunConfigs()

if (platform.mcVersion >= 260100) {
    // todo: remove when https://github.com/FabricMC/fabric-loom/pull/1683 is merged into archloom
    LoomGradleExtension.get(project).libraryProcessors.set(
        LibraryProcessorManager.DEFAULT_LIBRARY_PROCESSORS.map { factory ->
            LibraryProcessorManager.LibraryProcessorFactory { platform, context ->
                val processor = factory.apply(platform, context)
                if (processor !is LWJGL3UpgradeLibraryProcessor) return@LibraryProcessorFactory processor

                object : LibraryProcessor(platform, context) {
                    override fun getApplicationResult() = ApplicationResult.DONT_APPLY
                }
            }
        }
    )
}

// preprocessor's remap doesn't support 2.3.10+ kotlin
configurations["remapKotlinCompilerClasspath"].resolutionStrategy
    .force("org.jetbrains.kotlin:kotlin-compiler-embeddable:2.3.10")

val mixins = mutableListOf("plasmovoice.mixins.json", "slib.mixins.json")

preprocess {
    keywords.putAll(
        keywords.get() + mapOf(
            ".fsh" to PreprocessTask.DEFAULT_KEYWORDS,
            ".vsh" to PreprocessTask.DEFAULT_KEYWORDS,
            ".json5" to PreprocessTask.DEFAULT_KEYWORDS,
        )
    )
}

loom {
    runs {
        getByName("client") {
            programArgs("--username", "GNOME__")
            property("plasmovoice.debug", "true")
        }
    }
}

fletchingTable {
    relocate.configure(sourceSets.main) {
        matching("(*).json5") {
            into("$1.json")
            with(Json5ToJson(jsonIndent = "    "))
        }
    }
}

if (isMainProject) {
    extensions.getByType<CrowdinParams>().apply {
        url = URI.create("https://github.com/plasmoapp/plasmo-voice-crowdin/archive/refs/heads/pv.zip").toURL()
        sourceFileName = "client.json"
        resourceDir = "assets/plasmovoice/lang"
        outputDir = layout.projectDirectory.file("../build/generated/sources/crowdin").asFile
    }
}

val shadowCommon = configurations.create("shadowCommon")

val macHelper = configurations.create("macHelper")
val macHelperZip: String? = providers.gradleProperty("pv.mac.helperZip").orNull
val buildMacHelperLocally = providers.gradleProperty("pv.mac.buildLocal").isPresent ||
        org.gradle.internal.os.OperatingSystem.current().isMacOsX

val mcVersionsRange = project.property("mod.minecraft_versions") as String
val neoForgeVersionRange = project.findProperty("mod.neoforge_version") as String? ?: ""
val fabricApiVersionRange = project.findProperty("mod.fabric_api_version") as String? ?: "*"

fun slibArtifact(): String {
    val mcSlug = project.findProperty("deps.slib") as String? ?: platform.mcVersionStr
    return "$mcSlug-${platform.loaderStr}"
}

repositories {
    mavenLocal()

    maven("https://repo.plasmoverse.com/snapshots")
    maven("https://maven.shedaniel.me/")
    maven("https://maven.nucleoid.xyz/")

    exclusiveContent {
        forRepository {
            maven("https://api.modrinth.com/maven")
        }
        filter {
            includeGroup("maven.modrinth")
        }
    }

    maven {
        name = "Maven for PR #3403" // https://github.com/neoforged/NeoForge/pull/3403
        url = uri("https://prmaven.neoforged.net/NeoForge/pr3403")
        content {
            includeModule("net.neoforged", "neoforge")
            includeModule("net.neoforged", "testframework")
        }
    }
}

dependencies {
    compileOnly(libs.netty)
    implementation(libs.rnnoise.jni)
    implementation(libs.opus.jni)
    implementation(libs.opus.concentus)

    if (platform.isFabric) {
        val fabricApiVersion = project.property("deps.fabric_api") as String
        val fabricPermissionsApiVersion = project.property("deps.fabric_permissions_api") as String
        val clothConfigVersion = project.property("deps.cloth_config") as String
        val modMenuVersion = project.property("deps.modmenu") as String

        fun fabricApiModules(vararg module: String) {
            module.forEach {
                modImplementation(fabricApi.module("fabric-$it", fabricApiVersion))
            }
        }

        fabricApiModules("rendering-v1", "networking-api-v1", "lifecycle-events-v1")

        if (platform.mcVersion < 260100) {
            fabricApiModules("key-binding-api-v1")
        } else {
            fabricApiModules("key-mapping-api-v1")
        }

        val coreProjectFile = project.file("../mainProject")
        val coreProject = coreProjectFile.readText().trim()
        if (coreProject == project.name) {
            modRuntimeOnly("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
        }

        if (fabricPermissionsApiVersion.isNotBlank()) {
            val fabricPermissionsApi = "me.lucko:fabric-permissions-api:$fabricPermissionsApiVersion"
            "include"(fabricPermissionsApi)
            modImplementation(fabricPermissionsApi) {
                isTransitive = false
            }
        }

        modImplementation("me.shedaniel.cloth:cloth-config-fabric:$clothConfigVersion") {
            exclude("net.fabricmc.fabric-api")
        }

        modImplementation("maven.modrinth:modmenu:$modMenuVersion")

        if (platform.mcVersion < 12105) {
            modCompileOnly("maven.modrinth:vulkanmod:0.5.5-fabric,1.21.1")
        }
    }

    val includedProjects = listOf(
        ":api:common",
        ":api:client",
        ":api:server-proxy-common",
        ":api:server",
        ":server:common",
        ":server-proxy-common",
        ":common",
        ":protocol",
        ":macos:protocol"
    )

    includedProjects.forEach {
        implementation(project(it))
        shadowCommon(project(it))
    }

    shadowCommon(libs.rnnoise.jni)

    if (macHelperZip != null) {
        macHelper(files(macHelperZip))
    } else if (buildMacHelperLocally) {
        macHelper(project(path = ":macos:helper", configuration = "macHelperBundle"))
    }

    // slib
    slibPlatform(
        slibArtifact(),
        libs.versions.slib.get(),
        { module, action ->
            modApi(module) {
                isTransitive = false
                action.execute(this)
            }
        }
    ) { name, action -> shadowCommon(name) { action.execute(this) } }
}

tasks {
    java {
        withSourcesJar()
    }

    processResources {
        from(macHelper) {
            into("natives/macos")
            rename { "helper.zip" }
        }

        if (platform.mcVersion >= 12102) {
            exclude("assets/plasmovoice/shaders/core/*.json")
        }

        if (platform.mcVersion !in 12102..12104) {
            exclude("assets/plasmovoice/shaders/*.json")
        }

        filesMatching(listOf("**/*.vsh", "**/*.fsh")) {
            filter { line ->
                val trimmed = line.trimStart()
                line.takeUnless { trimmed.startsWith("//#") || trimmed.startsWith("//$$") }
            }
        }

        expandMatching(
            listOf("META-INF/neoforge.mods.toml"),
            "version" to version,
            "neoForgeVersion" to neoForgeVersionRange,
            "mcVersions" to mcVersionsRange,
            "mixins" to mixins.joinToString("\n[[mixins]]\nconfig=") { "\"$it\"" }.removeSurrounding("\""),
            "iconKey" to if (platform.mcVersion >= 260300) "iconFile" else "logoFile",
        )

        expandMatching(
            listOf("fabric.mod.json"),
            "version" to version,
            "fabricDependencyName" to if (platform.mcVersion >= 260100) "fabric-api" else "fabric",
            "fabricApiVersion" to fabricApiVersionRange,
            "mcVersions" to mcVersionsRange,
            "mixins" to mixins.joinToString(", ") { "\"$it\"" }.removeSurrounding("\""),
        )

        if (isMainProject) {
            dependsOn("crowdinDownload")
        } else {
            dependsOn(mainProject.tasks.findByName("crowdinDownload") as Any)
        }
    }

    if (isMainProject) {
        findByName("preprocessResources")?.dependsOn("crowdinDownload")
    } else {
        findByName("preprocessResources")?.dependsOn(mainProject.tasks.findByName("crowdinDownload") as Any)
    }

    jar {
        mergePlatformSpecifics()
        excludeKotlinDefaultImpls()
    }

    shadowJar {
        configurations = listOf(shadowCommon)

        if (platform.mcVersion >= 260100) {
            exclude("fabric.mod.json")

            rootSpec.from(zipTree(jar.get().archiveFile)) {
                include("fabric.mod.json")
                include("META-INF/jars/**")
            }
        }

        dependencies {
            relocate("gg.essential.universal", "su.plo.voice.universal")

            exclude(dependency("org.slf4j:slf4j-api"))

            if (platform.isNeoForge) {
                exclude("fabric.mod.json")
            } else {
                exclude("pack.mcmeta")
                exclude("META-INF/neoforge.mods.toml")
            }
        }
    }

    if (platform.mcVersion < 260100) {
        val remapJar = named<RemapJarTask>("remapJar") {
            dependsOn(shadowJar)
            inputFile.set(shadowJar.get().archiveFile)
            archiveClassifier.set("remapped")
        }

        named("copyJarToRootProject") {
            dependsOn(remapJar)
        }
    } else {
        named("copyJarToRootProject") {
            dependsOn(shadowJar)
        }
    }
}
