package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Damage;
import arcana.px.util.Fx;
import org.bukkit.Color;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class Hemorrhage extends ArcanaEnchant {
    private static final Color BLOOD = Color.fromRGB(140, 10, 20);
    private final Map<UUID, Integer> bleeding = new HashMap<>();

    public Hemorrhage() {
        super(EnchantInfo.of("hemorrhage", "Hemorrhage", 3, Target.SWORD, Category.MELEE)
                .describe("Hits can open a wound that bleeds", "for a few seconds.",
                        "Chance: 20% + 10% per level", "Duration: 2s + 1s per level"));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (Damage.internal() || event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                || !(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof LivingEntity target)) {
            return;
        }
        int level = mainHand(player);
        if (level == 0 || ThreadLocalRandom.current().nextDouble() > 0.2 + 0.1 * level || !proc(player, level)) {
            return;
        }
        boolean fresh = !bleeding.containsKey(target.getUniqueId());
        bleeding.put(target.getUniqueId(), 2 + level);
        if (fresh) {
            bleed(target);
        }
    }

    private void bleed(LivingEntity target) {
        new BukkitRunnable() {
            @Override
            public void run() {
                Integer left = bleeding.get(target.getUniqueId());
                if (left == null || left <= 0 || !target.isValid() || target.isDead()) {
                    bleeding.remove(target.getUniqueId());
                    cancel();
                    return;
                }
                bleeding.put(target.getUniqueId(), left - 1);
                Fx.dust(target.getLocation().add(0, target.getHeight() * 0.6, 0), BLOOD, 1.2f, 12, 0.25);
                Damage.deal(target, 1.0, null);
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }
}
