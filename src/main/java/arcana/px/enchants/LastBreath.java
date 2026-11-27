package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Fx;
import arcana.px.util.Text;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class LastBreath extends ArcanaEnchant {
    private static final long COOLDOWN = 10 * 60 * 1000L;
    private final NamespacedKey readyAt = new NamespacedKey("arcana", "last_breath");

    public LastBreath() {
        super(EnchantInfo.of("last_breath", "Last Breath", 1, Target.CHESTPLATE, Category.ARMOR)
                .structures("chests/end_city_treasure")
                .slots("chest")
                .describe("A hit that would kill you leaves you", "at one heart instead, with some",
                        "absorption. Cooldown: 10 minutes.", "Totems are used first."));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || event.getFinalDamage() < player.getHealth()
                + player.getAbsorptionAmount()) {
            return;
        }
        EntityDamageEvent.DamageCause cause = event.getCause();
        if (cause == EntityDamageEvent.DamageCause.VOID || cause == EntityDamageEvent.DamageCause.KILL
                || holdingTotem(player)) {
            return;
        }
        int level = worn(player, EquipmentSlot.CHEST);
        long ready = player.getPersistentDataContainer().getOrDefault(readyAt, PersistentDataType.LONG, 0L);
        if (level == 0 || System.currentTimeMillis() < ready || !proc(player, level)) {
            return;
        }
        event.setCancelled(true);
        player.getPersistentDataContainer().set(readyAt, PersistentDataType.LONG, System.currentTimeMillis() + COOLDOWN);
        player.setHealth(Math.min(player.getHealth(), 2.0));
        player.setFireTicks(0);
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 200, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 100, 1));
        Location at = player.getLocation().add(0, 1, 0);
        Fx.burst(at, Particle.TOTEM_OF_UNDYING, 40, 0.5, 0.4);
        Fx.burst(at, Particle.SOUL, 15, 0.5, 0.05);
        Fx.sound(at, Sound.ITEM_TOTEM_USE, 0.6f, 1.4f);
        player.sendActionBar(Text.plain("Last Breath saved you.", NamedTextColor.GOLD));
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                player.sendMessage(Text.info("Last Breath is ready again."));
            }
        }, COOLDOWN / 50);
    }

    private static boolean holdingTotem(Player player) {
        return player.getInventory().getItemInMainHand().getType() == Material.TOTEM_OF_UNDYING
                || player.getInventory().getItemInOffHand().getType() == Material.TOTEM_OF_UNDYING;
    }
}
