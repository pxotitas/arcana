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
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public final class Mirror extends ArcanaEnchant {
    public Mirror() {
        super(EnchantInfo.of("mirror", "Mirror", 1, Target.SHIELD, Category.ARMOR)
                .trade()
                .slots("hand")
                .describe("Projectiles you block are sent back", "at whoever fired them."));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        if (!(event.getHitEntity() instanceof Player player) || !player.isBlocking() || projectile instanceof Trident
                || !(projectile.getShooter() instanceof LivingEntity shooter) || shooter == player) {
            return;
        }
        ItemStack main = player.getInventory().getItemInMainHand();
        ItemStack shield = main.getType() == Material.SHIELD ? main : player.getInventory().getItemInOffHand();
        int level = level(player, shield);
        Vector facing = player.getLocation().getDirection().setY(0);
        Vector incoming = projectile.getVelocity().clone().setY(0).multiply(-1);
        if (level == 0 || facing.lengthSquared() == 0 || incoming.lengthSquared() == 0
                || facing.normalize().dot(incoming.normalize()) < 0.2 || !proc(player, level)) {
            return;
        }
        event.setCancelled(true);
        Location aim = shooter.getEyeLocation().subtract(0, 0.3, 0);
        Vector back = aim.toVector().subtract(projectile.getLocation().toVector()).normalize()
                .multiply(Math.max(1.2, projectile.getVelocity().length()));
        projectile.setShooter(player);
        projectile.setVelocity(back);
        Location at = projectile.getLocation();
        Fx.burst(at, Particle.WAX_ON, 10, 0.3, 0.5);
        Fx.sound(at, Sound.ITEM_SHIELD_BLOCK, 1f, 1.5f);
        Fx.sound(at, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1f, 1.2f);
    }
}
