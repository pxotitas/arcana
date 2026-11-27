package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Cooldowns;
import arcana.px.util.Damage;
import arcana.px.util.Fx;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.concurrent.ThreadLocalRandom;

public final class Amber extends ArcanaEnchant {
    private final Cooldowns targets = new Cooldowns();

    public Amber() {
        super(EnchantInfo.of("amber", "Amber", 2, Target.SWORD, Category.MELEE)
                .structures("chests/desert_pyramid", "chests/jungle_temple")
                .describe("Hits can seal the target in amber,", "holding it in place.",
                        "Chance: 8% per level", "Duration: 1s per level"));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (Damage.internal() || event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                || !(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof LivingEntity target)) {
            return;
        }
        int level = mainHand(player);
        if (level == 0 || ThreadLocalRandom.current().nextDouble() > 0.08 * level
                || !targets.ready(target.getUniqueId()) || !proc(player, level)) {
            return;
        }
        int ticks = 20 * level;
        targets.start(target.getUniqueId(), ticks * 50L + 3000);
        seal(target, ticks);
    }

    private void seal(LivingEntity target, int ticks) {
        float width = (float) target.getWidth() + 0.3f;
        float height = (float) target.getHeight() + 0.2f;
        Location base = target.getLocation();
        BlockDisplay shell = base.getWorld().spawn(base, BlockDisplay.class, display -> {
            display.setBlock(Material.HONEY_BLOCK.createBlockData());
            display.setTransformation(new Transformation(new Vector3f(-width / 2, -0.1f, -width / 2),
                    new AxisAngle4f(), new Vector3f(width, height, width), new AxisAngle4f()));
            display.setPersistent(false);
        });
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, ticks, 9, false, false, false));
        Fx.sound(base, Sound.BLOCK_HONEY_BLOCK_PLACE, 1f, 0.7f);
        new BukkitRunnable() {
            int left = ticks;

            @Override
            public void run() {
                if (left-- <= 0 || !target.isValid() || target.isDead()) {
                    Fx.block(shell.getLocation().add(0, height / 2, 0), Material.HONEY_BLOCK.createBlockData(), 30, width / 2);
                    Fx.sound(shell.getLocation(), Sound.BLOCK_HONEY_BLOCK_BREAK, 1f, 1f);
                    shell.remove();
                    cancel();
                    return;
                }
                target.setVelocity(new Vector(0, Math.min(0, target.getVelocity().getY()), 0));
                shell.teleport(target.getLocation());
                if (left % 5 == 0) {
                    Fx.burst(target.getLocation().add(0, height, 0), Particle.FALLING_HONEY, 3, width / 2, 0);
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }
}
