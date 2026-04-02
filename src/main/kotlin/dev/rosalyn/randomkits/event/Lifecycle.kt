@file:Listener

package dev.rosalyn.randomkits.event

import me.honkling.commando.minestom.event.Listener
import net.minestom.server.entity.Entity
import net.minestom.server.entity.EntityType
import net.minestom.server.entity.ItemEntity
import net.minestom.server.entity.Player
import net.minestom.server.entity.metadata.item.ItemEntityMeta
import net.minestom.server.event.item.ItemDropEvent
import net.minestom.server.event.item.PickupItemEvent
import net.minestom.server.event.player.PlayerSpawnEvent
import net.minestom.server.inventory.TransactionOption
import net.minestom.server.item.ItemStack
import net.minestom.server.item.Material
import org.everbuild.blocksandstuff.common.utils.eyePosition
import java.time.temporal.TemporalUnit
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.toJavaDuration

private fun onSpawn(event: PlayerSpawnEvent) {
    event.player.isAllowFlying = true

    for (itemStack in listOf(ItemStack.of(Material.TNT, 64), ItemStack.of(Material.FLINT_AND_STEEL)))
        event.player.inventory.addItemStack(itemStack)
}

private fun onDropItem(event: ItemDropEvent) {
    val player = event.player
    val itemStack = event.itemStack
    val entity = ItemEntity(itemStack)

    entity.setInstance(player.instance, player.eyePosition())
    entity.setPickupDelay(500.milliseconds.toJavaDuration())
    entity.spawn()
    entity.velocity = player.position.direction().mul(5.0)
}

private fun onPickup(event: PickupItemEvent) {
    val itemStack = event.itemStack
    val player = event.livingEntity as? Player
        ?: return

    val remaining = player.inventory.addItemStack(itemStack, TransactionOption.ALL)
    event.itemEntity.itemStack = remaining
    event.isCancelled = true
}