package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Damage;
import arcana.px.util.Fx;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public final class Graviton extends ArcanaEnchant {
    public Graviton() {
        super(EnchantInfo.of("graviton", "Graviton", 3, Target.MACE, Category.HEAVY)
                .structures("chests/trial_chambers/reward_ominous", "chests/trial_chambers/reward_rare")
                .describe("Smash attacks pull nearby mobs into", "the point of impact.",
                        "Radius: 3 + 1 per level", "Extra damage: 1 per level"));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSmash(EntityDamageByEntityEvent event) {
        if (Damage.internal() || event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                || !(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof LivingEntity target)
                || player.getFallDistance() < 1.5f) {
            return;
        }
        int level = mainHand(player);
        if (level == 0 || !proc(player, level)) {
            return;
        }
        Location impact = target.getLocation();
        double radius = 3 + level;
        for (int i = 0; i < 3; i++) {
            Fx.ring(impact.clone().add(0, 0.2 + i * 0.4, 0), radius - i, Particle.REVERSE_PORTAL, 24);
        }
        Fx.burst(impact.clone().add(0, 0.5, 0), Particle.PORTAL, 60, 0.5, 1.2);
        Fx.sound(impact, Sound.BLOCK_RESPAWN_ANCHOR_DEPLETE, 1f, 0.6f);
        for (LivingEntity nearby : impact.getNearbyLivingEntities(radius)) {
            if (nearby == player || nearby == target) {
                continue;
            }
            Vector pull = impact.toVector().subtract(nearby.getLocation().toVector());
            if (pull.lengthSquared() > 0.25) {
                nearby.setVelocity(pull.normalize().multiply(0.9).setY(0.25));
            }
            Damage.deal(nearby, level, player);
        }
    }
}
