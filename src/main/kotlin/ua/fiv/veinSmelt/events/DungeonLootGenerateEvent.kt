package ua.fiv.veinSmelt.events

import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.world.LootGenerateEvent
import ua.fiv.veinSmelt.VeinSmelt.Companion.instance
import ua.fiv.veinSmelt.enchantments.VeinSmeltEnchantmentUtil.Companion.createAutoSmeltBook

class DungeonLootGenerateEvent: Listener {
    private val config: FileConfiguration = instance.config
    private var spawnChance: Double

    constructor() {
        spawnChance = config.getDouble("spawn-chance")
        instance.logger.info("Spawn Chance: $spawnChance")
        if(spawnChance <= 0.0 || spawnChance >= 1.0) {
            instance.logger.warning("SpawnChance must be between 0.0 and 1")
            spawnChance = 0.05
        }
    }

    @EventHandler(ignoreCancelled = true)
    fun onLoot(e: LootGenerateEvent) {
        if (e.lootTable.key.value() == "chests/nether_bridge" || e.lootTable.key.value() == "chests/simple_dungeon") {
            if (Math.random() < spawnChance) {
                try{
                    val bookWithEnchantment = createAutoSmeltBook()
                    e.loot.add(bookWithEnchantment)
                }catch (e: NullPointerException){
                    instance.logger.warning("Failed to create auto-smelt book. Enchantment not created or not parsed from registry: ${e.message}")
                }
            }
        }
    }

}