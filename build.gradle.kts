plugins {
    kotlin("jvm") version "2.3.0"
    id("com.gradleup.shadow") version "8.3.2"
}

group = "dev.rosalyn"
version = "0.1.0"

repositories {
    mavenLocal()
    mavenCentral()
//    maven("https://jitpack.io/")
    maven("https://mvn.everbuild.org/public/")
}

dependencies {
    implementation("de.articdive:jnoise-pipeline:4.1.0")
    implementation("org.everbuild.blocksandstuff:blocksandstuff-common:1.9.1-SNAPSHOT")
    implementation("org.everbuild.blocksandstuff:blocksandstuff-blocks:1.9.1-SNAPSHOT")
    implementation(project("fluids"))
    compileOnly("dev.flavored:bamboo:1.1.2")
    compileOnly("io.github.honkling.commando:minestom:3.0.5")
    compileOnly("net.minestom:minestom:2026.01.08-1.21.11")
    compileOnly(project("server"))
    compileOnly("dev.hollowcube:polar:1.14.6")
    compileOnly("team.azalea:plugins:0.1.3")
}

tasks.register<Copy>("moveJar") {
    dependsOn("shadowJar")
    val source = file("${layout.buildDirectory.asFile.get().path}/libs/")
    val destination = file("run/plugins/")
    destination.mkdirs()

    from(source) {
        include {
            it.file.name == tasks.shadowJar.get().archiveFileName.get()
        }
    }

    into(destination)
}

tasks.register<JavaExec>("runServer") {
    dependsOn("shadowJar", "moveJar")
    classpath(file("run/server.jar"))
    workingDir(file("run/"))
    standardInput = System.`in`
}

tasks.processResources {
    val props = mapOf("version" to project.version)
    inputs.properties(props)
    filteringCharset = "UTF-8"
    filesMatching("plugin.toml") {
        expand(props)
    }
}

kotlin {
    jvmToolchain(25)
}
