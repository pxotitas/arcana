package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Cooldowns;
import arcana.px.util.Fx;
import arcana.px.util.Text;
import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public final class PhaseStep extends ArcanaEnchant {
    private static final double DISTANCE = 6;
    private final Cooldowns cooldowns = new Cooldowns();

    public PhaseStep() {
        super(EnchantInfo.of("phase_step", "Phase Step", 1, Target.LEGGINGS, Category.ARMOR)
                .structures("chests/end_city_treasure")
                .slots("legs")
                .describe("Jump while sneaking to blink up to", "6 blocks in the direction you're facing.",
                        "Cooldown: 5s"));
    }

    @EventHandler(ignoreCancelled = true)
    public void onJump(PlayerJumpEvent event) {
        Player player = event.getPlayer();
        if (!player.isSneaking()) {
            return;
        }
        int level = worn(player, EquipmentSlot.LEGS);
        if (level == 0) {
            return;
        }
        if (!cooldowns.ready(player.getUniqueId())) {
            player.sendActionBar(Text.info("Phase Step: " + (cooldowns.remaining(player.getUniqueId()) / 1000 + 1) + "s"));
            return;
        }
        Location from = player.getLocation();
        Vector direction = from.getDirection().setY(0);
        if (direction.lengthSquared() == 0) {
            return;
        }
        direction.normalize();
        RayTraceResult hit = player.getWorld().rayTraceBlocks(from.clone().add(0, 0.5, 0), direction, DISTANCE,
                FluidCollisionMode.NEVER, true);
        double reach = hit == null ? DISTANCE : Math.max(0, hit.getHitPosition().distance(from.toVector()) - 0.8);
        Location to = from.clone().add(direction.clone().multiply(reach));
        if (reach < 1 || to.getBlock().isSolid() || to.clone().add(0, 1, 0).getBlock().isSolid() || !proc(player, level)) {
            return;
        }
        event.setCancelled(true);
        cooldowns.start(player.getUniqueId(), 5000);
        Fx.line(from.clone().add(0, 1, 0), to.clone().add(0, 1, 0), Particle.REVERSE_PORTAL, 0.3);
        Fx.burst(from.clone().add(0, 1, 0), Particle.PORTAL, 30, 0.3, 0.5);
        player.teleport(to);
        player.setFallDistance(0);
        Fx.sound(to, Sound.ENTITY_ENDERMAN_TELEPORT, 0.7f, 1.4f);
    }
}
