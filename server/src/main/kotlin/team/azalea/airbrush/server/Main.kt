package team.azalea.airbrush.server

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import me.honkling.commando.minestom.MinestomCommando
import net.kyori.adventure.nbt.BinaryTagIO
import net.kyori.adventure.text.logger.slf4j.ComponentLogger
import net.minestom.server.Auth
import net.minestom.server.MinecraftServer
import net.minestom.server.exception.ExceptionHandler
import net.minestom.server.instance.Instance
import net.minestom.server.timer.TaskSchedule
import team.azalea.airbrush.server.lib.ConsoleSender
import team.azalea.plugins.PluginManager
import team.azalea.plugins.command.Plugins
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.*
import kotlin.concurrent.thread

private val queuedCommands = Collections.synchronizedList(mutableListOf<String>())
internal val logger = ComponentLogger.logger("Server")
private val persistentDataFile = File("persistentData.dat")
private lateinit var consoleThread: Thread
lateinit var defaultInstance: Instance

val scope = CoroutineScope(Dispatchers.IO)
val console = ConsoleSender()
val pluginManager = PluginManager()
val commando = MinestomCommando(ServerToml::class) { sender, _, permission ->
    sender.hasPermission(permission)
}

fun main() {
    try {
        val start = System.nanoTime()
        Thread.currentThread().name = "Server thread"

        loadServerToml()
        val auth = registerVelocity()
        val server: MinecraftServer = MinecraftServer.init(auth)

        MinecraftServer.getExceptionManager().exceptionHandler = ExceptionHandler { exception ->
            logger.error(exception.message, exception)
        }

        if (persistentDataFile.exists()) {
            val compoundTag = BinaryTagIO.reader().readNameless(persistentDataFile.toPath())
            persistentData.tagHandler().updateContent(compoundTag)
        }

        registerCommands()

        pluginManager.registerPlugins()
        pluginManager.setupPlugins()

        Runtime.getRuntime().addShutdownHook(Thread {
            pluginManager.teardownPlugins()
            consoleThread.interrupt()

            // Write persistent data
            val compoundTag = persistentData.tagHandler().asCompound()
            BinaryTagIO.writer().writeNameless(compoundTag, persistentDataFile.toPath())
        })

        luckPerms
        server.start("0.0.0.0", serverToml.port)
        consoleThread = setupConsole()

        val time = System.nanoTime() - start
        logger.info("Done ({})! For help, type \"help\"", String.format(
            Locale.ROOT,
            "%.3fs",
            time.toDouble() / 1.0E9
        ))
    } catch (exception: Exception) {
        logger.error("An exception occurred! Airbrush may have crashed.")
        exception.printStackTrace()
    }
}

private fun registerCommands() {
    val commandManager = MinecraftServer.getCommandManager()
    commandManager.register(Plugins(pluginManager, PermissionProvider()))

    commando.register("team.azalea.airbrush.server", "command", "event")
}

private fun registerVelocity(): Auth {
    val secret = File("velocity.secret")
    val secretEnv = System.getenv("FABRIC_PROXY_SECRET")

    if (secretEnv != null || secret.exists()) {
        logger.info("Registered Velocity Proxy")
        return Auth.Velocity(secretEnv ?: secret.readText())
    }

    if (!serverToml.developmentEnvironment)
        logger.error("Velocity proxy could not be enabled!")

    return Auth.Online()
}

private fun setupConsole(): Thread {
    val commandManager = MinecraftServer.getCommandManager()

    MinecraftServer.getSchedulerManager().scheduleTask({
        while (queuedCommands.isNotEmpty())
            commandManager.execute(console, queuedCommands.removeAt(0))
    }, TaskSchedule.immediate(), TaskSchedule.tick(1))

    return thread {
        val reader = BufferedReader(InputStreamReader(System.`in`, StandardCharsets.UTF_8))

        while (MinecraftServer.isStarted()) {
            val command = reader.readLine() ?: continue
            queuedCommands.add(command)
        }
    }
}