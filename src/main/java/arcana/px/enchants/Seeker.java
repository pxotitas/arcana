package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Fx;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Comparator;
import java.util.Optional;

public final class Seeker extends ArcanaEnchant {
    private static final double CONE = Math.cos(Math.toRadians(15));

    public Seeker() {
        super(EnchantInfo.of("seeker", "Seeker", 1, Target.RANGED, Category.RANGED)
                .trade()
                .slots("hand")
                .describe("Arrows curve towards the hostile mob", "closest to your aim, up to 30 blocks."));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getProjectile() instanceof AbstractArrow arrow)) {
            return;
        }
        int level = level(player, event.getBow());
        if (level == 0) {
            return;
        }
        Location eye = player.getEyeLocation();
        Vector aim = eye.getDirection().normalize();
        Optional<LivingEntity> target = eye.getNearbyLivingEntities(30).stream()
                .filter(entity -> entity instanceof Monster && player.hasLineOfSight(entity))
                .filter(entity -> entity.getEyeLocation().toVector().subtract(eye.toVector()).normalize().dot(aim) > CONE)
                .max(Comparator.comparingDouble(entity ->
                        entity.getEyeLocation().toVector().subtract(eye.toVector()).normalize().dot(aim)));
        if (target.isEmpty() || !proc(player, level)) {
            return;
        }
        LivingEntity locked = target.get();
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 60 || !arrow.isValid() || arrow.isInBlock() || !locked.isValid()) {
                    cancel();
                    return;
                }
                Vector velocity = arrow.getVelocity();
                double speed = velocity.length();
                Vector wanted = locked.getLocation().add(0, locked.getHeight() / 2, 0).toVector()
                        .subtract(arrow.getLocation().toVector()).normalize().multiply(speed);
                arrow.setVelocity(velocity.multiply(0.8).add(wanted.multiply(0.2)));
                Fx.burst(arrow.getLocation(), Particle.END_ROD, 1, 0, 0);
            }
        }.runTaskTimer(plugin, 2L, 1L);
    }
}
