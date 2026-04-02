package team.azalea.airbrush.server.lib

import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.Style
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.ansi.StyleOps
import org.jetbrains.annotations.Range

class AnsiStyleOps : StyleOps<Style> {
    override fun bold(style: Style) = style.decoration(TextDecoration.BOLD).adapt()
    override fun italics(style: Style) = style.decoration(TextDecoration.ITALIC).adapt()
    override fun underlined(style: Style) = style.decoration(TextDecoration.UNDERLINED).adapt()
    override fun strikethrough(style: Style) = style.decoration(TextDecoration.STRIKETHROUGH).adapt()
    override fun obfuscated(style: Style) = style.decoration(TextDecoration.OBFUSCATED).adapt()
    override fun color(style: Style): @Range(
        from = -1,
        to = 16777215
    ) Int {
        return (style.color() ?: NamedTextColor.WHITE).value()
    }

    override fun font(style: Style): String? {
        return style.font()?.asString()
    }

    private fun TextDecoration.State.adapt(): StyleOps.State {
        return when (this) {
            TextDecoration.State.TRUE -> StyleOps.State.TRUE
            TextDecoration.State.FALSE -> StyleOps.State.FALSE
            TextDecoration.State.NOT_SET -> StyleOps.State.UNSET
        }
    }
}