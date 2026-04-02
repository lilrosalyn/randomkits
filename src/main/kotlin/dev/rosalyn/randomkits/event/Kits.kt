@file:Listener

package dev.rosalyn.randomkits.event

import me.honkling.commando.minestom.event.Listener
import net.minestom.server.component.DataComponents
import net.minestom.server.entity.EquipmentSlot
import net.minestom.server.entity.Player
import net.minestom.server.event.player.PlayerRespawnEvent
import net.minestom.server.event.player.PlayerSpawnEvent
import net.minestom.server.inventory.TransactionOption
import net.minestom.server.item.ItemStack
import net.minestom.server.item.Material.*
import net.minestom.server.item.Material
import net.minestom.server.item.component.EnchantmentList
import net.minestom.server.item.enchant.Enchantment
import net.minestom.server.registry.RegistryKey

private fun onSpawn(event: PlayerSpawnEvent) {
    provideKit(event.player)
}

private fun onRespawn(event: PlayerRespawnEvent) {
    provideKit(event.player)
}

private fun provideKit(player: Player) {
    val inventory = player.inventory
    val hotbarItems = mutableListOf<ItemStack>()

    hotbarItems += ItemStack.of(pickMaterial(
        IRON_SWORD, DIAMOND_SWORD, NETHERITE_SWORD, IRON_AXE, DIAMOND_AXE, NETHERITE_AXE
    )).withEnchantment(Enchantment.SHARPNESS, 1)

    hotbarItems += ItemStack.of(pickMaterial(BOW, CROSSBOW)).let {
        if (it.material() == BOW)
            it.withEnchantment(Enchantment.POWER, 1)
        else if (Math.random() >= 0.5)
            it.withEnchantment(Enchantment.QUICK_CHARGE, 2)
        else it.withEnchantment(Enchantment.PIERCING, 1)
    }

    hotbarItems += ItemStack.of(pickMaterial(IRON_PICKAXE, DIAMOND_PICKAXE, NETHERITE_PICKAXE))
        .withEnchantment(Enchantment.EFFICIENCY, 1)

    hotbarItems += ItemStack.of(pickMaterial(COOKED_CHICKEN, COOKED_BEEF, GOLDEN_CARROT), 16)

    // todo: special item

    hotbarItems += ItemStack.of(pickMaterial(COBBLESTONE, OAK_PLANKS), 64)
    hotbarItems += ItemStack.of(pickMaterial(COBBLESTONE, OAK_PLANKS), 64)

    hotbarItems += ItemStack.of(pickMaterial(WATER_BUCKET, LAVA_BUCKET))
    hotbarItems += ItemStack.of(pickMaterial(WATER_BUCKET, LAVA_BUCKET))

    inventory.setEquipment(EquipmentSlot.HELMET, player.heldSlot, ItemStack.of(
        pickMaterial(IRON_HELMET, DIAMOND_HELMET, NETHERITE_HELMET)
    ).withEnchantment(Enchantment.PROTECTION, 1))

    inventory.setEquipment(EquipmentSlot.CHESTPLATE, player.heldSlot, ItemStack.of(
        pickMaterial(IRON_CHESTPLATE, DIAMOND_CHESTPLATE, NETHERITE_CHESTPLATE)
    ).withEnchantment(Enchantment.PROTECTION, 1))

    inventory.setEquipment(EquipmentSlot.LEGGINGS, player.heldSlot, ItemStack.of(
        pickMaterial(IRON_LEGGINGS, DIAMOND_LEGGINGS, NETHERITE_LEGGINGS)
    ).withEnchantment(Enchantment.PROTECTION, 1))

    inventory.setEquipment(EquipmentSlot.BOOTS, player.heldSlot, ItemStack.of(
        pickMaterial(IRON_BOOTS, DIAMOND_BOOTS, NETHERITE_BOOTS)
    ).withEnchantment(Enchantment.PROTECTION, 1))

    inventory.addItemStacks(hotbarItems, TransactionOption.ALL)
    inventory.setItemStack(10, ItemStack.of(ARROW, 32))
    inventory.setEquipment(EquipmentSlot.OFF_HAND, player.heldSlot, listOf(
        ItemStack.of(GOLDEN_APPLE, 2),
        ItemStack.of(SHIELD)
    ).random())
}

private fun pickMaterial(vararg materials: Material)
    = materials.random()

private fun ItemStack.withEnchantment(enchantment: RegistryKey<Enchantment>, level: Int)
    = with(DataComponents.ENCHANTMENTS, EnchantmentList(enchantment, level))