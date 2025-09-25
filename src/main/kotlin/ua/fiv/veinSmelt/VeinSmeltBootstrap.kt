package ua.fiv.veinSmelt

import io.papermc.paper.plugin.bootstrap.BootstrapContext
import io.papermc.paper.plugin.bootstrap.PluginBootstrap
import io.papermc.paper.registry.data.EnchantmentRegistryEntry
import io.papermc.paper.registry.event.RegistryEvents
import io.papermc.paper.registry.keys.EnchantmentKeys
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.inventory.EquipmentSlotGroup
import org.jetbrains.annotations.ApiStatus
import ua.fiv.veinSmelt.enchantments.VeinSmeltEnchantmentUtil

@ApiStatus.Experimental
class VeinSmeltBootstrap : PluginBootstrap {
    override fun bootstrap(context: BootstrapContext) {
        val lifeCycle = context.getLifecycleManager()

        lifeCycle.registerEventHandler(RegistryEvents.ENCHANTMENT.freeze().newHandler { event ->

            event.registry().register(
                EnchantmentKeys.create(VeinSmeltEnchantmentUtil.enchantmentKey),
                { b ->
                    b.description(Component.text("Ancient Rune infused with smelting power...").color(NamedTextColor.GRAY).decorate(TextDecoration.ITALIC))
                        .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.PICKAXES))
                        .primaryItems(event.getOrCreateTag(ItemTypeTagKeys.PICKAXES))
                        .maxLevel(1)
                        .weight(1)
                        .anvilCost(15)
                        .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(1, 1))
                        .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(3, 1))
                        .activeSlots(EquipmentSlotGroup.ANY)
                }
            )
        })
    }
}
