package arcana.px.menu;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class Items {
    private Items() {
    }

    public static ItemStack of(Material material, Component name, List<Component> lore) {
        ItemStack item = new ItemStack(material);
        item.editMeta(meta -> {
            meta.customName(name);
            meta.lore(lore);
            meta.addItemFlags(ItemFlag.values());
        });
        return item;
    }

    public static ItemStack of(Material material, Component name) {
        return of(material, name, List.of());
    }

    public static ItemStack glow(ItemStack item) {
        item.editMeta(meta -> meta.setEnchantmentGlintOverride(true));
        return item;
    }

    public static ItemStack filler() {
        return filler(Material.GRAY_STAINED_GLASS_PANE);
    }

    public static ItemStack filler(Material pane) {
        ItemStack item = new ItemStack(pane);
        item.editMeta(meta -> meta.setHideTooltip(true));
        return item;
    }
}
