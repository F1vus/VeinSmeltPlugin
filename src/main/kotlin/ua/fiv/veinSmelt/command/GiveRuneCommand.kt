package ua.fiv.veinSmelt.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType

import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import com.mojang.brigadier.tree.LiteralCommandNode
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.command.brigadier.MessageComponentSerializer
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import ua.fiv.veinSmelt.VeinSmelt.Companion.instance
import ua.fiv.veinSmelt.enchantments.VeinSmeltEnchantmentUtil
import java.util.concurrent.CompletableFuture


class GiveRuneCommand private constructor() {
    companion object{
        fun registerCommands(): LiteralCommandNode<CommandSourceStack> {
            return Commands.literal("rune")
                .then(Commands.literal("give")
                    .then(Commands.argument("player", ArgumentTypes.player())
                        .then(Commands.argument("type", StringArgumentType.string())
                            .executes { ctx ->
                                val targetResolver: PlayerSelectorArgumentResolver =
                                    ctx.getArgument("player", PlayerSelectorArgumentResolver::class.java)
                                val target: Player = targetResolver.resolve(ctx.getSource()).first()

                                val type: String = ctx.getArgument("type", String::class.java)

                                if (type != "veinsmelt") Command.SINGLE_SUCCESS

                                val sender = ctx.source.sender
                                if (sender !is Player) Command.SINGLE_SUCCESS

                                val enchantedBook: ItemStack

                                try {
                                    val targetMessage: Component = MiniMessage.miniMessage().deserialize(
                                        "<#00f200>You have obtained a mystical artefact</#00f200>"
                                    )
                                    val senderMessage: Component = MiniMessage.miniMessage().deserialize(
                                        "<#008000>The player has successfully obtained the artefact</#008000>"
                                    )

                                    enchantedBook = VeinSmeltEnchantmentUtil.createAutoSmeltBook()

                                    target.give(enchantedBook)
                                    target.sendMessage(targetMessage)
                                    target.playSound(
                                        target.location,
                                        org.bukkit.Sound.BLOCK_NOTE_BLOCK_BELL,
                                        1f,
                                        1f
                                    )

                                    sender.sendMessage(senderMessage)
                                } catch (e: NullPointerException) {
                                    instance.logger.warning("Failed to create auto-smelt book. Enchantment not created or not parsed from registry: ${e.message}")
                                    sender.sendMessage("§4§lError whe try give book to player, please see logs")
                                }

                                Command.SINGLE_SUCCESS
                            }.suggests(GiveRuneCommand::getTypeSuggestion)
                        ).suggests (GiveRuneCommand::getPlayerSuggestion)
                    )
                ).requires{sender -> sender.sender.hasPermission("rune.give")}
                .build()
        }

        private fun getPlayerSuggestion(
            ctx: CommandContext<CommandSourceStack>,
            builder: SuggestionsBuilder
        ): CompletableFuture<Suggestions>{
            Bukkit.getOnlinePlayers()
                .map { it.name }
                .filter { it.lowercase().startsWith(builder.remainingLowerCase) }
                .forEach { builder.suggest(it) }

            return builder.buildFuture()
        }

        private fun getTypeSuggestion(
            ctx: CommandContext<CommandSourceStack>,
            builder: SuggestionsBuilder
        ): CompletableFuture<Suggestions> {
            builder.suggest("veinsmelt", MessageComponentSerializer.message().serialize(
                MiniMessage.miniMessage().deserialize("<green><i>Artifact")
            ));
            return builder.buildFuture()
        }
    }

}