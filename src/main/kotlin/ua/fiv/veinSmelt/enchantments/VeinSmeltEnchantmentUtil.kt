package ua.fiv.veinSmelt.enchantments


import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import ua.fiv.veinSmelt.VeinSmelt.Companion.instance

class VeinSmeltEnchantmentUtil private constructor(){
    companion object {
        val enchantmentKey: NamespacedKey = NamespacedKey("vinesmelt", "vine_smelt")

        var enchantment: Enchantment? = null
            private set


        fun createAutoSmeltBook(): ItemStack {
            val ench = getCached()!!

            val book = ItemStack(Material.ENCHANTED_BOOK)
            val bookMeta = book.itemMeta

            val bookName = Component.text("Rune: VeinSmelt")

            bookMeta.itemName(bookName)

            book.itemMeta = bookMeta

            book.addUnsafeEnchantment(ench, 1)

            return book
        }

        fun initOrRetry() {
            if (enchantment != null) return

            val found = fetchFromRegistry()
            if (found != null) {
                enchantment = found
                instance.logger.info("VeinSmelt enchantment found in registry.")
                return
            }

        }

        fun getCached(): Enchantment? = enchantment

        private fun fetchFromRegistry(): Enchantment? {
            return try {
                val registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT)
                registry.get(enchantmentKey)
            } catch (ex: Throwable) {
                null
            }
        }


    }

}