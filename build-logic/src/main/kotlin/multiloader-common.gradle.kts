import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    `java-library`
}

fun prop(name: String): String = project.property(name).toString()

// Every module in this build is named after what it targets, so the module name is the
// loader name. Gradle uses it to tell the common (vanilla-only) variant apart from a
// loader variant when one module depends on another.
val loaderName: String = project.name
val loaderAttribute: Attribute<String> = Attribute.of("io.github.mcgradleconventions.loader", String::class.java)

description = prop("mod_description")

base {
    archivesName.set("${prop("mod_id")}-${project.name}-${prop("minecraft_version")}")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(prop("java_version").toInt()))
    }
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.named<Jar>("jar") {
    manifest {
        attributes(
            mapOf(
                "Specification-Title" to prop("mod_name"),
                "Specification-Vendor" to prop("mod_author"),
                "Specification-Version" to archiveVersion.get(),
                "Implementation-Title" to project.name,
                "Implementation-Version" to archiveVersion.get(),
                "Implementation-Vendor" to prop("mod_author"),
                "Built-On-Minecraft" to prop("minecraft_version"),
            ),
        )
    }
}

val expandProps: Map<String, String> = mapOf(
    "version" to project.version.toString(),
    "group" to project.group.toString(),
    "minecraft_version" to prop("minecraft_version"),
    "minecraft_version_range" to prop("minecraft_version_range"),
    "neoforge_version" to prop("neoforge_version"),
    "neoforge_version_range" to prop("neoforge_version_range"),
    "neoforge_loader_version_range" to prop("neoforge_loader_version_range"),
    "create_version" to prop("create_version"),
    "mod_name" to prop("mod_name"),
    "mod_author" to prop("mod_author"),
    "mod_id" to prop("mod_id"),
    "mod_namespace" to prop("mod_namespace"),
    "license" to prop("license"),
    "credits" to prop("credits"),
    "description" to prop("mod_description"),
    "java_version" to prop("java_version"),
)

tasks.named<ProcessResources>("processResources") {
    // Placeholders keeping otherwise-empty source dirs in git, e.g. src/generated/resources
    // before the first datagen run.
    exclude(".gitkeep")

    // A literal newline inside a JSON string is invalid, so values going into JSON files
    // get theirs escaped. TOML's triple-quoted strings take them as they are.
    val jsonExpandProps = expandProps.mapValues { (_, value) -> value.replace("\n", "\\\\n") }

    filesMatching(listOf("META-INF/neoforge.mods.toml")) { expand(expandProps) }
    filesMatching(listOf("pack.mcmeta", "fabric.mod.json", "*.mixins.json")) { expand(jsonExpandProps) }

    inputs.properties(expandProps)
}

listOf("apiElements", "runtimeElements", "sourcesElements").forEach { variant ->
    configurations.named(variant) {
        attributes { attribute(loaderAttribute, loaderName) }
    }
}

sourceSets.configureEach {
    listOf(compileClasspathConfigurationName, runtimeClasspathConfigurationName).forEach { name ->
        configurations.named(name) {
            attributes { attribute(loaderAttribute, loaderName) }
        }
    }
}

// The gametest and datagen source sets are not wired into `build` by the loader plugins, so
// a signature change in main can leave them broken without anything failing. Compile them as
// part of `check`. Deferred because the source sets are declared in each module's own build
// script, after this plugin is applied.
afterEvaluate {
    listOf("gametestClasses", "datagenClasses").forEach { name ->
        if (tasks.findByName(name) != null) {
            tasks.named("check") { dependsOn(name) }
        }
    }
}
