package arcana.px.menu;

import arcana.px.api.Arcana;
import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.loot.Structures;
import arcana.px.util.Text;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class EnchantsMenu extends Menu {
    private Category filter;

    public EnchantsMenu(Category filter) {
        super(6, Component.text("Enchantments"));
        this.filter = filter;
    }

    @Override
    protected void draw() {
        set(0, tab(Material.BOOK, "All", filter == null), event -> select(event.getWhoClicked(), null));
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            Category category = categories[i];
            set(i + 1, tab(category.icon(), category.label(), filter == category),
                    event -> select(event.getWhoClicked(), category));
        }
        int slot = 9;
        for (ArcanaEnchant enchant : Arcana.all()) {
            if (filter != null && enchant.category() != filter) {
                continue;
            }
            if (slot >= 45) {
                break;
            }
            set(slot++, Items.of(Material.ENCHANTED_BOOK, Text.plain(enchant.name(), NamedTextColor.AQUA), lore(enchant)));
        }
        set(49, Items.of(Material.BARRIER, Text.plain("Close", NamedTextColor.RED)), event -> event.getWhoClicked().closeInventory());
        fill(Items.filler());
    }

    private void select(org.bukkit.entity.HumanEntity who, Category category) {
        filter = category;
        redraw();
        if (who instanceof Player player) {
            player.playSound(player, Sound.UI_BUTTON_CLICK, 0.5f, 1.2f);
        }
    }

    private static org.bukkit.inventory.ItemStack tab(Material icon, String label, boolean active) {
        var item = Items.of(icon, Text.plain(label, active ? NamedTextColor.YELLOW : NamedTextColor.WHITE),
                List.of(Text.gray(active ? "Showing" : "Click to filter")));
        return active ? Items.glow(item) : item;
    }

    public static List<Component> lore(ArcanaEnchant enchant) {
        List<Component> lore = new ArrayList<>();
        lore.add(Text.gray("Max level: " + Text.roman(enchant.maxLevel())));
        lore.add(Text.gray("Applies to: " + enchant.target().label()));
        lore.add(Component.empty());
        for (String line : enchant.description()) {
            lore.add(Text.plain(line, NamedTextColor.WHITE));
        }
        lore.add(Component.empty());
        lore.add(Text.gray(switch (enchant.acquisition()) {
            case TABLE -> "Found at: enchanting table, librarians";
            case TRADE -> "Found at: librarian trades only";
            case STRUCTURE -> "Found in: " + structures(enchant);
        }));
        if (!enchant.conflicts().isEmpty()) {
            lore.add(Text.gray("Conflicts with: " + conflicts(enchant.conflicts())));
        }
        List<String> affinities = Arcana.affinities(enchant);
        if (!affinities.isEmpty()) {
            lore.add(Text.plain("Affinity: " + String.join(", ", affinities), NamedTextColor.GOLD));
        }
        return lore;
    }

    private static String structures(ArcanaEnchant enchant) {
        Set<String> names = new LinkedHashSet<>();
        enchant.structures().forEach(table -> names.add(Structures.name(table)));
        return String.join(", ", names);
    }

    private static String conflicts(List<TypedKey<Enchantment>> keys) {
        var registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT);
        return keys.stream().map(key -> {
            Enchantment enchantment = registry.get(key.key());
            return enchantment == null ? key.key().value() : net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
                    .plainText().serialize(enchantment.description());
        }).collect(Collectors.joining(", "));
    }
}
