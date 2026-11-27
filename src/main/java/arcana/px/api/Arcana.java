package arcana.px.api;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchants.Enchants;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public final class Arcana {
    private static LevelBonus levelBonus = (player, enchant) -> 0;
    private static Function<ArcanaEnchant, List<String>> affinities = enchant -> List.of();

    private Arcana() {
    }

    @FunctionalInterface
    public interface LevelBonus {
        int bonus(Player player, ArcanaEnchant enchant);
    }

    public static List<ArcanaEnchant> all() {
        return Enchants.all();
    }

    public static Optional<ArcanaEnchant> find(String id) {
        return Enchants.all().stream().filter(enchant -> enchant.id().equals(id)).findFirst();
    }

    public static int level(LivingEntity holder, ItemStack item, ArcanaEnchant enchant) {
        if (item == null || item.isEmpty() || enchant.handle() == null) {
            return 0;
        }
        int base = item.getEnchantmentLevel(enchant.handle());
        if (base == 0 || !(holder instanceof Player player)) {
            return base;
        }
        return base + Math.max(0, levelBonus.bonus(player, enchant));
    }

    public static void setLevelBonus(LevelBonus provider) {
        levelBonus = provider;
    }

    public static void setAffinityProvider(Function<ArcanaEnchant, List<String>> provider) {
        affinities = provider;
    }

    public static List<String> affinities(ArcanaEnchant enchant) {
        return affinities.apply(enchant);
    }

    public static ItemStack book(ArcanaEnchant enchant, int level) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        book.editMeta(EnchantmentStorageMeta.class, meta -> meta.addStoredEnchant(enchant.handle(), level, true));
        return book;
    }
}
