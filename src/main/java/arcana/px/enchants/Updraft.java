package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Cooldowns;
import arcana.px.util.Fx;
import arcana.px.util.Text;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Updraft extends ArcanaEnchant {
    private final Map<UUID, Long> lastTap = new HashMap<>();
    private final Cooldowns cooldowns = new Cooldowns();

    public Updraft() {
        super(EnchantInfo.of("updraft", "Updraft", 2, Target.ELYTRA, Category.ARMOR)
                .structures("chests/end_city_treasure")
                .slots("chest")
                .describe("While gliding, double-tap sneak for", "a burst of wind that pushes you forward.",
                        "Cooldown: 6s, 4s at level II"));
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        if (!event.isSneaking() || !player.isGliding()) {
            return;
        }
        long now = System.currentTimeMillis();
        Long previous = lastTap.put(player.getUniqueId(), now);
        if (previous == null || now - previous > 400) {
            return;
        }
        lastTap.remove(player.getUniqueId());
        int level = worn(player, EquipmentSlot.CHEST);
        if (level == 0) {
            return;
        }
        if (!cooldowns.ready(player.getUniqueId())) {
            player.sendActionBar(Text.info("Updraft: " + (cooldowns.remaining(player.getUniqueId()) / 1000 + 1) + "s"));
            return;
        }
        if (!proc(player, level)) {
            return;
        }
        cooldowns.start(player.getUniqueId(), level >= 2 ? 4000 : 6000);
        Vector boost = player.getLocation().getDirection().normalize().multiply(1.3 + 0.4 * level).add(new Vector(0, 0.3, 0));
        player.setVelocity(player.getVelocity().add(boost));
        Location at = player.getLocation();
        Fx.burst(at, Particle.GUST, 2, 0.3, 0);
        Fx.burst(at, Particle.SMALL_GUST, 12, 0.6, 0.05);
        Fx.sound(at, Sound.ENTITY_WIND_CHARGE_WIND_BURST, 0.8f, 1.1f);
    }
}
