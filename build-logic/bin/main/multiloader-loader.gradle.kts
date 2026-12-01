import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    id("multiloader-common")
}

// A loader module compiles common's sources into its own jar rather than depending on
// common's jar, so one self-contained jar ships per loader. `compileOnly(common)` is only
// there to give the IDE a resolvable reference to common's classes.
val commonProject: Project = project(":common")
val loaderAttribute: Attribute<String> = Attribute.of("io.github.mcgradleconventions.loader", String::class.java)

val commonJava: Configuration = configurations.create("commonJava") {
    isCanBeResolved = true
    isCanBeConsumed = false
}
val commonResources: Configuration = configurations.create("commonResources") {
    isCanBeResolved = true
    isCanBeConsumed = false
}

val commonForIde = dependencies.project(path = commonProject.path)
commonForIde.attributes {
    attribute(loaderAttribute, "common")
}

dependencies {
    add("compileOnly", commonForIde)
    add(commonJava.name, dependencies.project(path = commonProject.path, configuration = "commonJava"))
    add(commonResources.name, dependencies.project(path = commonProject.path, configuration = "commonResources"))
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(commonJava)
    source(commonJava.asFileTree.matching { include("**/*.java") })
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(commonResources)
    from(commonResources)
}

tasks.named<Jar>("sourcesJar") {
    dependsOn(commonJava, commonResources)
    from(commonJava, commonResources)
}
