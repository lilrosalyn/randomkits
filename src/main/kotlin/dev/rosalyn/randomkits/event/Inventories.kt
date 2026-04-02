@file:Listener

package dev.rosalyn.randomkits.event

import me.honkling.commando.minestom.event.Listener
import net.minestom.server.entity.GameMode
import net.minestom.server.event.inventory.InventoryCloseEvent
import net.minestom.server.inventory.TransactionOption
import net.minestom.server.item.ItemStack

private fun onInventoryClose(event: InventoryCloseEvent) {
    val player = event.player
    val inventory = event.inventory

    if (inventory == player.inventory && player.gameMode != GameMode.CREATIVE) {
        for (slot in 37..40) {
            val itemStack = inventory.getItemStack(slot)

            if (itemStack.isAir)
                continue

            inventory.setItemStack(slot, ItemStack.AIR)
            val remaining = inventory.addItemStack(itemStack, TransactionOption.ALL)
            player.dropItem(remaining)
        }
    }
}