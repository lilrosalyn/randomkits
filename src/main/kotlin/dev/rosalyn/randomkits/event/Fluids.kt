@file:Listener

package dev.rosalyn.randomkits.event

import dev.rosalyn.randomkits.lib.component1
import dev.rosalyn.randomkits.lib.component2
import dev.rosalyn.randomkits.lib.component3
import io.github.togar2.fluids.FluidState
import io.github.togar2.fluids.MinestomFluids
import me.honkling.commando.minestom.event.Listener
import net.minestom.server.coordinate.Point
import net.minestom.server.entity.Player
import net.minestom.server.event.player.PlayerBlockBreakEvent
import net.minestom.server.event.player.PlayerBlockInteractEvent
import net.minestom.server.event.player.PlayerBlockPlaceEvent
import net.minestom.server.event.player.PlayerDisconnectEvent
import net.minestom.server.event.player.PlayerTickEvent
import net.minestom.server.event.player.PlayerUseItemEvent
import net.minestom.server.instance.block.Block
import net.minestom.server.instance.block.BlockHandler
import net.minestom.server.item.ItemStack
import net.minestom.server.item.Material
import net.minestom.server.utils.block.BlockIterator

private val liquidDebounce = mutableMapOf<Player, Int>()

private fun onPlace(event: PlayerBlockInteractEvent) {
    val hand = event.hand
    val player = event.player
    val itemStack = player.getItemInHand(hand)

    val position = event.blockPosition
    val instance = event.instance
    val block = event.block

    val (cursorX, cursorY, cursorZ) = event.cursorPosition
    val blockFace = event.blockFace
    val relativePosition = position.relative(blockFace)
    val previousBlock = instance.getBlock(relativePosition)

    when (itemStack.material()) {
        Material.WATER_BUCKET -> {
            val handler = MinestomFluids.getWaterlog(block)

            if (handler != null)
                handler.placeFluid(event.instance, position, MinestomFluids.WATER.defaultState)
            else {
                instance.placeBlock(BlockHandler.PlayerPlacement(Block.WATER, previousBlock,
                    instance, relativePosition, player, hand, blockFace,
                    cursorX.toFloat(), cursorY.toFloat(), cursorZ.toFloat()))
            }

            player.setItemInHand(hand, ItemStack.of(Material.BUCKET))
            liquidDebounce[player] = 0
        }
        Material.LAVA_BUCKET -> {
            instance.placeBlock(BlockHandler.PlayerPlacement(Block.LAVA, previousBlock,
                instance, relativePosition, player, hand, blockFace,
                cursorX.toFloat(), cursorY.toFloat(), cursorZ.toFloat()))

            player.setItemInHand(hand, ItemStack.of(Material.BUCKET))
            liquidDebounce[player] = 0
        }
        Material.BUCKET -> {
            val handler = MinestomFluids.getWaterlog(block)

            if (handler != null && handler.canRemoveFluid(instance, position, FluidState.of(block)))
                instance.setBlock(position, FluidState.setWaterlogged(block, false))
        }
        else -> {}
    }
}

private fun onInteract(event: PlayerUseItemEvent) {
    val hand = event.hand
    val player = event.player
    val itemStack = player.getItemInHand(hand)
    val instance = event.instance

    if (liquidDebounce[player] == 0)
        return

    if (itemStack.material() == Material.BUCKET) {
        val iterator = BlockIterator(player, 4)
        var sourcePosition: Point? = null

        while (iterator.hasNext()) {
            val position = iterator.next()
            val block = instance.getBlock(position)

            if (block.isLiquid && block.getProperty("level") == "0")
                sourcePosition = position
        }

        if (sourcePosition != null) {
            val state = FluidState.of(instance.getBlock(sourcePosition))
            player.setItemInHand(hand, state.fluid.bucket)
            instance.setBlock(sourcePosition, Block.AIR)
        }
    }
}

private fun onBlockBreak(event: PlayerBlockBreakEvent) {
    if (FluidState.isWaterlogged(event.block))
        event.resultBlock = Block.WATER
}

private fun onBlockPlace(event: PlayerBlockPlaceEvent) {
    val originalBlock = event.instance.getBlock(event.blockPosition)
    val fluid = MinestomFluids.get(originalBlock)

    if (fluid != MinestomFluids.EMPTY && FluidState.isSource(originalBlock) && FluidState.canBeWaterlogged(event.block))
        event.block = FluidState.setWaterlogged(event.block, true)
}

private fun onPlayerTick(event: PlayerTickEvent) {
    val player = event.player

    if (player in liquidDebounce)
        liquidDebounce[player] = (liquidDebounce[player] ?: 0) + 1
}

private fun onPlayerQuit(event: PlayerDisconnectEvent) {
    liquidDebounce -= event.player
}