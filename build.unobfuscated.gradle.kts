plugins {
    id("maven-publish")
    id("mod-plugin")
    id("net.fabricmc.fabric-loom")
    id("com.github.hierynomus.license")
    id("com.replaymod.preprocess")
}

version = fullProjectVersionName
group = modMavenGroup

repositories {
    fun strictMaven(url: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) }
        filter {
            groups.forEach {
                @Suppress("UnstableApiUsage")
                includeGroupAndSubgroups(it)
                @Suppress("UnstableApiUsage")
                includeGroupAndSubgroups("$it.*")
            }
        }
    }
    strictMaven("https://maven.fallenbreath.me/releases")
    strictMaven("https://maven.fabricmc.net")
    strictMaven("https://maven.shedaniel.me/")
    strictMaven("https://raw.githubusercontent.com/Aton-Kish/mcmod/maven")
    strictMaven("https://cursemaven.com", "curse.maven")
    strictMaven("https://api.modrinth.com/maven", "maven.modrinth")
    strictMaven("https://maven.nucleoid.xyz/releases", "eu.pb4")
    strictMaven("https://maven.terraformersmc.com/releases", "com.terraformersmc")
    strictMaven("https://jitpack.io")
}

dependencies {
    minecraft("com.mojang:minecraft:${prop("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${prop("loader_version")}")

    // Implementation Mods
    implementation("net.fabricmc.fabric-api:fabric-api:${prop("fabric_api_version")}")
    implementation("com.terraformersmc:modmenu:${prop("modmenu_version")}")

    implementation("me.fallenbreath:conditional-mixin-fabric:${prop("conditionalmixin_version")}")?.let { include(it) }
    compileOnly("com.google.code.findbugs:jsr305:3.0.2")
}

if (System.getenv("JITPACK") == "true") {
    base.archivesName.set("$modArchivesBaseName-mc$mcVersion")
} else {
    base.archivesName.set(modArchivesBaseName)
}

loom {
    accessWidenerPath.set(file("quickshulker.accesswidener"))

    val commonVmArgs = listOf("-Dmixin.debug.export=true", "-Dmixin.debug.verbose=true", "-Dmixin.env.remapRefMap=true")
    val commonProgramArgs = listOf("--width", "1280", "--height", "720", "--username", "ShulkerDev")

    @Suppress("Deprecation")
    runs {
        named("client") {
            generateRunConfig.set(true)
            jvmArguments.set(commonVmArgs)
            programArguments.set(commonProgramArgs)
            runDir("../../run/client")
        }
        named("server") {
            runDir("../../run/server")
        }
    }
}

// https://github.com/hierynomus/license-gradle-plugin
license {
    // use "gradle licenseFormat" to apply license headers
    header = rootProject.file("HEADER.txt")
    include("**/*.java")
	exclude("**/lib/**") // vendored jankson keeps its own notice
    skipExistingHeaders = true

    // Two-line SPDX header instead of the 24-line MIT block; the full text lives in LICENSE and is copied into the
    // jar. Detection patterns match those two lines so an existing header is recognised, not duplicated.
    headerDefinitions {
        register("DOUBLESLASH_STYLE") {
            firstLine = ""
            beforeEachLine = "// "
            endLine = System.lineSeparator()
            afterEachLine = ""
            skipLinePattern = null
            firstLineDetectionPattern = "\\s*// SPDX-License-Identifier:.*$"
            lastLineDetectionPattern = "\\s*// Copyright .*$"
            allowBlankLines = false
            isMultiline = false
            padLines = false
        }
    }
    mapping(mapOf("java" to "DOUBLESLASH_STYLE"))
}
tasks.named("classes") {
    dependsOn(tasks.named("licenseFormatMain"))
}
tasks.named("testClasses") {
    dependsOn(tasks.named("licenseFormatTest"))
}

publishing {
    publications {
        register("mavenJava", MavenPublication::class) {
            from(components["java"])
            artifactId = "${prop("minecraft_version")}"
            version = modVersion
        }
    }

    // See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
    repositories {
        mavenLocal()
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/unperage/unpers-quickshulker")
            credentials {
                username = System.getenv("GH_USERNAME")
                password = System.getenv("GH_TOKEN")
            }
        }
    }
}
