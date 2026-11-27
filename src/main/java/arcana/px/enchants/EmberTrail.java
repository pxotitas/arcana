package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Fx;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public final class EmberTrail extends ArcanaEnchant {
    private static final int LIFETIME = 60;
    private final List<Ember> embers = new ArrayList<>();

    private record Ember(Location at, UUID owner, int level, int[] age) {
    }

    public EmberTrail() {
        super(EnchantInfo.of("ember_trail", "Ember Trail", 2, Target.BOOTS, Category.ARMOR)
                .structures("chests/nether_bridge", "chests/bastion_bridge")
                .slots("feet")
                .conflicts(EnchantmentKeys.FROST_WALKER)
                .describe("Sprinting leaves a trail of embers", "that sets other mobs on fire.",
                        "It never burns you or the world.", "Burn: 2s per level"));
    }

    @Override
    protected void onEnable() {
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 4L, 4L);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!event.hasChangedBlock() || !player.isSprinting() || !player.getLocation().subtract(0, 0.1, 0).getBlock().isSolid()) {
            return;
        }
        int level = worn(player, EquipmentSlot.FEET);
        if (level > 0 && embers.size() < 600) {
            embers.add(new Ember(event.getFrom().clone().add(0, 0.1, 0), player.getUniqueId(), level, new int[1]));
        }
    }

    private void tick() {
        Iterator<Ember> it = embers.iterator();
        while (it.hasNext()) {
            Ember ember = it.next();
            ember.age[0] += 4;
            if (ember.age[0] > LIFETIME || !ember.at.isWorldLoaded()) {
                it.remove();
                continue;
            }
            Fx.burst(ember.at, Particle.SMALL_FLAME, 2, 0.2, 0.005);
            if (ember.age[0] % 12 == 0) {
                Fx.burst(ember.at, Particle.LAVA, 1, 0.1, 0);
            }
            for (LivingEntity entity : ember.at.getNearbyLivingEntities(0.9)) {
                if (!entity.getUniqueId().equals(ember.owner) && !(entity instanceof Player)) {
                    Player owner = plugin.getServer().getPlayer(ember.owner);
                    if (entity.getFireTicks() <= 0 && owner != null && proc(owner, ember.level)) {
                        entity.setFireTicks(40 * ember.level);
                    }
                }
            }
        }
    }
}
