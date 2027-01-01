plugins {
    id("maven-publish")
    id("com.github.hierynomus.license") version "0.16.1" apply false
    id("net.fabricmc.fabric-loom") version "1.19.7" apply false
    id("net.fabricmc.fabric-loom-remap") version "1.19.7" apply false
    id("com.replaymod.preprocess") version "c5abb4fb12"
    id("org.glavo.gradle-wrapper-neo") version "0.2.0"
}

preprocess {
    strictExtraMappings = false

    // 自 3.3.4 起只维护 1.21.11 至 26.4（1.21.1 ~ 1.21.10 不再构建）
    val mc12111     = createNode("1.21.11", 1_21_11,    "official")
    val mc260102    = createNode("26.1.2",  26_01_02,   "official")
    val mc260200    = createNode("26.2",    26_02_00,   "official")
    val mc260300    = createNode("26.3",    26_03_00,   "official")
    val mc260400    = createNode("26.4",    26_04_00,   "official")

    mc12111     .link(  mc260102,   file("mappings/mapping-1.21.11-26.1.2.txt"))
    mc260102    .link(  mc260200,   file("mappings/mapping-26.1.2-26.2.txt"))
    mc260200    .link(  mc260300,   file("mappings/mapping-26.2-26.3.txt"))
    mc260300    .link(  mc260400,   file("mappings/mapping-26.3-26.4.txt"))

    // See https://github.com/Fallen-Breath/fabric-mod-template/blob/1d72d77a1c5ce0bf060c2501270298a12adab679/build.gradle#L55-L63
    for (node in getNodes()) {
        findProject(node.project)
            ?.ext
            ?.set("mcVersion", node.mcVersion)
    }
}

tasks.register("buildAndGather") {
    subprojects {
        dependsOn(tasks.named("build"))
    }
    doFirst {
        println("Gathering builds")
        val buildLibs = { p: Project -> p.layout.buildDirectory.dir("libs").get().asFile.toPath() }
        delete(fileTree(buildLibs(rootProject)) { include("*") })
        subprojects {
            copy {
                from(buildLibs(project)) {
                    include("*.jar")
                    exclude("*-dev.jar", "*-sources.jar", "*-shadow.jar")
                }
                into(buildLibs(rootProject))
                duplicatesStrategy = DuplicatesStrategy.INCLUDE
            }
        }
    }
}
