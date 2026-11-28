plugins {
    id("multiloader-loader")
    id("net.neoforged.moddev")
}

fun prop(name: String): String = project.property(name).toString()

repositories {
    maven("https://maven.createmod.net") {
        name = "Create"
        content {
            includeGroupAndSubgroups("com.simibubi")
            includeGroupAndSubgroups("net.createmod")
            includeGroupAndSubgroups("dev.engine-room")
        }
    }
    // Create pulls in Registrate MC1.21-1.3.0+67, which tterrag's own maven does not
    // carry (it stops at 1.20). The devOS snapshots repo is where the 1.21 builds live.
    maven("https://mvn.devos.one/snapshots") {
        name = "devOS"
        content { includeGroupAndSubgroups("com.tterrag") }
    }
    exclusiveContent {
        forRepository {
            maven("https://api.modrinth.com/maven") { name = "Modrinth" }
        }
        filter { includeGroup("maven.modrinth") }
    }
    mavenCentral()
}

val commonProject: Project = project(":common")

val commonGametest: Configuration = configurations.create("commonGametest") { isCanBeResolved = true }
val commonGametestClasses: Configuration = configurations.create("commonGametestClasses") { isCanBeResolved = true }
val commonDatagen: Configuration = configurations.create("commonDatagen") { isCanBeResolved = true }

val main: SourceSet = sourceSets["main"]

val gametest: SourceSet = sourceSets.create("gametest") {
    compileClasspath += main.compileClasspath + main.output
    runtimeClasspath += main.runtimeClasspath + main.output
}

val datagen: SourceSet = sourceSets.create("datagen") {
    compileClasspath += main.compileClasspath + main.output
    runtimeClasspath += main.runtimeClasspath + main.output
}

dependencies {
    // Create brings Registrate, Ponder and Flywheel in transitively from its own POM.
    implementation("com.simibubi.create:create-1.21.1:${prop("create_version")}")

    // Dev-runtime only: the Let's Do mods this build tests against. runtimeOnly rather
    // than implementation so their classes are not on the compile classpath — an
    // Integration is only allowed to reference them by id, tag and recipe type.
    // TODO(zoe): add vinery, bakery, candlelight, brewery, meadow, herbalbrews once each
    // milestone needs it, so `runClient` starts with only what is being worked on.
    runtimeOnly("maven.modrinth:lets-do-farm-charm:${prop("farm_charm_version")}")
    runtimeOnly("maven.modrinth:architectury-api:${prop("architectury_version")}")
    runtimeOnly("maven.modrinth:lets-do-foundation:${prop("lets_do_foundation_version")}")

    add(commonGametest.name, dependencies.project(path = commonProject.path, configuration = "commonGametest"))
    add(commonGametestClasses.name, dependencies.project(path = commonProject.path, configuration = "commonGametestClasses"))
    add(commonDatagen.name, dependencies.project(path = commonProject.path, configuration = "commonDatagen"))
}

gametest.compileClasspath += commonGametestClasses

tasks.named<JavaCompile>("compileGametestJava") {
    dependsOn(commonGametest)
    source(commonGametest.asFileTree.matching { include("**/*.java") })
}

tasks.named<JavaCompile>("compileDatagenJava") {
    dependsOn(commonDatagen)
    source(commonDatagen.asFileTree.matching { include("**/*.java") })
}

neoForge {
    version = prop("neoforge_version")

    parchment {
        minecraftVersion = prop("parchment_minecraft_version")
        mappingsVersion = prop("parchment_mappings_version")
    }

    val accessTransformer = commonProject.file("src/main/resources/META-INF/accesstransformer.cfg")
    if (accessTransformer.exists()) {
        accessTransformers.from(accessTransformer.absolutePath)
    }

    runs {
        configureEach {
            systemProperty("neoforge.enabledGameTestNamespaces", prop("mod_namespace"))
            disableIdeRun()
        }
        create("client") {
            client()
            gameDirectory.set(file("runs/client"))
            programArguments.addAll("--username", "Player")
        }
        create("client2") {
            client()
            gameDirectory.set(file("runs/client2"))
            programArguments.addAll("--username", "Watcher")
        }
        create("server") {
            server()
            gameDirectory.set(file("runs/server"))
            programArgument("--nogui")
        }
        create("gametest") {
            type.set("gameTestServer")
            gameDirectory.set(file("runs/gametest"))
        }
        create("data") {
            // data(), not clientData(): the split client/server data generators arrived after
            // 1.21.1, and NeoForge 21.1 accepts only [client, data, gameTestServer, server, junit].
            data()
            gameDirectory.set(file("runs/data"))
            // Generated data is loader-agnostic, so it lands in common and every loader
            // ships it through the commonResources configuration.
            programArguments.addAll(
                "--mod", prop("mod_id"), "--all",
                "--output", commonProject.file("src/generated/resources").absolutePath,
                "--existing", commonProject.file("src/main/resources").absolutePath,
            )
        }
    }

    mods {
        create(prop("mod_id")) {
            sourceSet(main)
            sourceSet(gametest)
            sourceSet(datagen)
        }
    }
}

// dev-world/ is committed, runs/ is not, so the world has to be copied in. It never
// overwrites an existing save: in-game changes are not silently destroyed.
tasks.register<Copy>("installDevWorld") {
    group = "minecraft"
    description = "Copies dev-world/ into runs/client/saves/dev, unless a save is already there."

    from(rootProject.file("dev-world")) {
        exclude("README.md")
    }
    into(file("runs/client/saves/dev"))
    onlyIf { !file("runs/client/saves/dev/level.dat").exists() }
}
