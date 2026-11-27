package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Fx;
import arcana.px.util.Text;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class Recall extends ArcanaEnchant {
    private static final int CHANNEL = 100;
    private final NamespacedKey usedOn = new NamespacedKey("arcana", "recall_death");
    private final Set<UUID> channeling = new HashSet<>();

    public Recall() {
        super(EnchantInfo.of("recall", "Recall", 1, Target.RECOVERY_COMPASS, Category.UTILITY)
                .structures("chests/ancient_city", "chests/stronghold_corridor")
                .slots("hand")
                .describe("Right-click and stand still for 5", "seconds to return to where you last",
                        "died. Works once per death."));
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND
                || event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        int level = mainHand(player);
        if (level == 0 || channeling.contains(player.getUniqueId())) {
            return;
        }
        Location death = player.getLastDeathLocation();
        int deaths = player.getStatistic(Statistic.DEATHS);
        if (death == null || deaths == 0) {
            player.sendActionBar(Text.info("You haven't died yet."));
            return;
        }
        if (player.getPersistentDataContainer().getOrDefault(usedOn, PersistentDataType.INTEGER, -1) == deaths) {
            player.sendActionBar(Text.info("Already used since your last death."));
            return;
        }
        if (!proc(player, level)) {
            return;
        }
        channel(player, death, deaths);
    }

    private void channel(Player player, Location death, int deaths) {
        channeling.add(player.getUniqueId());
        Location start = player.getLocation();
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                boolean moved = !player.isOnline() || player.getWorld() != start.getWorld()
                        || player.getLocation().distanceSquared(start) > 0.36 || mainHand(player) == 0;
                if (moved) {
                    channeling.remove(player.getUniqueId());
                    if (player.isOnline()) {
                        player.sendActionBar(Text.info("Recall cancelled."));
                    }
                    cancel();
                    return;
                }
                double progress = ticks / (double) CHANNEL;
                double angle = ticks * 0.4;
                Location spiral = player.getLocation().add(Math.cos(angle) * 0.8, progress * 2, Math.sin(angle) * 0.8);
                Fx.burst(spiral, Particle.REVERSE_PORTAL, 3, 0.05, 0);
                if (ticks % 20 == 0) {
                    player.sendActionBar(Text.info("Recalling... " + (5 - ticks / 20) + "s"));
                    Fx.sound(player.getLocation(), Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, 0.6f, 0.8f + (float) progress);
                }
                if (ticks++ >= CHANNEL) {
                    channeling.remove(player.getUniqueId());
                    player.getPersistentDataContainer().set(usedOn, PersistentDataType.INTEGER, deaths);
                    Fx.burst(player.getLocation().add(0, 1, 0), Particle.PORTAL, 40, 0.4, 0.6);
                    player.teleport(death.clone().add(0.5, 0, 0.5));
                    Fx.sound(death, Sound.ENTITY_PLAYER_TELEPORT, 1f, 1f);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }
}
