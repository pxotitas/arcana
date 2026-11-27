package arcana.px.util;

import arcana.px.api.Arcana;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

public final class Blocks {
    private Blocks() {
    }

    // Used by multi-block breakers so Smelting Touch still applies to the extra blocks.
    public static void breakWith(Player player, Block block, ItemStack tool) {
        boolean smelt = Arcana.find("smelting_touch").map(e -> Arcana.level(player, tool, e) > 0).orElse(false);
        if (!smelt) {
            block.breakNaturally(tool, true, true);
        } else {
            Collection<ItemStack> drops = block.getDrops(tool, player);
            block.getWorld().playSound(block.getLocation(), block.getBlockData().getSoundGroup().getBreakSound(), 1f, 1f);
            Fx.block(block.getLocation().add(0.5, 0.5, 0.5), block.getBlockData(), 12, 0.3);
            block.setType(Material.AIR);
            for (ItemStack drop : drops) {
                block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), Smelting.smelt(drop));
            }
        }
        if (player.getGameMode() != org.bukkit.GameMode.CREATIVE) {
            player.damageItemStack(EquipmentSlot.HAND, 1);
        }
    }

    public static boolean breakable(Block block, ItemStack tool) {
        Material type = block.getType();
        return !type.isAir() && type.getHardness() >= 0 && !block.isLiquid() && block.isPreferredTool(tool);
    }
}
