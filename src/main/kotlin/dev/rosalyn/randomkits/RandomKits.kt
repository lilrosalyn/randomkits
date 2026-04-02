package dev.rosalyn.randomkits

import io.github.togar2.fluids.MinestomFluids
import net.minestom.server.MinecraftServer
import org.everbuild.blocksandstuff.blocks.BlockBehaviorRuleRegistrations
import org.everbuild.blocksandstuff.blocks.BlockPickup
import org.everbuild.blocksandstuff.blocks.BlockPlacementRuleRegistrations
import org.everbuild.blocksandstuff.blocks.PlacedHandlerRegistration
import team.azalea.airbrush.server.commando
import team.azalea.airbrush.server.defaultInstance
import team.azalea.plugins.Plugin

class RandomKits : Plugin() {
    override fun setup() {
        val instance = MinecraftServer.getInstanceManager().createInstanceContainer()
        prepareInstance(instance)
        defaultInstance = instance

        BlockPlacementRuleRegistrations.registerDefault()
        BlockBehaviorRuleRegistrations.registerDefault()
        PlacedHandlerRegistration.registerDefault()
        BlockPickup.enable()
        MinestomFluids.init()
        MinecraftServer.getGlobalEventHandler().addChild(MinestomFluids.events())
        registerFluidHandlers()

        commando.register("dev.rosalyn.randomkits", "event", "command",
            instanceClass = RandomKits::class)
    }

    override fun teardown() {
    }
}