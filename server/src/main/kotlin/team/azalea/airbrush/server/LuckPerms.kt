package team.azalea.airbrush.server

import com.google.common.base.Splitter
import me.lucko.luckperms.common.config.generic.adapter.ConfigurationAdapter
import me.lucko.luckperms.common.config.generic.adapter.EnvironmentVariableConfigAdapter
import me.lucko.luckperms.common.config.generic.adapter.MultiConfigurationAdapter
import me.lucko.luckperms.common.plugin.LuckPermsPlugin
import me.lucko.luckperms.minestom.CommandRegistry
import me.lucko.luckperms.minestom.LPMinestomPlugin
import me.lucko.luckperms.minestom.LuckPermsMinestom
import net.minestom.server.command.CommandSender
import net.minestom.server.command.ConsoleSender
import net.minestom.server.entity.Player
import org.spongepowered.configurate.ConfigurationNode
import org.spongepowered.configurate.hocon.HoconConfigurationLoader
import org.spongepowered.configurate.loader.ConfigurationLoader
import org.spongepowered.configurate.serialize.SerializationException
import team.azalea.plugins.command.PermissionManager
import java.io.IOException
import java.nio.file.Path


private val directory = pluginManager.pluginsFolder.resolve("LuckPerms/")
    .let {
        it.mkdirs()
        val inputStream = PermissionProvider::class.java.getResourceAsStream("/luckperms.conf")!!
        val outputStream = it.resolve("luckperms.conf").outputStream()
        inputStream.copyTo(outputStream)
        inputStream.close()
        outputStream.close()
        it.toPath()
    }

val luckPerms = LuckPermsMinestom.builder(directory)
    .commandRegistry(CommandRegistry.minestom())
    .configurationAdapter { MultiConfigurationAdapter(
        it,
        EnvironmentVariableConfigAdapter(it),
        HoconConfigurationAdapter(it)
    ) }
    .enable()

var permissionManager: PermissionManager = PermissionProvider()

fun CommandSender.hasPermission(permission: String): Boolean {
    return permissionManager.hasPermission(this, permission)
}

open class PermissionProvider : PermissionManager {
    override fun hasPermission(
        sender: CommandSender,
        permission: String
    ): Boolean {
        if (permission.trim().isEmpty())
            return true

        return when (sender) {
            is ConsoleSender -> true
            is Player -> {
                val user = luckPerms.userManager.getUser(sender.uuid)
                user?.cachedData?.permissionData?.checkPermission(permission)?.asBoolean() ?: false
            }
            else -> false
        }
    }
}

abstract class ModernConfigurateConfigAdapter(private val plugin: LuckPermsPlugin?, private val path: Path?) :
    ConfigurationAdapter {
    private var root: ConfigurationNode? = null

    init {
        this.reload()
    }

    protected abstract fun createLoader(path: Path?): ConfigurationLoader<out ConfigurationNode>

    override fun reload() {
        val loader = this.createLoader(this.path)
        try {
            this.root = loader.load()
        } catch (e: IOException) {
            throw RuntimeException(e)
        }
    }

    private fun resolvePath(path: String): ConfigurationNode {
        if (this.root == null) {
            throw RuntimeException("Config is not loaded.")
        }

        return this.root!!.node(*Splitter.on('.').splitToList(path).toTypedArray())
    }

    override fun getString(path: String, def: String?): String? {
        val string = this.resolvePath(path).getString()
        if (string == null) return def
        return string
    }

    override fun getInteger(path: String, def: Int): Int {
        return this.resolvePath(path).getInt(def)
    }

    override fun getBoolean(path: String, def: Boolean): Boolean {
        return this.resolvePath(path).getBoolean(def)
    }

    override fun getStringList(path: String, def: MutableList<String?>): MutableList<String?>? {
        val node = this.resolvePath(path)
        if (node.virtual() || !node.isList()) {
            return def
        }

        try {
            return node.getList<String?>(String::class.java, def)
        } catch (e: SerializationException) {
            throw RuntimeException(e)
        }
    }

    override fun getStringMap(path: String, def: MutableMap<String?, String?>?): MutableMap<String?, String?>? {
        val node = this.resolvePath(path)
        if (node.virtual()) {
            return def
        }

        return mutableMapOf(*node.childrenMap().entries.map { (k, v) -> k.toString() to v.toString() }.toTypedArray())
    }

    override fun getPlugin(): LuckPermsPlugin? {
        return this.plugin
    }
}

class HoconConfigurationAdapter(plugin: LuckPermsPlugin) :
    ModernConfigurateConfigAdapter(plugin, (plugin as LPMinestomPlugin).resolveConfig("luckperms.conf")),
    ConfigurationAdapter {
    override fun createLoader(path: Path?): ConfigurationLoader<out ConfigurationNode> {
        return HoconConfigurationLoader.builder().path(path).build()
    }
}