package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Fx;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.Map;

public final class Harvest extends ArcanaEnchant {
    private static final Map<Material, Material> SEEDS = Map.of(
            Material.WHEAT, Material.WHEAT_SEEDS,
            Material.CARROTS, Material.CARROT,
            Material.POTATOES, Material.POTATO,
            Material.BEETROOTS, Material.BEETROOT_SEEDS,
            Material.NETHER_WART, Material.NETHER_WART);

    public Harvest() {
        super(EnchantInfo.of("harvest", "Harvest", 2, Target.HOE, Category.TOOLS)
                .describe("Right-click a grown crop to harvest", "and replant the area around it.",
                        "Area: 3x3, 5x5 at level II"));
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        Block clicked = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || clicked == null || !ripe(clicked)) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack hoe = player.getInventory().getItemInMainHand();
        int level = level(player, hoe);
        if (level == 0 || !proc(player, level)) {
            return;
        }
        event.setCancelled(true);
        int radius = Math.min(level, 2);
        int harvested = 0;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                Block crop = clicked.getRelative(x, 0, z);
                if (ripe(crop)) {
                    reap(crop, player, hoe);
                    harvested++;
                }
            }
        }
        if (harvested > 0) {
            Fx.sound(clicked.getLocation(), Sound.ITEM_CROP_PLANT, 1f, 1.2f);
            player.damageItemStack(EquipmentSlot.HAND, 1);
        }
    }

    private void reap(Block crop, Player player, ItemStack hoe) {
        Material seed = SEEDS.get(crop.getType());
        Collection<ItemStack> drops = crop.getDrops(hoe, player);
        boolean replanted = false;
        for (ItemStack drop : drops) {
            if (!replanted && drop.getType() == seed) {
                drop.setAmount(drop.getAmount() - 1);
                replanted = true;
            }
            if (drop.getAmount() > 0) {
                crop.getWorld().dropItemNaturally(crop.getLocation().add(0.5, 0.3, 0.5), drop);
            }
        }
        Ageable data = (Ageable) crop.getBlockData();
        data.setAge(0);
        crop.setBlockData(data);
        Fx.burst(crop.getLocation().add(0.5, 0.4, 0.5), Particle.HAPPY_VILLAGER, 3, 0.3, 0);
    }

    private static boolean ripe(Block block) {
        return SEEDS.containsKey(block.getType()) && block.getBlockData() instanceof Ageable age
                && age.getAge() == age.getMaximumAge();
    }
}
