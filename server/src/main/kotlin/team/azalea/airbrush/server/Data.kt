package team.azalea.airbrush.server

import net.minestom.server.tag.TagHandler
import net.minestom.server.tag.Taggable

val persistentData = object : Taggable {
    val tagHandler = TagHandler.newHandler()

    override fun tagHandler(): TagHandler {
        return tagHandler
    }
}