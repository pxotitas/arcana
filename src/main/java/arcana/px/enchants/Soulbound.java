package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Fx;
import arcana.px.util.Text;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Iterator;

public final class Soulbound extends ArcanaEnchant {
    public Soulbound() {
        super(EnchantInfo.of("soulbound", "Soulbound", 1, Target.ANY, Category.UTILITY)
                .structures("chests/stronghold_library")
                .slots("any")
                .conflicts(EnchantmentKeys.VANISHING_CURSE)
                .describe("The item stays with you when you die.", "The enchantment is used up when",
                        "that happens."));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (event.getKeepInventory()) {
            return;
        }
        Player player = event.getPlayer();
        int kept = 0;
        Iterator<ItemStack> drops = event.getDrops().iterator();
        while (drops.hasNext()) {
            ItemStack item = drops.next();
            if (item == null || item.getEnchantmentLevel(handle()) == 0) {
                continue;
            }
            drops.remove();
            item.removeEnchantment(handle());
            event.getItemsToKeep().add(item);
            kept++;
        }
        if (kept > 0 && proc(player, 1)) {
            Fx.burst(player.getLocation().add(0, 1, 0), Particle.SOUL, 20, 0.4, 0.05);
            player.sendMessage(Text.info(kept == 1 ? "1 soulbound item stayed with you."
                    : kept + " soulbound items stayed with you."));
        }
    }
}
