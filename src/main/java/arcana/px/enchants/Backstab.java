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

public final class Backstab extends ArcanaEnchant {
    public Backstab() {
        super(EnchantInfo.of("backstab", "Backstab", 3, Target.SWORD, Category.MELEE)
                .describe("Hits from behind deal extra damage.", "Bonus: 15% per level"));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (Damage.internal() || event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                || !(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof LivingEntity target)) {
            return;
        }
        int level = mainHand(player);
        if (level == 0) {
            return;
        }
        Vector facing = target.getLocation().getDirection().setY(0);
        Vector fromAttacker = target.getLocation().toVector().subtract(player.getLocation().toVector()).setY(0);
        if (facing.lengthSquared() == 0 || fromAttacker.lengthSquared() == 0
                || facing.normalize().dot(fromAttacker.normalize()) < 0.5 || !proc(player, level)) {
            return;
        }
        event.setDamage(event.getDamage() * (1 + 0.15 * level));
        Location hit = target.getLocation().add(0, target.getHeight() * 0.7, 0);
        Fx.burst(hit, Particle.SMOKE, 10, 0.2, 0.02);
        Fx.burst(hit, Particle.CRIT, 8, 0.3, 0.2);
        Fx.sound(hit, Sound.ENTITY_PLAYER_ATTACK_CRIT, 0.8f, 0.6f);
    }
}
