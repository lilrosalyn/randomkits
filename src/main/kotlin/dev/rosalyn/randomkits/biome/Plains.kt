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

data class PlainsState(
    val schematic: Schematic
)

fun preparePlains(): PlainsState {
    val treeStream = RandomKits::class.java.getResourceAsStream("/tree.schem")!!
    val reader = SchematicReader()
    val schematic = reader.fromStream(treeStream)
    treeStream.close()

    return PlainsState(schematic)
}

fun generatePlains(
    state: PlainsState,
    noise: JNoise,
    frequency: Double,
    halfSize: Int
) = block@{ unit: GenerationUnit ->
    val (schematic) = state
    val start = unit.absoluteStart()
    val end = unit.absoluteEnd()

    val sectionSize = 16.0 * ceil(halfSize / 16.0)
    if (start.blockX() < -sectionSize || end.blockX() > sectionSize || start.blockZ() < -sectionSize || end.blockZ() > sectionSize)
        return@block

    val treeOffsetX = Random.nextInt(unit.size().blockX() - 8)
    val treeOffsetZ = Random.nextInt(unit.size().blockZ() - 8)

    val nbt = CompoundBinaryTag.from(mapOf(
        "chunk_x" to IntBinaryTag.intBinaryTag((start.x() / 16).toInt()),
        "chunk_z" to IntBinaryTag.intBinaryTag((start.z() / 16).toInt()),
        "offset_x" to IntBinaryTag.intBinaryTag(treeOffsetX),
        "offset_z" to IntBinaryTag.intBinaryTag(treeOffsetZ)
    ))

//    unit.modifier().fill(start, start.add(1.0, 0.0, 1.0).withY(end.y()), Block.RED_CONCRETE)

    for (x in 0..<unit.size().blockX())
        for (z in 0..<unit.size().blockZ()) {
            val bottom = start.add(x.toDouble(), 0.0, z.toDouble())

            if (bottom.blockX() !in -halfSize..halfSize || bottom.blockZ() !in -halfSize..halfSize)
                continue

            val height = noise.evaluateNoise(bottom.x() * frequency, bottom.z() * frequency) * 7
            val firstEnd = bottom.withY(height - 4)
            val secondEnd = bottom.withY(height)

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
                Block.BROWN_CONCRETE
            )

            unit.modifier().setBlock(
                bottom.withY(height),
                Block.GREEN_CONCRETE
            )

            if (x != treeOffsetX || z != treeOffsetZ || bottom.y() > -64 || Random.nextInt(4) != 0
                || start.blockX() < -sectionSize + 16 || end.blockX() > sectionSize - 32
                || start.blockZ() < -sectionSize + 16 || end.blockZ() > sectionSize - 32)
                continue

            unit.fork { setter ->
                val start = start.add(treeOffsetX.toDouble(), 0.0, treeOffsetZ.toDouble())
                    .withY(height + 1)
                    .asBlockVec()
                val width = schematic.width
                val length = schematic.length
                val halfWidth = width / 2.0
                val halfLength = length / 2.0
                val rotation = floor(Math.random() * 4) * (90 * PI / 180)

                for ((index, block) in schematic.blocks.withIndex()) {
                    if (block.isAir)
                        continue

                    val y = (index / (width * length)).toDouble()
                    val z = (index % (width * length) / width).toDouble()
                    val x = (index % (width * length) % width).toDouble()
                    val position = Vec(x - halfWidth, y, z - halfLength).rotateAroundY(rotation)
                    setter.setBlock(start.add(position), block.withNbt(nbt))
                }
            }
        }
}