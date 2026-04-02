package dev.rosalyn.randomkits

import de.articdive.jnoise.generators.noisegen.perlin.PerlinNoiseGenerator
import de.articdive.jnoise.pipeline.JNoise
import dev.rosalyn.randomkits.biome.generateDesert
import dev.rosalyn.randomkits.biome.generatePlains
import dev.rosalyn.randomkits.biome.prepareDesert
import dev.rosalyn.randomkits.biome.preparePlains
import net.minestom.server.coordinate.CoordConversion
import net.minestom.server.coordinate.Point
import net.minestom.server.coordinate.Vec
import net.minestom.server.instance.Chunk
import net.minestom.server.instance.Instance
import net.minestom.server.instance.batch.AbsoluteBlockBatch
import net.minestom.server.instance.block.Block
import net.minestom.server.instance.generator.UnitModifier
import java.util.concurrent.CompletableFuture

fun prepareInstance(instance: Instance) {
    val halfSize = 75
    val noise = JNoise.newBuilder()
//        .superSimplex(SuperSimplexNoiseGenerator.newBuilder()
//            .setSeed(System.currentTimeMillis())
//            .build())
        .perlin(PerlinNoiseGenerator.newBuilder()
            .setSeed(System.currentTimeMillis())
            .build())
//        .fastSimplex(FastSimplexNoiseGenerator.newBuilder()
//            .setSeed(System.currentTimeMillis())
//            .build())
        .scale(0.01)
        .build()

    val state = prepareDesert()
    instance.setGenerator(generateDesert(state, noise, 3.5, halfSize))
    generateWalls(instance, halfSize.toDouble())
}

private fun generateWalls(instance: Instance, halfSize: Double) {
    val chunkMap = mutableMapOf<Int, CompletableFuture<Chunk>>()
    val batch = AbsoluteBlockBatch()
    val bottom = -64.0
    val top = 320.0

    fun fill(from: Vec, to: Vec) {
        for (x in from.blockX()..to.blockX())
            for (y in from.blockY()..<to.blockY())
                for (z in from.blockZ()..to.blockZ()) {
                    val chunkX = CoordConversion.globalToChunk(x)
                    val chunkZ = CoordConversion.globalToChunk(z)
                    val hash = hashChunk(chunkX, chunkZ)

                    if (hash !in chunkMap)
                        chunkMap[hash] = instance.loadChunk(chunkX, chunkZ)

                    batch.setBlock(x, y, z, Block.BLUE_TERRACOTTA)
                }
    }

    fill(Vec(-halfSize, bottom, -halfSize), Vec(-halfSize, top, halfSize))
    fill(Vec(-halfSize, bottom, -halfSize), Vec(halfSize, top, -halfSize))
    fill(Vec(halfSize, bottom, -halfSize), Vec(halfSize, top, halfSize))
    fill(Vec(-halfSize, bottom, halfSize), Vec(halfSize, top, halfSize))

    println("Waiting for chunks")
    CompletableFuture.allOf(*chunkMap.values.toTypedArray())
        .thenRun {
            batch.apply(instance) {
                println("Done applying")
            }
        }
}

fun UnitModifier.fill(start: Point, end: Point, block: () -> Block) {
    val endX = end.blockX()
    val endY = end.blockY()
    val endZ = end.blockZ()

    for (x in start.blockX()..<endX)
        for (y in start.blockY()..<endY)
            for (z in start.blockZ()..<endZ)
                setBlock(x, y, z, block())
}

fun hashChunk(x: Int, z: Int): Int {
    val a = (if (x >= 0) 2 * x else -2 * x - 1).toUInt()
    val b = (if (z >= 0) 2 * z else -2 * z - 1).toUInt()
    val c = ((if (a >= b) a * a + a + b else a + b * b) / 2u).toInt()
    return if (x < 0 && z < 0 || x >= 0 && z >= 0) c else -c - 1
}