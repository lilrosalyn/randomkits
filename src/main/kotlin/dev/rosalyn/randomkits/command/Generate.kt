@file:Command("generate")

package dev.rosalyn.randomkits.command

import me.honkling.commando.minestom.command.Command
import dev.rosalyn.randomkits.prepareInstance
import net.minestom.server.MinecraftServer
import net.minestom.server.entity.Player
import team.azalea.airbrush.server.defaultInstance
import java.util.concurrent.CompletableFuture

private fun generate(sender: Player) {
    val instanceManager = MinecraftServer.getInstanceManager()
    val instance = instanceManager.createInstanceContainer()
    prepareInstance(instance)
    defaultInstance = instance

    val oldInstance = sender.instance
    val futures = mutableListOf<CompletableFuture<*>>()

    for (player in oldInstance.players)
        futures += player.setInstance(instance)

    CompletableFuture.allOf(*futures.toTypedArray())
        .thenRun {
            MinecraftServer.getInstanceManager().unregisterInstance(oldInstance)
        }
}