package dev.rosalyn.randomkits.lib

import net.minestom.server.coordinate.Point

operator fun Point.component1() = x()
operator fun Point.component2() = y()
operator fun Point.component3() = z()