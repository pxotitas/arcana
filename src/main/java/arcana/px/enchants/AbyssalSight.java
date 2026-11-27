package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AbyssalSight extends ArcanaEnchant {
    private static final double RANGE = 16;
    private final Map<UUID, Map<UUID, ItemDisplay>> markers = new HashMap<>();

    public AbyssalSight() {
        super(EnchantInfo.of("abyssal_sight", "Abyssal Sight", 1, Target.HELMET, Category.ARMOR)
                .structures("chests/ancient_city", "chests/ancient_city_ice_box")
                .slots("head")
                .describe("Underground, hostile mobs within 16", "blocks get a marker you can see",
                        "through walls."));
    }

    @Override
    protected void onEnable() {
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 10L, 10L);
    }

    private void tick() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            Map<UUID, ItemDisplay> own = markers.computeIfAbsent(player.getUniqueId(), id -> new HashMap<>());
            boolean active = worn(player, EquipmentSlot.HEAD) > 0 && underground(player);
            Set<UUID> seen = new HashSet<>();
            if (active) {
                for (LivingEntity mob : player.getLocation().getNearbyLivingEntities(RANGE)) {
                    if (!(mob instanceof Monster)) {
                        continue;
                    }
                    seen.add(mob.getUniqueId());
                    own.computeIfAbsent(mob.getUniqueId(), id -> mark(player, mob));
                }
            }
            Iterator<Map.Entry<UUID, ItemDisplay>> it = own.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, ItemDisplay> entry = it.next();
                if (!seen.contains(entry.getKey()) || !entry.getValue().isValid()) {
                    entry.getValue().remove();
                    it.remove();
                }
            }
        }
    }

    private ItemDisplay mark(Player viewer, LivingEntity mob) {
        ItemDisplay marker = mob.getWorld().spawn(mob.getLocation(), ItemDisplay.class, display -> {
            display.setItemStack(new ItemStack(Material.ECHO_SHARD));
            display.setBillboard(Display.Billboard.CENTER);
            display.setTransformation(new Transformation(new Vector3f(0, (float) mob.getHeight() * 0.2f + 0.4f, 0),
                    new AxisAngle4f(), new Vector3f(0.4f), new AxisAngle4f()));
            display.setGlowing(true);
            display.setGlowColorOverride(Color.fromRGB(41, 223, 235));
            display.setVisibleByDefault(false);
            display.setPersistent(false);
        });
        mob.addPassenger(marker);
        viewer.showEntity(plugin, marker);
        return marker;
    }

    private static boolean underground(Player player) {
        return player.getLocation().getBlock().getLightFromSky() < 4;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Map<UUID, ItemDisplay> own = markers.remove(event.getPlayer().getUniqueId());
        if (own != null) {
            own.values().forEach(Entity::remove);
        }
    }
}
