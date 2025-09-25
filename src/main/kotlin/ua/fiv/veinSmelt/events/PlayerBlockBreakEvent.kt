package ua.fiv.veinSmelt.events

import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.block.Block
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.inventory.FurnaceRecipe
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.Recipe
import ua.fiv.veinSmelt.VeinSmelt.Companion.instance
import ua.fiv.veinSmelt.enchantments.VeinSmeltEnchantmentUtil.Companion.getCached

class PlayerBlockBreakEvent: Listener {

    private val config: FileConfiguration = instance.config

    private val allowedBlocks: List<Material> = listOf(
        Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
        Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
        Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
        Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
        Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
        Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
        Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
        Material.NETHER_QUARTZ_ORE

    )

    private val allowedBlocksForSmelting: List<Material> = listOf(
        Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
        Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
    )

    @EventHandler(ignoreCancelled = true)
    fun blockBreakEvent(e: BlockBreakEvent) {
        if (e.player.gameMode == GameMode.CREATIVE) return

        val tool = e.player.inventory.itemInMainHand

        val enchantment = getCached()!!

        if(!tool.containsEnchantment(enchantment)) return

        val block = e.block

        if(block.type !in allowedBlocks) return

        val targets = if(config.getBoolean("vein-mine", true)) getAllBlocksFamily(block) else listOf(block)

        e.isDropItems = false
        e.player.inventory.itemInMainHand.damage(1*targets.size, e.player)
        for(block in targets){
            val loc = block.location
            val drops = block.drops

            val dropLoc = loc.add(0.5, 0.5, 0.5)
            for (stack in drops) {
                if (stack.type != Material.AIR && stack.amount > 0) {
                    dropItemOrAddToInventory(e, block, dropLoc, stack)
                }
            }

            block.type = Material.AIR
        }

    }

    private fun dropItemOrAddToInventory(e: BlockBreakEvent, block: Block, dropLoc: Location, stack: ItemStack) {
        val result = if(config.getBoolean("auto-smelt", true)) getSmeltItem(block) ?: stack else stack

        if(inventoryIsFull(e.player, result)) {
            e.player.inventory.addItem(ItemStack(result))
            e.player.playSound(e.player.location, Sound.ENTITY_ITEM_PICKUP, 0.2f, 2f)
        }else {
            block.world.dropItem(dropLoc, ItemStack(result))
        }
    }

    private fun getAllBlocksFamily(block: Block): List<Block> {
        val targets = ArrayList<Block>(27)
        for (dx in -1..1) {
            for (dy in -1..1) {
                for (dz in -1..1) {
                    val b = block.world.getBlockAt(block.x + dx, block.y + dy, block.z + dz)
                    val bMat = b.type
                    if (bMat in allowedBlocks) {
                        targets.add(b)
                    }
                }
            }
        }
        return targets
    }

    private fun getSmeltItem(block: Block): ItemStack? {
        if(block.type !in allowedBlocksForSmelting) return null

        var result: ItemStack? = null
        val iter: Iterator<Recipe>  = Bukkit.recipeIterator()
        while (iter.hasNext()) {
            val recipe: Recipe = iter.next()
            if (recipe !is FurnaceRecipe) continue
            if (recipe.inputChoice.itemStack.type != block.type) continue
            result = recipe.result
            break
        }
        return result
    }

    private fun inventoryIsFull(player: Player, item: ItemStack): Boolean {
        val inv = player.inventory

        if (inv.firstEmpty() == -1) {
                var fits = false
                for (i in 0..34) {
                    val current = inv.getItem(i)
                    if (current?.type == item.type &&
                        current.amount + item.amount <= 64
                    ) {
                        fits = true
                        break
                    }
                }
                if (!fits) return false
        }
        return true
    }

}