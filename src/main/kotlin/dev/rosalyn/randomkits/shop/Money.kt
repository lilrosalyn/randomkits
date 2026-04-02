package dev.rosalyn.randomkits.shop

import net.minestom.server.entity.Player
import net.minestom.server.tag.Tag

private val moneyTag = Tag.Double("money")

var Player.money: Double
    get() = getTag(moneyTag)
    set(value) {
        setTag(moneyTag, value)
    }