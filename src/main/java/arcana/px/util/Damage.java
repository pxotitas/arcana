package arcana.px.util;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public final class Damage {
    private static int depth;

    private Damage() {
    }

    // Damage dealt here is ignored by on-hit enchantments, so procs can't chain into each other.
    public static void deal(LivingEntity target, double amount, Entity source) {
        depth++;
        try {
            target.setNoDamageTicks(0);
            if (source == null) {
                target.damage(amount);
            } else {
                target.damage(amount, source);
            }
        } finally {
            depth--;
        }
    }

    public static boolean internal() {
        return depth > 0;
    }
}
