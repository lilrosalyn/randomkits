@file:Listener

package team.azalea.airbrush.server.event

import me.honkling.commando.minestom.event.Listener
import net.minestom.server.MinecraftServer
import net.minestom.server.event.server.ServerListPingEvent
import net.minestom.server.ping.Status
import team.azalea.airbrush.server.lib.ServerProperties
import team.azalea.airbrush.server.lib.mm
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.exists

private val serverIcon = Path.of("server-icon.png")
private val favicon = if (serverIcon.exists()) {
    Files.readAllBytes(serverIcon)
} else byteArrayOf()

private fun onServerListPing(event: ServerListPingEvent) {
    event.status = Status(
        ServerProperties.motd.mm,
        favicon,
        event.status.versionInfo,
        Status.PlayerInfo(
            MinecraftServer.getConnectionManager().onlinePlayers.size,
            ServerProperties.maxPlayers
        ),
        false
    )
}