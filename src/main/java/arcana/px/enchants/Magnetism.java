package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;

public final class Magnetism extends ArcanaEnchant {
    public Magnetism() {
        super(EnchantInfo.of("magnetism", "Magnetism", 3, Target.LEGGINGS, Category.ARMOR)
                .slots("legs")
                .describe("Pulls nearby dropped items and", "experience towards you.",
                        "Radius: 3 + 2 per level", "Sneak to pause it."));
    }

    @Override
    protected void onEnable() {
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 5L, 5L);
    }

    private void tick() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            if (player.isSneaking() || player.isDead()) {
                continue;
            }
            int level = worn(player, EquipmentSlot.LEGS);
            if (level == 0) {
                continue;
            }
            Location center = player.getLocation().add(0, 0.5, 0);
            for (Entity entity : player.getNearbyEntities(3 + 2 * level, 3 + 2 * level, 3 + 2 * level)) {
                if (entity instanceof Item item) {
                    if (player.getUniqueId().equals(item.getThrower()) && item.getTicksLived() < 60) {
                        continue;
                    }
                } else if (!(entity instanceof ExperienceOrb)) {
                    continue;
                }
                Vector pull = center.toVector().subtract(entity.getLocation().toVector());
                if (pull.lengthSquared() > 1) {
                    entity.setVelocity(pull.normalize().multiply(0.45));
                }
            }
        }
    }
}
