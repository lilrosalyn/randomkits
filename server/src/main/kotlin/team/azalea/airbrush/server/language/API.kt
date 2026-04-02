package team.azalea.airbrush.server.language

import cc.ekblad.toml.TomlMapper
import cc.ekblad.toml.tomlMapper
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.minestom.server.entity.Player
import team.azalea.airbrush.server.lib.miniMessage
import team.azalea.airbrush.server.lib.mm
import team.azalea.plugins.Plugin
import kotlin.reflect.KClass
import kotlin.reflect.KProperty1
import kotlin.reflect.typeOf

val languageProviders = mutableMapOf<KClass<out Language>, LanguageProvider<out Language>>()

inline fun <reified T : Language> registerLanguages(plugin: Plugin, vararg resourcePaths: String, mapper: TomlMapper = tomlMapper {}) {
    registerLanguages<T>(*resourcePaths, plugin = plugin, mapper = mapper)
}

inline fun <reified T : Language> registerLanguages(vararg resourcePaths: String, plugin: Plugin? = null, mapper: TomlMapper = tomlMapper {}) {
    val languageProvider = languageProviders.getOrPut(T::class) { LanguageProvider(
        plugin,
        T::class,
        typeOf<T>(),
        resourcePaths.toList()
    ) }

    languageProvider.loadLanguages(mapper)
}

inline fun <reified T : Language> Audience.sendMessage(vararg values: Any, crossinline block: T.() -> String) {
    val klass = T::class
    val provider = languageProviders[klass]

    requireNotNull(provider) { "The language class '${klass.simpleName}' is not registered." }
    @Suppress("UNCHECKED_CAST")
    provider as LanguageProvider<T>

    val fallback = provider.languages["en"]
        ?: provider.languages.values.firstOrNull()

    forEachAudience { audience ->
        val language = when (audience) {
            is Player -> provider.languages[audience.locale.language]
            else -> null
        } ?: fallback

        checkNotNull(language) { "Failed to find a language." }

        val message = block(language)
        val component = translate(message, values.toList())

        audience.sendMessage(component)
    }
}

inline fun <reified T : Language> Audience.getMessage(vararg values: Any, crossinline block: T.() -> String): Component {
    val klass = T::class
    val provider = languageProviders[klass]

    requireNotNull(provider) { "The language class '${klass.simpleName}' is not registered." }
    @Suppress("UNCHECKED_CAST")
    provider as LanguageProvider<T>

    val fallback = provider.languages["en"]
        ?: provider.languages.values.firstOrNull()

    val language = when (this) {
        is Player -> provider.languages[locale.language]
        else -> null
    } ?: fallback

    checkNotNull(language) { "Failed to find a language." }

    val message = block(language)
    return translate(message, values.toList())
}

fun translate(message: String, placeholders: List<Any>): Component {
    var mode: Char? = null
    var message = message
    var i = 0

    base@while (i < message.length) {
        val char = message[i]

        if (char == '{') {
            val start = i++

            if (i >= message.length)
                continue

            if (!message[i].isDigit()) {
                mode = message[i++]

                if (i >= message.length || message[i++] != ':')
                    continue
            }

            if (i >= message.length || !message[i].isDigit())
                continue

            var ref = 0

            while (message[i].isDigit()) {
                ref *= 10
                ref += message[i++].digitToInt()

                if (i >= message.length)
                    continue@base
            }

            if (ref >= placeholders.size)
                continue

            if (message[i] == '}') {
                val placeholder = placeholders[ref]
                var value = if (placeholder is Component)
                    miniMessage.serialize(placeholder)
                else placeholder.toString()

                if (mode == 'l')
                    value = value.lowercase()

                message = message.replaceRange(start, i + 1, value)
                i = start + value.length
            } else if (mode == 'c' && message[i] == ':') { // Plural indicator
                val value = placeholders[ref]

                if (value !is Number)
                    continue

                i++

                if (i >= message.length)
                    continue

                val singular = StringBuilder()
                val plural = StringBuilder()

                while (message[i] != '/') {
                    singular.append(message[i++])

                    if (i >= message.length)
                        continue@base
                }

                i++

                while (message[i] != '}') {
                    plural.append(message[i++])

                    if (i >= message.length)
                        continue@base
                }

                i++
                val replacement = if (value == 1) singular.toString() else plural.toString()
                message = message.replaceRange(start, i, replacement)
                i = start + replacement.length
            }
        } else i++
    }

    return message.mm
}