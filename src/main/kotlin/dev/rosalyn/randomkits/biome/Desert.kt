package dev.rosalyn.randomkits.biome

import de.articdive.jnoise.pipeline.JNoise
import dev.flavored.bamboo.Schematic
import dev.flavored.bamboo.SchematicReader
import dev.rosalyn.randomkits.RandomKits
import dev.rosalyn.randomkits.fill
import net.kyori.adventure.nbt.CompoundBinaryTag
import net.kyori.adventure.nbt.IntBinaryTag
import net.minestom.server.coordinate.Vec
import net.minestom.server.instance.block.Block
import net.minestom.server.instance.generator.GenerationUnit
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.random.Random

data class DesertState(
    val schematic: Schematic
)

fun prepareDesert(): DesertState {
    val treeStream = RandomKits::class.java.getResourceAsStream("/tree.schem")!!
    val reader = SchematicReader()
    val schematic = reader.fromStream(treeStream)
    treeStream.close()

    return DesertState(schematic)
}

fun generateDesert(
    state: DesertState,
    noise: JNoise,
    frequency: Double,
    halfSize: Int
) = block@{ unit: GenerationUnit ->
    val start = unit.absoluteStart()
    val end = unit.absoluteEnd()

    val sectionSize = 16.0 * ceil(halfSize / 16.0)
    if (start.blockX() < -sectionSize || end.blockX() > sectionSize || start.blockZ() < -sectionSize || end.blockZ() > sectionSize)
        return@block

    for (x in 0..<unit.size().blockX())
        for (z in 0..<unit.size().blockZ()) {
            val bottom = start.add(x.toDouble(), 0.0, z.toDouble())

            if (bottom.blockX() !in -halfSize..halfSize || bottom.blockZ() !in -halfSize..halfSize)
                continue

            val noiseValue = noise.evaluateNoise(bottom.x() * 15, bottom.z() * 15)
            val height = noise.evaluateNoise(bottom.x() * frequency, bottom.z() * frequency) * 7
            val firstEnd = bottom.withY(height - 4)
            val secondEnd = bottom.withY(height + 1)

            unit.modifier().fill(
                bottom,
                firstEnd.add(1.0, 0.0, 1.0)
            ) {
                val random = Math.random() * 1000
                // 4%%gold_ore,0.7%%diamond_ore,0.2%%emerald_ore,95.1%%light_gray_concrete

                if (random < 2)
                    Block.EMERALD_ORE
                else if (random < 7)
                    Block.DIAMOND_ORE
                else if (random < 40)
                    Block.GOLD_ORE
                else Block.LIGHT_GRAY_CONCRETE
            }

            unit.modifier().fill(
                firstEnd,
                secondEnd.add(1.0, 0.0, 1.0),
                if (noiseValue > 0) Block.SMOOTH_SANDSTONE else Block.SAND
            )

            if (Random.nextInt(235) != 0
                || start.blockX() < -sectionSize/* + 16*/ || end.blockX() > sectionSize - 16
                || start.blockZ() < -sectionSize/* + 16*/ || end.blockZ() > sectionSize - 16)
                continue

            val cactusHeight = Random.nextInt(2, 3)

            for (i in 0..cactusHeight)
                unit.modifier().setBlock(bottom.withY(height + i + 1), Block.CACTUS)

            unit.modifier().setBlock(bottom.withY(height + cactusHeight + 2), Block.CACTUS_FLOWER)
        }
}