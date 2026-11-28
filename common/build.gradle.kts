plugins {
    id("multiloader-common")
    id("net.neoforged.moddev")
}

fun prop(name: String): String = project.property(name).toString()

repositories {
    mavenCentral()
}

val main: SourceSet = sourceSets["main"]
main.resources.srcDir("src/generated/resources")

val gametest: SourceSet =
    sourceSets.create("gametest") {
        compileClasspath += main.compileClasspath + main.output
        runtimeClasspath += main.runtimeClasspath + main.output
    }

val datagen: SourceSet =
    sourceSets.create("datagen") {
        compileClasspath += main.compileClasspath + main.output
        runtimeClasspath += main.runtimeClasspath + main.output
    }

neoForge {
    neoFormVersion = prop("neo_form_version")

    parchment {
        minecraftVersion = prop("parchment_minecraft_version")
        mappingsVersion = prop("parchment_mappings_version")
    }

    val accessTransformer = file("src/main/resources/META-INF/accesstransformer.cfg")
    if (accessTransformer.exists()) {
        accessTransformers.from(accessTransformer.absolutePath)
    }

    addModdingDependenciesTo(gametest)
    addModdingDependenciesTo(datagen)
}

val commonJava: Configuration =
    configurations.create("commonJava") {
        isCanBeResolved = false
        isCanBeConsumed = true
    }
val commonResources: Configuration =
    configurations.create("commonResources") {
        isCanBeResolved = false
        isCanBeConsumed = true
    }
val commonGametest: Configuration =
    configurations.create("commonGametest") {
        isCanBeResolved = false
        isCanBeConsumed = true
    }
val commonGametestClasses: Configuration =
    configurations.create("commonGametestClasses") {
        isCanBeResolved = false
        isCanBeConsumed = true
    }
val commonDatagen: Configuration =
    configurations.create("commonDatagen") {
        isCanBeResolved = false
        isCanBeConsumed = true
    }

val gametestJar: TaskProvider<Jar> =
    tasks.register<Jar>("gametestJar") {
        archiveClassifier.set("gametest")
        from(gametest.output)
    }

artifacts {
    add(commonJava.name, file("src/main/java"))
    add(commonResources.name, file("src/main/resources"))
    add(commonResources.name, file("src/generated/resources"))
    add(commonGametest.name, file("src/gametest/java"))
    add(commonDatagen.name, file("src/datagen/java"))
    add(commonGametestClasses.name, gametestJar)
}
