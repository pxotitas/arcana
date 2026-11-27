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
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import java.util.Comparator;
import java.util.Optional;

public final class Ricochet extends ArcanaEnchant {
    private final NamespacedKey bounces = new NamespacedKey("arcana", "ricochet");

    public Ricochet() {
        super(EnchantInfo.of("ricochet", "Ricochet", 3, Target.RANGED, Category.RANGED)
                .slots("hand")
                .describe("Arrows that hit a mob bounce to the", "next closest one within 8 blocks.",
                        "Bounces: 1 per level"));
    }

    @EventHandler(ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getProjectile() instanceof AbstractArrow arrow)) {
            return;
        }
        int level = level(player, event.getBow());
        if (level > 0) {
            arrow.getPersistentDataContainer().set(bounces, PersistentDataType.INTEGER, level);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow) || !(event.getHitEntity() instanceof LivingEntity hit)
                || !(arrow.getShooter() instanceof Player player)) {
            return;
        }
        Integer left = arrow.getPersistentDataContainer().get(bounces, PersistentDataType.INTEGER);
        if (left == null || left <= 0) {
            return;
        }
        Location from = hit.getLocation().add(0, hit.getHeight() / 2, 0);
        Optional<LivingEntity> next = from.getNearbyLivingEntities(8).stream()
                .filter(entity -> entity != hit && entity != player && hit.hasLineOfSight(entity))
                .min(Comparator.comparingDouble(entity -> entity.getLocation().distanceSquared(from)));
        if (next.isEmpty() || !proc(player, left)) {
            return;
        }
        Location to = next.get().getLocation().add(0, next.get().getHeight() / 2, 0);
        Vector direction = to.toVector().subtract(from.toVector()).normalize();
        Location spawn = from.clone().add(direction.clone().multiply(hit.getWidth() + 0.3));
        double speed = Math.max(1.6, arrow.getVelocity().length() * 0.8);
        Arrow bounce = spawn.getWorld().spawnArrow(spawn, direction, (float) speed, 0f);
        bounce.setShooter(player);
        bounce.setDamage(arrow.getDamage());
        bounce.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED);
        bounce.getPersistentDataContainer().set(bounces, PersistentDataType.INTEGER, left - 1);
        Fx.line(from, to, Particle.ELECTRIC_SPARK, 0.4);
        Fx.sound(from, Sound.BLOCK_AMETHYST_BLOCK_HIT, 1f, 1.8f);
    }
}
