package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Cooldowns;
import arcana.px.util.Fx;
import arcana.px.util.Text;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class VeinSeeker extends ArcanaEnchant {
    private static final int MAX_MARKERS = 48;
    private final Map<UUID, String> lastOre = new HashMap<>();
    private final Cooldowns cooldowns = new Cooldowns();

    public VeinSeeker() {
        super(EnchantInfo.of("vein_seeker", "Vein Seeker", 3, Target.PICKAXE, Category.TOOLS)
                .trade()
                .describe("Remembers the last ore you mined.", "Sneak and right-click to outline that ore",
                        "nearby, through walls, for 5 seconds.", "Radius: 6 + 3 per level, cooldown: 10s"));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMine(BlockBreakEvent event) {
        String family = family(event.getBlock().getType());
        if (family != null && mainHand(event.getPlayer()) > 0) {
            lastOre.put(event.getPlayer().getUniqueId(), family);
        }
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!player.isSneaking() || event.getHand() != EquipmentSlot.HAND
                || event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        int level = mainHand(player);
        if (level == 0) {
            return;
        }
        String family = lastOre.get(player.getUniqueId());
        if (family == null) {
            player.sendActionBar(Text.info("Mine an ore first."));
            return;
        }
        if (!cooldowns.ready(player.getUniqueId())) {
            player.sendActionBar(Text.info("Vein Seeker: " + (cooldowns.remaining(player.getUniqueId()) / 1000 + 1) + "s"));
            return;
        }
        if (!proc(player, level)) {
            return;
        }
        cooldowns.start(player.getUniqueId(), 10_000);
        reveal(player, family, 6 + 3 * level);
    }

    private void reveal(Player player, String family, int radius) {
        Block center = player.getLocation().getBlock();
        List<Block> found = new ArrayList<>();
        for (int x = -radius; x <= radius && found.size() < MAX_MARKERS; x++) {
            for (int y = -radius; y <= radius && found.size() < MAX_MARKERS; y++) {
                for (int z = -radius; z <= radius && found.size() < MAX_MARKERS; z++) {
                    Block block = center.getRelative(x, y, z);
                    if (family.equals(family(block.getType()))) {
                        found.add(block);
                    }
                }
            }
        }
        Color glow = color(family);
        for (Block block : found) {
            BlockDisplay marker = block.getWorld().spawn(block.getLocation(), BlockDisplay.class, display -> {
                display.setBlock(block.getBlockData());
                display.setTransformation(new Transformation(new Vector3f(0.02f), new AxisAngle4f(),
                        new Vector3f(0.96f), new AxisAngle4f()));
                display.setGlowing(true);
                display.setGlowColorOverride(glow);
                display.setVisibleByDefault(false);
                display.setPersistent(false);
            });
            player.showEntity(plugin, marker);
            plugin.getServer().getScheduler().runTaskLater(plugin, marker::remove, 100L);
        }
        Fx.sound(player.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1f, found.isEmpty() ? 0.6f : 1.4f);
        player.sendActionBar(Text.info(found.isEmpty() ? "Nothing nearby." : "Found " + found.size() + " blocks."));
    }

    private static String family(Material type) {
        String name = type.name();
        if (type == Material.ANCIENT_DEBRIS) {
            return "ANCIENT_DEBRIS";
        }
        if (!name.endsWith("_ORE")) {
            return null;
        }
        return name.replace("DEEPSLATE_", "").replace("NETHER_", "");
    }

    private static Color color(String family) {
        return switch (family) {
            case "DIAMOND_ORE" -> Color.AQUA;
            case "EMERALD_ORE" -> Color.LIME;
            case "GOLD_ORE" -> Color.YELLOW;
            case "REDSTONE_ORE" -> Color.RED;
            case "LAPIS_ORE" -> Color.BLUE;
            case "COPPER_ORE" -> Color.ORANGE;
            case "ANCIENT_DEBRIS" -> Color.MAROON;
            case "QUARTZ_ORE" -> Color.WHITE;
            default -> Color.SILVER;
        };
    }
}
