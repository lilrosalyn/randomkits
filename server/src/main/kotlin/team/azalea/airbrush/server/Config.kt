package team.azalea.airbrush.server

import cc.ekblad.toml.decode
import cc.ekblad.toml.tomlMapper
import java.io.File

lateinit var serverToml: ServerToml; private set

data class ServerToml(
    val port: Int,
    val developmentEnvironment: Boolean
)

fun loadServerToml() {
    val file = File("server.toml")
    val mapper = tomlMapper {}

    if (!file.exists()) {
        val inputStream = ServerToml::class.java.getResourceAsStream("/" + file.name)!!
        val outputStream = file.outputStream()
        inputStream.copyTo(outputStream)
        inputStream.close()
        outputStream.close()
    }

    serverToml = mapper.decode(file.toPath())
}