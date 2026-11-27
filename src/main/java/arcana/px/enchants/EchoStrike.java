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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class EchoStrike extends ArcanaEnchant {
    private final Map<UUID, int[]> hits = new HashMap<>();
    private final Map<UUID, Long> lastHit = new HashMap<>();

    public EchoStrike() {
        super(EnchantInfo.of("echo_strike", "Echo Strike", 3, Target.SWORD, Category.MELEE)
                .structures("chests/ancient_city")
                .describe("Every third hit releases a sonic echo", "that repeats part of the damage",
                        "to everything within 3 blocks.", "Echo: 25% of the hit per level"));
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
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        int[] count = hits.computeIfAbsent(id, key -> new int[1]);
        if (now - lastHit.getOrDefault(id, 0L) > 4000) {
            count[0] = 0;
        }
        lastHit.put(id, now);
        if (++count[0] < 3 || !proc(player, level)) {
            return;
        }
        count[0] = 0;
        double echo = event.getFinalDamage() * 0.25 * level;
        Location center = target.getLocation().add(0, target.getHeight() / 2, 0);
        Fx.burst(center, Particle.SONIC_BOOM, 1, 0, 0);
        Fx.burst(center, Particle.SCULK_SOUL, 14, 1.2, 0.02);
        Fx.sound(center, Sound.ENTITY_WARDEN_SONIC_BOOM, 0.4f, 1.6f);
        for (LivingEntity nearby : center.getNearbyLivingEntities(3)) {
            if (nearby != player) {
                Damage.deal(nearby, echo, player);
            }
        }
    }
}
