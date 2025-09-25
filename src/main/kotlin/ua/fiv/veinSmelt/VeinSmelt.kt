package ua.fiv.veinSmelt

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import org.bukkit.plugin.java.JavaPlugin
import ua.fiv.veinSmelt.command.GiveRuneCommand
import ua.fiv.veinSmelt.enchantments.VeinSmeltEnchantmentUtil
import ua.fiv.veinSmelt.events.DungeonLootGenerateEvent
import ua.fiv.veinSmelt.events.PlayerBlockBreakEvent

class VeinSmelt : JavaPlugin() {

    override fun onEnable() {
        instance = this
        val name = server.name.lowercase()
        if (name != "paper") {
            logger.severe("This plugin requires a Paper server. Detected: ${server.name}")
            server.pluginManager.disablePlugin(this)
            return
        }

        saveDefaultConfig()
        VeinSmeltEnchantmentUtil.initOrRetry() // Parsing custom enchantment from registry

        lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
            event.registrar().register(
                GiveRuneCommand.registerCommands(),
                "VeinSmelt plugin commands"
            )
        }

        server.pluginManager.registerEvents(DungeonLootGenerateEvent(), this)
        server.pluginManager.registerEvents(PlayerBlockBreakEvent(), this)

        logger.info("Vein Smelt enabled!")
    }

    companion object {
        lateinit var instance: VeinSmelt
            private set
    }
}
