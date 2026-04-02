@file:Command("stop", permission = "airbrush.stop")

package team.azalea.airbrush.server.command

import me.honkling.commando.minestom.command.Command
import net.minestom.server.MinecraftServer
import net.minestom.server.command.CommandSender
import team.azalea.airbrush.server.lib.mm
import kotlin.concurrent.thread
import kotlin.system.exitProcess

private fun stop(sender: CommandSender, reason: String = "Server is stopping.") {
    for (player in MinecraftServer.getConnectionManager().onlinePlayers)
        player.kick(reason.mm)

    thread {
        Thread.sleep(1000)
        MinecraftServer.stopCleanly()
        Thread.sleep(500)
        exitProcess(0)
    }
}