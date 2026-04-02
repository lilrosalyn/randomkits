@file:Listener

package team.azalea.airbrush.server.event

import me.honkling.commando.minestom.event.Listener
import net.minestom.server.event.player.PlayerChatEvent
import net.minestom.server.event.player.PlayerCommandEvent
import team.azalea.airbrush.server.logger

private fun onChat(event: PlayerChatEvent) {
    val player = event.player
    logger.info("${player.username}: ${event.rawMessage}")
}

private fun onCommand(event: PlayerCommandEvent) {
    val player = event.player
    logger.info("${player.username} executed /${event.command}")
}