package team.azalea.airbrush.server.lib

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.Tag
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags

val primaryColor = TextColor.color(200, 130, 224)
val secondaryColor = TextColor.color(244, 212, 255)

val errorPrimaryColor = TextColor.color(255, 110, 110)
val errorSecondaryColor = TextColor.color(255, 127, 110)

val miniMessage = MiniMessage.builder()
    .tags(TagResolver.resolver(
        StandardTags.defaults(),
        TagResolver.resolver("p", Tag.styling(primaryColor)),
        TagResolver.resolver("s", Tag.styling(secondaryColor)),
        TagResolver.resolver("redp", Tag.styling(errorPrimaryColor)),
        TagResolver.resolver("reds", Tag.styling(errorSecondaryColor)),
    ))
    .build()

val String.mm: Component
    get() = miniMessage.deserialize(this)
        .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE)