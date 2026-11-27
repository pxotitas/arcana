package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Fx;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public final class SoulSiphon extends ArcanaEnchant {
    public SoulSiphon() {
        super(EnchantInfo.of("soul_siphon", "Soul Siphon", 3, Target.SWORD_AXE, Category.MELEE)
                .structures("chests/bastion_treasure", "chests/bastion_other", "chests/nether_bridge")
                .describe("Kills leave a soul orb behind.", "Walking into it heals you.",
                        "Only the killer can take it.", "Heal: 1 heart per level"));
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        LivingEntity dead = event.getEntity();
        Player killer = dead.getKiller();
        if (killer == null || dead instanceof Player && dead == killer) {
            return;
        }
        int level = mainHand(killer);
        if (level == 0) {
            return;
        }
        spawnOrb(dead.getLocation().add(0, 0.8, 0), killer, level);
    }

    private void spawnOrb(Location at, Player owner, int level) {
        ItemDisplay orb = at.getWorld().spawn(at, ItemDisplay.class, display -> {
            display.setItemStack(new ItemStack(Material.SOUL_LANTERN));
            display.setBillboard(Display.Billboard.CENTER);
            display.setTransformation(new Transformation(new Vector3f(), new AxisAngle4f(),
                    new Vector3f(0.45f), new AxisAngle4f()));
            display.setBrightness(new Display.Brightness(15, 15));
            display.setPersistent(false);
        });
        new BukkitRunnable() {
            int age = 0;

            @Override
            public void run() {
                if (age++ > 200 || !owner.isOnline() || owner.getWorld() != orb.getWorld()) {
                    Fx.burst(orb.getLocation(), Particle.SOUL, 6, 0.2, 0.02);
                    orb.remove();
                    cancel();
                    return;
                }
                Location spot = at.clone().add(0, Math.sin(age / 6.0) * 0.15, 0);
                orb.teleport(spot);
                if (age % 3 == 0) {
                    Fx.burst(spot, Particle.SOUL_FIRE_FLAME, 1, 0.15, 0.01);
                }
                if (owner.getLocation().add(0, 1, 0).distanceSquared(spot) < 2.25) {
                    if (proc(owner, level)) {
                        double max = owner.getAttribute(Attribute.MAX_HEALTH).getValue();
                        owner.setHealth(Math.min(max, owner.getHealth() + 2.0 * level));
                        Fx.burst(owner.getLocation().add(0, 1, 0), Particle.SOUL, 12, 0.4, 0.03);
                        Fx.sound(spot, Sound.PARTICLE_SOUL_ESCAPE, 1.2f, 1.3f);
                    }
                    orb.remove();
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }
}
