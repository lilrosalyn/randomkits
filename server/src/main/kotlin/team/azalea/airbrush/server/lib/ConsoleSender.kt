package team.azalea.airbrush.server.lib

import net.kyori.adventure.audience.MessageType
import net.kyori.adventure.identity.Identity
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.ComponentIteratorType
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.TranslatableComponent
import net.kyori.ansi.ANSIComponentRenderer
import net.minestom.server.command.ConsoleSender

private val styleOps = AnsiStyleOps()
private val renderer = ANSIComponentRenderer.toString(styleOps)

class ConsoleSender : ConsoleSender() {
    @Suppress("UnstableApiUsage", "Deprecation")
    override fun sendMessage(source: Identity, message: Component, type: MessageType) {
        for (child in message.iterator(ComponentIteratorType.DEPTH_FIRST)) {
            val content = when (child) {
                is TextComponent -> child.content()
                is TranslatableComponent -> child.key()
                else -> continue
            }

            val style = child.style()
            renderer.pushStyle(style)
                .text(content)
                .popStyle(style)
        }

        renderer.complete()
        sendMessage(renderer.asString())
    }
}