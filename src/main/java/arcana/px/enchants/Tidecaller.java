package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Fx;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public final class Tidecaller extends ArcanaEnchant {
    public Tidecaller() {
        super(EnchantInfo.of("tidecaller", "Tidecaller", 2, Target.TRIDENT, Category.HEAVY)
                .structures("chests/buried_treasure", "chests/underwater_ruin_big", "chests/shipwreck_treasure")
                .slots("hand")
                .describe("A thrown trident that lands while it", "rains, or in water, opens a whirlpool",
                        "that pulls mobs in for 3 seconds.", "Radius: 4 + 2 per level"));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLand(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Trident trident) || !(trident.getShooter() instanceof Player player)) {
            return;
        }
        int level = level(player, trident.getItemStack());
        Location center = trident.getLocation();
        boolean wet = center.getBlock().isLiquid() || center.getWorld().hasStorm()
                && center.getBlock().getLightFromSky() >= 14;
        if (level == 0 || !wet || !proc(player, level)) {
            return;
        }
        double radius = 4 + 2 * level;
        Fx.sound(center, Sound.ENTITY_GENERIC_SPLASH, 1.5f, 0.6f);
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ > 60) {
                    cancel();
                    return;
                }
                double angle = ticks * 0.5;
                for (int arm = 0; arm < 3; arm++) {
                    double a = angle + arm * Math.PI * 2 / 3;
                    double r = radius * (1 - (ticks % 20) / 20.0);
                    Fx.burst(center.clone().add(Math.cos(a) * r, 0.2, Math.sin(a) * r), Particle.SPLASH, 3, 0.1, 0);
                    Fx.burst(center.clone().add(Math.cos(a) * r * 0.5, 0.3, Math.sin(a) * r * 0.5), Particle.BUBBLE_POP, 2, 0.1, 0);
                }
                if (ticks % 10 == 0) {
                    Fx.sound(center, Sound.BLOCK_BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 0.6f, 1f);
                }
                for (LivingEntity entity : center.getNearbyLivingEntities(radius)) {
                    if (entity == player) {
                        continue;
                    }
                    Vector pull = center.toVector().subtract(entity.getLocation().toVector());
                    if (pull.lengthSquared() > 0.5) {
                        entity.setVelocity(entity.getVelocity().multiply(0.6).add(pull.normalize().multiply(0.22)));
                    }
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }
}
