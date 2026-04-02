@file:Command("debug")

package dev.rosalyn.randomkits.command

import me.honkling.commando.minestom.command.Command
import net.minestom.server.entity.Player
import net.minestom.server.utils.block.BlockIterator

fun chunk(sender: Player) {
    val target = BlockIterator(sender)

    while (target.hasNext()) {
        val point = target.next()
        val block = sender.instance.getBlock(point)

        if (!block.isAir) {
            sender.sendMessage("Found block $block")
            val compound = block.nbtOrEmpty()
            sender.sendMessage("Chunk X: ${compound.getInt("chunk_x")}")
            sender.sendMessage("Chunk Z: ${compound.getInt("chunk_z")}")
            sender.sendMessage("Offset X: ${compound.getInt("offset_x")}")
            sender.sendMessage("Offset Z: ${compound.getInt("offset_z")}")
            break
        }
    }
}