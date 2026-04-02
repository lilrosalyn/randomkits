package team.azalea.airbrush.server.language

import cc.ekblad.toml.TomlMapper
import cc.ekblad.toml.model.TomlValue
import cc.ekblad.toml.serialization.from
import cc.ekblad.toml.tomlMapper
import cc.ekblad.toml.util.InternalAPI
import team.azalea.airbrush.server.logger
import team.azalea.plugins.Plugin
import java.io.File
import kotlin.io.outputStream
import kotlin.reflect.KClass
import kotlin.reflect.KType

class LanguageProvider<T : Language>(
    val plugin: Plugin?,
    val languageClass: KClass<T>,
    val type: KType,
    val resourcePaths: List<String>
) {
    val languages = mutableMapOf<String, T>()

    @OptIn(InternalAPI::class)
    fun loadLanguages(mapper: TomlMapper = tomlMapper {}) {
        for (resourcePath in resourcePaths) {
            val name = resourcePath.substringAfterLast('/').removeSuffix(".toml")
            val root = plugin?.dataFolder ?: File(".")
            val file = root.resolve("lang/$name.toml")

            if (!file.exists()) {
                file.parentFile.mkdirs()

                val inputStream = languageClass.java.getResourceAsStream(resourcePath)
                val outputStream = inputStream?.let { file.outputStream() }

                if (inputStream == null) {
                    logger.warn("Failed to find language at resource path '$resourcePath'")
                    return
                }

                inputStream.copyTo(outputStream!!)
                inputStream.close()
                outputStream.close()
            }

            val language = mapper.decode<T>(type, TomlValue.from(file.toPath()))
            languages[name] = language
        }
    }
}
