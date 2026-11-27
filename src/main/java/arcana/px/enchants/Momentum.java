package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Damage;
import arcana.px.util.Fx;
import org.bukkit.Color;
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

public final class Momentum extends ArcanaEnchant {
    private static final int MAX_STACKS = 5;
    private final Map<UUID, Integer> stacks = new HashMap<>();
    private final Map<UUID, Long> lastHit = new HashMap<>();

    public Momentum() {
        super(EnchantInfo.of("momentum", "Momentum", 3, Target.SWORD_AXE, Category.MELEE)
                .describe("Hits landed within 2 seconds of each", "other build up stacks, up to 5.",
                        "Each stack: +4% damage per level"));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (Damage.internal() || event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                || !(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof LivingEntity)) {
            return;
        }
        int level = mainHand(player);
        if (level == 0) {
            return;
        }
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        int current = now - lastHit.getOrDefault(id, 0L) <= 2000 ? stacks.getOrDefault(id, 0) : 0;
        lastHit.put(id, now);
        if (current > 0 && proc(player, level)) {
            event.setDamage(event.getDamage() * (1 + current * 0.04 * level));
        }
        int next = Math.min(MAX_STACKS, current + 1);
        stacks.put(id, next);
        float shade = next / (float) MAX_STACKS;
        Fx.dustRing(player.getLocation().add(0, 0.1, 0), 0.5 + next * 0.12,
                Color.fromRGB(255, (int) (220 - 160 * shade), 40), 0.8f, 8 + next * 3);
        if (next == MAX_STACKS && current < MAX_STACKS) {
            Fx.sound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 0.6f, 1.8f);
        }
    }
}
