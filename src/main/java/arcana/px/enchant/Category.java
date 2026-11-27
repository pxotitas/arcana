package arcana.px.enchant;

import org.bukkit.Material;

// Icons are stored by name so this enum stays safe to load during bootstrap.
public enum Category {
    MELEE("Melee", "IRON_SWORD"),
    AXES("Axes", "IRON_AXE"),
    RANGED("Ranged", "BOW"),
    HEAVY("Tridents and maces", "TRIDENT"),
    TOOLS("Tools", "IRON_PICKAXE"),
    ARMOR("Armor", "IRON_CHESTPLATE"),
    UTILITY("Utility", "RECOVERY_COMPASS");

    private final String label;
    private final String icon;

    Category(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }

    public String label() {
        return label;
    }

    public Material icon() {
        return Material.valueOf(icon);
    }
}
