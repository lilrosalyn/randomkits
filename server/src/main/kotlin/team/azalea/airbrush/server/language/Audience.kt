package team.azalea.airbrush.server.language

import net.kyori.adventure.audience.Audience
import net.minestom.server.MinecraftServer
import net.minestom.server.entity.Player
import team.azalea.airbrush.server.console
import team.azalea.airbrush.server.hasPermission

const val staffPermission = "airbrush.staff"
const val starPermission = "airbrush.star"
const val superstarPermission = "airbrush.superstar"

val broadcastAudience: Audience
    get() = Audience.audience(
        console,
        *MinecraftServer.getConnectionManager().onlinePlayers.toTypedArray()
    )

val staffAudience: Audience
    get() = Audience.audience(
        console,
        *MinecraftServer.getConnectionManager().onlinePlayers.filter(Player::isStaff)
            .toTypedArray()
    )

val Player.isStar: Boolean
    get() = hasPermission(starPermission)

val Player.isSuperstar: Boolean
    get() = hasPermission(superstarPermission)

val Player.isStaff: Boolean
    get() = hasPermission(staffPermission)