package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Cooldowns;
import arcana.px.util.Fx;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.util.Vector;

public final class Grapple extends ArcanaEnchant {
    private final Cooldowns cooldowns = new Cooldowns();

    public Grapple() {
        super(EnchantInfo.of("grapple", "Grapple", 1, Target.FISHING_ROD, Category.UTILITY)
                .trade()
                .slots("hand")
                .describe("Reel in while the hook is stuck on", "a block to pull yourself towards it.",
                        "Cooldown: 1.5s"));
    }

    @EventHandler(ignoreCancelled = true)
    public void onReel(PlayerFishEvent event) {
        Player player = event.getPlayer();
        FishHook hook = event.getHook();
        boolean anchored = event.getState() == PlayerFishEvent.State.IN_GROUND
                || event.getState() == PlayerFishEvent.State.REEL_IN && hook.isOnGround();
        if (!anchored) {
            return;
        }
        int level = Math.max(mainHand(player), level(player, player.getInventory().getItemInOffHand()));
        if (level == 0 || !cooldowns.ready(player.getUniqueId()) || !proc(player, level)) {
            return;
        }
        cooldowns.start(player.getUniqueId(), 1500);
        Location target = hook.getLocation();
        Vector pull = target.toVector().subtract(player.getLocation().toVector());
        double distance = pull.length();
        Vector velocity = pull.normalize().multiply(Math.min(2.4, 0.5 + distance * 0.12)).add(new Vector(0, 0.45, 0));
        player.setVelocity(velocity);
        player.setFallDistance(0);
        Fx.line(player.getLocation().add(0, 1, 0), target, Particle.CRIT, 0.5);
        Fx.sound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1f, 0.7f);
    }
}
