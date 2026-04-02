plugins {
    kotlin("jvm") version "2.3.0"
    id("com.gradleup.shadow") version "8.3.2"
}

group = "team.azalea.airbrush"
version = rootProject.version

val jarName = "$name.jar"

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://jitpack.io/")
    maven("https://repo.hypera.dev/snapshots/")
}

dependencies {
    implementation("net.minestom:minestom:2026.01.08-1.21.11")
    implementation("team.azalea:plugins:0.1.3")
    implementation("io.github.honkling.commando:minestom:3.0.4")
    implementation("com.github.honkling:4koma-regex:1.3.0")
    implementation("ch.qos.logback:logback-core:1.5.8")
    implementation("ch.qos.logback:logback-classic:1.5.8")
    implementation("net.kyori:adventure-text-minimessage:4.22.0")
    implementation("net.kyori:adventure-text-serializer-ansi:4.22.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("dev.flavored:bamboo:1.1.2")
    implementation("org.spongepowered:configurate-core:4.2.0")
    implementation("org.spongepowered:configurate-hocon:4.2.0")
    implementation("dev.hollowcube:polar:1.14.6")
    implementation(kotlin("reflect"))
    implementation("com.h2database:h2:2.1.214")
    implementation("dev.lu15:luckperms-minestom:5.5-SNAPSHOT") {
        exclude(group = "net.minestom", module = "minestom-snapshots")
        exclude(group = "org.spongepowered", module = "configurate-core")
    }
}

tasks.jar {
    manifest {
        attributes("Main-Class" to "team.azalea.airbrush.server.MainKt")
    }
}

tasks.build {
    dependsOn("shadowJar")
}

tasks.shadowJar {
    finalizedBy("copyJar")
    archiveFileName.set(jarName)
}

tasks.register<Copy>("copyJar") {
    val sourceDir = file("${layout.buildDirectory.asFile.get().path}/libs")
    val destinationDir = rootProject.file("run")

    destinationDir.mkdirs()

    from(sourceDir) {
        include { details ->
            details.file.name == jarName
        }
    }

    into(destinationDir)
}

kotlin {
    jvmToolchain(25)
}