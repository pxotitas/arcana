package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Category;
import arcana.px.enchant.EnchantInfo;
import arcana.px.enchant.Target;
import arcana.px.util.Blocks;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

public final class Excavation extends ArcanaEnchant {
    private boolean breaking;

    public Excavation() {
        super(EnchantInfo.of("excavation", "Excavation", 2, Target.DIGGER, Category.TOOLS)
                .describe("Mines a 3x3 area around the block.", "Level II also digs one block deeper.",
                        "Sneak to mine a single block."));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (breaking || player.isSneaking()) {
            return;
        }
        ItemStack tool = player.getInventory().getItemInMainHand();
        int level = level(player, tool);
        Block origin = event.getBlock();
        if (level == 0 || !origin.isPreferredTool(tool) || !proc(player, level)) {
            return;
        }
        BlockFace facing = facing(player);
        breaking = true;
        try {
            for (int depth = 0; depth < Math.min(level, 2); depth++) {
                Block layer = origin.getRelative(facing, depth);
                for (int a = -1; a <= 1; a++) {
                    for (int b = -1; b <= 1; b++) {
                        Block block = offset(layer, facing, a, b);
                        if (block.equals(origin) || !Blocks.breakable(block, tool)) {
                            continue;
                        }
                        if (player.getInventory().getItemInMainHand().isEmpty()) {
                            return;
                        }
                        Blocks.breakWith(player, block, player.getInventory().getItemInMainHand());
                    }
                }
            }
        } finally {
            breaking = false;
        }
    }

    private static BlockFace facing(Player player) {
        float pitch = player.getLocation().getPitch();
        if (pitch > 55) {
            return BlockFace.DOWN;
        }
        if (pitch < -55) {
            return BlockFace.UP;
        }
        return player.getFacing();
    }

    private static Block offset(Block block, BlockFace facing, int a, int b) {
        return switch (facing) {
            case UP, DOWN -> block.getRelative(a, 0, b);
            case EAST, WEST -> block.getRelative(0, a, b);
            default -> block.getRelative(a, b, 0);
        };
    }
}
