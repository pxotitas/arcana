package arcana.px.command;

import arcana.px.api.Arcana;
import arcana.px.enchant.ArcanaEnchant;
import arcana.px.menu.EnchantsMenu;
import arcana.px.util.Text;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;

public final class EnchantsCommand {
    public void register(Commands commands) {
        commands.register(Commands.literal("enchants")
                .executes(context -> open(context.getSource()))
                .then(Commands.literal("book")
                        .requires(source -> source.getSender().hasPermission("arcana.admin"))
                        .then(Commands.argument("enchant", StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    Arcana.all().stream().map(ArcanaEnchant::id)
                                            .filter(id -> id.startsWith(builder.getRemainingLowerCase()))
                                            .forEach(builder::suggest);
                                    return builder.buildFuture();
                                })
                                .executes(context -> give(context, -1))
                                .then(Commands.argument("level", IntegerArgumentType.integer(1, 10))
                                        .executes(context -> give(context, IntegerArgumentType.getInteger(context, "level"))))))
                .build(), "Shows every Arcana enchantment.", List.of("arcana"));
    }

    private int open(CommandSourceStack source) {
        if (!(source.getSender() instanceof Player player)) {
            source.getSender().sendMessage(Text.error("Only players can open this menu."));
            return 0;
        }
        new EnchantsMenu(null).open(player);
        return 1;
    }

    private int give(CommandContext<CommandSourceStack> context, int level) {
        if (!(context.getSource().getSender() instanceof Player player)) {
            return 0;
        }
        Optional<ArcanaEnchant> enchant = Arcana.find(StringArgumentType.getString(context, "enchant"));
        if (enchant.isEmpty()) {
            player.sendMessage(Text.error("Unknown enchantment."));
            return 0;
        }
        int finalLevel = level < 0 ? enchant.get().maxLevel() : level;
        player.getInventory().addItem(Arcana.book(enchant.get(), finalLevel));
        player.sendMessage(Text.info("Gave " + enchant.get().name() + " " + Text.roman(finalLevel) + "."));
        return 1;
    }
}
