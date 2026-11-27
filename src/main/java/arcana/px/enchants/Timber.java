package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Blocks;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public final class Timber extends ArcanaEnchant {
    private static final int LIMIT = 192;

    public Timber() {
        super(EnchantInfo.of("timber", "Timber", 1, Target.AXE, Category.AXES)
                .describe("Breaking a log fells the whole tree.", "Only works on natural trees with leaves.",
                        "Sneak to break a single log."));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block origin = event.getBlock();
        if (player.isSneaking() || !Tag.LOGS.isTagged(origin.getType())) {
            return;
        }
        ItemStack axe = player.getInventory().getItemInMainHand();
        int level = level(player, axe);
        if (level == 0) {
            return;
        }
        List<Block> logs = collect(origin);
        if (logs.isEmpty() || !proc(player, level)) {
            return;
        }
        Map<Integer, List<Block>> layers = new TreeMap<>();
        for (Block log : logs) {
            layers.computeIfAbsent(log.getY(), y -> new ArrayList<>()).add(log);
        }
        long delay = 1;
        for (List<Block> layer : layers.values()) {
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                for (Block log : layer) {
                    if (!Tag.LOGS.isTagged(log.getType()) || player.getInventory().getItemInMainHand().isEmpty()) {
                        continue;
                    }
                    topple(log.getLocation(), log.getBlockData(), origin.getLocation());
                    Blocks.breakWith(player, log, player.getInventory().getItemInMainHand());
                }
            }, delay++);
        }
    }

    private List<Block> collect(Block origin) {
        Material type = origin.getType();
        Set<Block> seen = new HashSet<>();
        ArrayDeque<Block> queue = new ArrayDeque<>();
        List<Block> logs = new ArrayList<>();
        boolean leaves = false;
        queue.add(origin);
        seen.add(origin);
        while (!queue.isEmpty() && logs.size() < LIMIT) {
            Block block = queue.poll();
            for (int x = -1; x <= 1; x++) {
                for (int y = 0; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        Block next = block.getRelative(x, y, z);
                        if (next.getBlockData() instanceof Leaves leaf && !leaf.isPersistent()) {
                            leaves = true;
                        }
                        if (next.getType() == type && seen.add(next)) {
                            queue.add(next);
                            logs.add(next);
                        }
                    }
                }
            }
        }
        if (!leaves) {
            return List.of();
        }
        logs.sort(Comparator.comparingInt(Block::getY));
        return logs;
    }

    private void topple(Location at, BlockData data, Location pivot) {
        float side = at.getX() >= pivot.getX() ? -1 : 1;
        BlockDisplay display = at.getWorld().spawn(at, BlockDisplay.class, entity -> {
            entity.setBlock(data);
            entity.setPersistent(false);
        });
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            display.setInterpolationDelay(0);
            display.setInterpolationDuration(10);
            display.setTransformation(new Transformation(new Vector3f(0.5f, -0.6f, 0.5f),
                    new AxisAngle4f(0.9f * side, 0, 0, 1), new Vector3f(0.1f), new AxisAngle4f()));
        }, 1L);
        plugin.getServer().getScheduler().runTaskLater(plugin, display::remove, 12L);
    }
}
