package arcana.px.enchants;

import arcana.px.enchant.ArcanaEnchant;

import java.util.List;

public final class Enchants {
    private static final List<ArcanaEnchant> ALL = List.of(
            new Hemorrhage(), new EchoStrike(), new Amber(), new SoulSiphon(), new Backstab(), new Momentum(),
            new Boomerang(), new Stormbrand(), new Timber(),
            new Ricochet(), new Frostbite(), new Seeker(),
            new Tidecaller(), new Graviton(),
            new VeinSeeker(), new Excavation(), new SmeltingTouch(), new Harvest(), new Grapple(),
            new Mirror(), new AbyssalSight(), new LastBreath(), new Updraft(), new Magnetism(), new PhaseStep(),
            new EmberTrail(), new Featherstep(), new Anchor(), new Soulbound(), new Recall());

    private Enchants() {
    }

    public static List<ArcanaEnchant> all() {
        return ALL;
    }
}
