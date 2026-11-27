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
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class Boomerang extends ArcanaEnchant {
    private static final double RANGE = 12;
    private static final double SPEED = 1.1;

    public Boomerang() {
        super(EnchantInfo.of("boomerang", "Boomerang", 1, Target.AXE, Category.AXES)
                .structures("chests/woodland_mansion", "chests/pillager_outpost")
                .describe("Right-click the air to throw a spinning", "copy of the axe. It cuts through mobs",
                        "on the way out and on the way back.", "Damage: 7, cooldown: 2s"));
    }

    @EventHandler
    public void onThrow(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR || event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack axe = player.getInventory().getItemInMainHand();
        int level = level(player, axe);
        if (level == 0 || player.hasCooldown(axe.getType()) || !proc(player, level)) {
            return;
        }
        player.setCooldown(axe.getType(), 40);
        launch(player, axe.clone());
    }

    private void launch(Player owner, ItemStack copy) {
        Location start = owner.getEyeLocation().subtract(0, 0.3, 0);
        Vector direction = start.getDirection().normalize();
        ItemDisplay blade = start.getWorld().spawn(start, ItemDisplay.class, display -> {
            display.setItemStack(copy);
            display.setTeleportDuration(1);
            display.setPersistent(false);
        });
        Fx.sound(start, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 1.4f);
        new BukkitRunnable() {
            final Set<UUID> hitOut = new HashSet<>();
            final Set<UUID> hitBack = new HashSet<>();
            Location position = start.clone();
            boolean returning = false;
            double travelled = 0;
            int ticks = 0;
            float spin = 0;

            @Override
            public void run() {
                if (!owner.isOnline() || owner.getWorld() != blade.getWorld() || ticks++ > 80) {
                    blade.remove();
                    cancel();
                    return;
                }
                Vector step;
                if (!returning) {
                    step = direction.clone().multiply(SPEED);
                    travelled += SPEED;
                    Location next = position.clone().add(step);
                    if (travelled >= RANGE || next.getBlock().isSolid()) {
                        returning = true;
                        if (next.getBlock().isSolid()) {
                            Fx.sound(position, Sound.ITEM_AXE_STRIP, 1f, 1.5f);
                            return;
                        }
                    }
                } else {
                    Vector toOwner = owner.getEyeLocation().subtract(0, 0.4, 0).toVector().subtract(position.toVector());
                    if (toOwner.lengthSquared() < 1.5) {
                        Fx.sound(owner.getLocation(), Sound.ITEM_ARMOR_EQUIP_IRON, 0.7f, 1.6f);
                        blade.remove();
                        cancel();
                        return;
                    }
                    step = toOwner.normalize().multiply(SPEED * 1.2);
                }
                position.add(step);
                blade.teleport(position);
                spin += 0.9f;
                blade.setInterpolationDelay(0);
                blade.setInterpolationDuration(1);
                blade.setTransformation(new Transformation(new Vector3f(), new AxisAngle4f(spin, 0, 0, 1),
                        new Vector3f(1.1f), new AxisAngle4f()));
                Fx.burst(position, Particle.SWEEP_ATTACK, 1, 0, 0);
                Set<UUID> hit = returning ? hitBack : hitOut;
                for (LivingEntity target : position.getNearbyLivingEntities(1.2)) {
                    if (target != owner && hit.add(target.getUniqueId())) {
                        Damage.deal(target, 7, owner);
                        Fx.burst(target.getLocation().add(0, 1, 0), Particle.CRIT, 8, 0.3, 0.1);
                    }
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }
}
