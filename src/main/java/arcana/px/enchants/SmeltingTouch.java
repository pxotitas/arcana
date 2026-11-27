package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Fx;
import arcana.px.util.Smelting;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import org.bukkit.Particle;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockDropItemEvent;

public final class SmeltingTouch extends ArcanaEnchant {
    public SmeltingTouch() {
        super(EnchantInfo.of("smelting_touch", "Smelting Touch", 1, Target.MINING_TOOL, Category.TOOLS)
                .conflicts(EnchantmentKeys.SILK_TOUCH)
                .describe("Mined blocks drop already smelted,", "as if they went through a furnace."));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrop(BlockDropItemEvent event) {
        Player player = event.getPlayer();
        int level = mainHand(player);
        if (level == 0) {
            return;
        }
        boolean smelted = false;
        for (Item item : event.getItems()) {
            if (Smelting.canSmelt(item.getItemStack().getType())) {
                item.setItemStack(Smelting.smelt(item.getItemStack()));
                smelted = true;
            }
        }
        if (smelted && proc(player, level)) {
            Fx.burst(event.getBlock().getLocation().add(0.5, 0.5, 0.5), Particle.FLAME, 6, 0.25, 0.01);
        }
    }
}
