package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Fx;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class Frostbite extends ArcanaEnchant {
    private final NamespacedKey tag = new NamespacedKey("arcana", "frostbite");

    public Frostbite() {
        super(EnchantInfo.of("frostbite", "Frostbite", 2, Target.RANGED, Category.RANGED)
                .slots("hand")
                .conflicts(io.papermc.paper.registry.keys.EnchantmentKeys.FLAME)
                .describe("Arrows freeze what they hit, like", "powder snow, and slow it down.",
                        "Freeze: 2s per level", "Slowness: level"));
    }

    @EventHandler(ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getProjectile() instanceof AbstractArrow arrow)) {
            return;
        }
        int level = level(player, event.getBow());
        if (level > 0) {
            arrow.getPersistentDataContainer().set(tag, PersistentDataType.INTEGER, level);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow) || !(event.getHitEntity() instanceof LivingEntity hit)
                || !(arrow.getShooter() instanceof Player player)) {
            return;
        }
        Integer level = arrow.getPersistentDataContainer().get(tag, PersistentDataType.INTEGER);
        if (level == null || !proc(player, level)) {
            return;
        }
        hit.setFreezeTicks(Math.max(hit.getFreezeTicks(), hit.getMaxFreezeTicks() + 40 * level));
        hit.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40 * level, level - 1));
        Location at = hit.getLocation().add(0, hit.getHeight() / 2, 0);
        Fx.burst(at, Particle.SNOWFLAKE, 25, 0.4, 0.05);
        Fx.burst(at, Particle.ITEM_SNOWBALL, 10, 0.3, 0.1);
        Fx.sound(at, Sound.BLOCK_POWDER_SNOW_PLACE, 1f, 0.8f);
    }
}
