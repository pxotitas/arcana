package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Fx;
import org.bukkit.Color;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class Anchor extends ArcanaEnchant {
    private final NamespacedKey modifier = new NamespacedKey("arcana", "anchor");

    public Anchor() {
        super(EnchantInfo.of("anchor", "Anchor", 1, Target.BOOTS, Category.ARMOR)
                .trade()
                .slots("feet")
                .describe("While sneaking you can't be knocked", "back and you get Resistance I."));
    }

    @Override
    protected void onEnable() {
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 5L, 5L);
    }

    private void tick() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            boolean active = player.isSneaking() && player.getLocation().subtract(0, 0.1, 0).getBlock().isSolid() && worn(player, EquipmentSlot.FEET) > 0;
            boolean had = apply(player, Attribute.KNOCKBACK_RESISTANCE, active);
            apply(player, Attribute.EXPLOSION_KNOCKBACK_RESISTANCE, active);
            if (!active) {
                continue;
            }
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 10, 0, true, false, true));
            Fx.dustRing(player.getLocation().add(0, 0.05, 0), 0.6, Color.fromRGB(70, 70, 80), 0.9f, 10);
            if (!had) {
                Fx.sound(player.getLocation(), Sound.BLOCK_CHAIN_PLACE, 0.7f, 0.8f);
            }
        }
    }

    private boolean apply(Player player, Attribute attribute, boolean active) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return false;
        }
        boolean present = instance.getModifier(modifier) != null;
        if (active && !present) {
            instance.addTransientModifier(new AttributeModifier(modifier, 1.0,
                    AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.ANY));
        } else if (!active && present) {
            instance.removeModifier(modifier);
        }
        return present;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        apply(event.getPlayer(), Attribute.KNOCKBACK_RESISTANCE, false);
        apply(event.getPlayer(), Attribute.EXPLOSION_KNOCKBACK_RESISTANCE, false);
    }
}
