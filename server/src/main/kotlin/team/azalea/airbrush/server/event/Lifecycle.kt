@file:Listener

package team.azalea.airbrush.server.event

import me.honkling.commando.minestom.event.Listener
import net.kyori.adventure.nbt.BinaryTagIO
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent
import net.minestom.server.event.player.PlayerDisconnectEvent
import team.azalea.airbrush.server.defaultInstance
import team.azalea.airbrush.server.logger
import java.io.File

private fun onJoin(event: AsyncPlayerConfigurationEvent) {
    val player = event.player
    val ip = player.playerConnection.remoteAddress
    event.spawningInstance = defaultInstance
    logger.info("[${ip}] ${player.username} joined the server")

    val file = File("playerData/${player.uuid}.dat")

    if (file.exists()) {
        val compoundTag = BinaryTagIO.reader().readNameless(file.toPath())
        player.tagHandler().updateContent(compoundTag)
    }
}

private fun onLeave(event: PlayerDisconnectEvent) {
    val player = event.player
    val ip = player.playerConnection.remoteAddress
    logger.info("[${ip}] ${player.username} left the server")

    val file = File("playerData/${player.uuid}.dat")

    if (!file.exists())
        file.parentFile.mkdirs()

    val compoundTag = player.tagHandler().asCompound()
    BinaryTagIO.writer().writeNameless(compoundTag, file.toPath())
}