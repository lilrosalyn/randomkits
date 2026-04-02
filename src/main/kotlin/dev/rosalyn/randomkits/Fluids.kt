package dev.rosalyn.randomkits

import io.github.togar2.fluids.BreakageHandler
import io.github.togar2.fluids.MinestomFluids
import net.minestom.server.instance.block.Block

fun registerFluidHandlers() {
    val yes = BreakageHandler { true }
    MinestomFluids.registerBreakage(Block.AIR, yes)
    MinestomFluids.registerBreakage(Block.COBWEB, yes)

    for (block in Block.values()) {
        val key = block.name()

        if (key.endsWith("button"))
            MinestomFluids.registerBreakage(block, yes)
    }
}