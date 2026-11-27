package arcana.px.loot;

import java.util.Map;

public final class Structures {
    private static final Map<String, String> NAMES = Map.ofEntries(
            Map.entry("chests/ancient_city", "Ancient City"),
            Map.entry("chests/ancient_city_ice_box", "Ancient City"),
            Map.entry("chests/bastion_treasure", "Bastion Remnant"),
            Map.entry("chests/bastion_other", "Bastion Remnant"),
            Map.entry("chests/bastion_bridge", "Bastion Remnant"),
            Map.entry("chests/nether_bridge", "Nether Fortress"),
            Map.entry("chests/woodland_mansion", "Woodland Mansion"),
            Map.entry("chests/pillager_outpost", "Pillager Outpost"),
            Map.entry("chests/end_city_treasure", "End City"),
            Map.entry("chests/stronghold_library", "Stronghold Library"),
            Map.entry("chests/stronghold_corridor", "Stronghold"),
            Map.entry("chests/buried_treasure", "Buried Treasure"),
            Map.entry("chests/underwater_ruin_big", "Ocean Ruins"),
            Map.entry("chests/shipwreck_treasure", "Shipwreck"),
            Map.entry("chests/desert_pyramid", "Desert Pyramid"),
            Map.entry("chests/jungle_temple", "Jungle Temple"),
            Map.entry("chests/trial_chambers/corridor", "Trial Chambers"),
            Map.entry("chests/trial_chambers/reward_ominous", "Trial Chambers (ominous vault)"),
            Map.entry("chests/trial_chambers/reward_rare", "Trial Chambers (vault)"));

    private Structures() {
    }

    public static String name(String lootTable) {
        return NAMES.getOrDefault(lootTable, lootTable);
    }
}
