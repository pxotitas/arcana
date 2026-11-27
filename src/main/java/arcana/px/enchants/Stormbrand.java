package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Damage;
import arcana.px.util.Fx;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class Stormbrand extends ArcanaEnchant {
    private final Map<UUID, Integer> hits = new HashMap<>();

    public Stormbrand() {
        super(EnchantInfo.of("stormbrand", "Stormbrand", 3, Target.AXE, Category.AXES)
                .structures("chests/trial_chambers/reward_ominous", "chests/trial_chambers/reward_rare",
                        "chests/trial_chambers/corridor")
                .describe("Every fifth hit calls down lightning", "that chains to up to 3 nearby mobs.",
                        "Chain damage: 2 per level"));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (Damage.internal() || event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                || !(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof LivingEntity target)) {
            return;
        }
        int level = mainHand(player);
        if (level == 0) {
            return;
        }
        int count = hits.merge(player.getUniqueId(), 1, Integer::sum);
        if (count < 5 || !proc(player, level)) {
            return;
        }
        hits.put(player.getUniqueId(), 0);
        target.getWorld().strikeLightningEffect(target.getLocation());
        Location from = target.getLocation().add(0, target.getHeight() / 2, 0);
        List<LivingEntity> chain = target.getLocation().getNearbyLivingEntities(6).stream()
                .filter(entity -> entity != target && entity != player)
                .sorted(Comparator.comparingDouble(entity -> entity.getLocation().distanceSquared(target.getLocation())))
                .limit(3)
                .toList();
        for (LivingEntity next : chain) {
            Location to = next.getLocation().add(0, next.getHeight() / 2, 0);
            Fx.line(from, to, Particle.ELECTRIC_SPARK, 0.25);
            Damage.deal(next, 2.0 * level, player);
            from = to;
        }
    }
}
