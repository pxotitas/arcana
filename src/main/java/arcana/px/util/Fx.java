package arcana.px.util;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.data.BlockData;
import org.bukkit.util.Vector;

public final class Fx {
    private Fx() {
    }

    public static void burst(Location at, Particle particle, int count, double spread, double speed) {
        if (particle.getDataType() != Void.class) {
            return;
        }
        at.getWorld().spawnParticle(particle, at, count, spread, spread, spread, speed);
    }

    public static void dust(Location at, Color color, float size, int count, double spread) {
        at.getWorld().spawnParticle(Particle.DUST, at, count, spread, spread, spread, 0, new Particle.DustOptions(color, size));
    }

    public static void block(Location at, BlockData data, int count, double spread) {
        at.getWorld().spawnParticle(Particle.BLOCK, at, count, spread, spread, spread, 0, data);
    }

    public static void line(Location from, Location to, Particle particle, double step) {
        Vector delta = to.toVector().subtract(from.toVector());
        double length = delta.length();
        if (length == 0) {
            return;
        }
        Vector direction = delta.normalize().multiply(step);
        Location cursor = from.clone();
        for (double travelled = 0; travelled < length; travelled += step) {
            burst(cursor, particle, 1, 0, 0);
            cursor.add(direction);
        }
    }

    public static void ring(Location center, double radius, Particle particle, int points) {
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2 * i / points;
            burst(center.clone().add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius), particle, 1, 0, 0);
        }
    }

    public static void dustRing(Location center, double radius, Color color, float size, int points) {
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2 * i / points;
            dust(center.clone().add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius), color, size, 1, 0);
        }
    }

    public static void sound(Location at, Sound sound, float volume, float pitch) {
        at.getWorld().playSound(at, sound, volume, pitch);
    }
}
