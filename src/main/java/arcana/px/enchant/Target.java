package arcana.px.enchant;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.tag.TagEntry;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.ItemType;

import java.util.List;
import java.util.Locale;

public enum Target {
    SWORD("Swords", List.of(TagEntry.tagEntry(ItemTypeTagKeys.SWORDS))),
    SWORD_AXE("Swords and axes", List.of(TagEntry.tagEntry(ItemTypeTagKeys.SWORDS), TagEntry.tagEntry(ItemTypeTagKeys.AXES))),
    AXE("Axes", List.of(TagEntry.tagEntry(ItemTypeTagKeys.AXES))),
    RANGED("Bows and crossbows", List.of(TagEntry.valueEntry(ItemTypeKeys.BOW), TagEntry.valueEntry(ItemTypeKeys.CROSSBOW))),
    TRIDENT("Tridents", List.of(TagEntry.valueEntry(ItemTypeKeys.TRIDENT))),
    MACE("Maces", List.of(TagEntry.valueEntry(ItemTypeKeys.MACE))),
    PICKAXE("Pickaxes", List.of(TagEntry.tagEntry(ItemTypeTagKeys.PICKAXES))),
    DIGGER("Pickaxes and shovels", List.of(TagEntry.tagEntry(ItemTypeTagKeys.PICKAXES), TagEntry.tagEntry(ItemTypeTagKeys.SHOVELS))),
    MINING_TOOL("Pickaxes, shovels and axes", List.of(TagEntry.tagEntry(ItemTypeTagKeys.PICKAXES), TagEntry.tagEntry(ItemTypeTagKeys.SHOVELS), TagEntry.tagEntry(ItemTypeTagKeys.AXES))),
    HOE("Hoes", List.of(TagEntry.tagEntry(ItemTypeTagKeys.HOES))),
    FISHING_ROD("Fishing rods", List.of(TagEntry.valueEntry(ItemTypeKeys.FISHING_ROD))),
    SHIELD("Shields", List.of(TagEntry.valueEntry(ItemTypeKeys.SHIELD))),
    HELMET("Helmets", List.of(TagEntry.tagEntry(ItemTypeTagKeys.ENCHANTABLE_HEAD_ARMOR))),
    CHESTPLATE("Chestplates", List.of(TagEntry.tagEntry(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR))),
    ELYTRA("Elytra", List.of(TagEntry.valueEntry(ItemTypeKeys.ELYTRA))),
    LEGGINGS("Leggings", List.of(TagEntry.tagEntry(ItemTypeTagKeys.ENCHANTABLE_LEG_ARMOR))),
    BOOTS("Boots", List.of(TagEntry.tagEntry(ItemTypeTagKeys.ENCHANTABLE_FOOT_ARMOR))),
    RECOVERY_COMPASS("Recovery compasses", List.of(TagEntry.valueEntry(ItemTypeKeys.RECOVERY_COMPASS))),
    ANY("Any enchantable item", List.of(TagEntry.tagEntry(ItemTypeTagKeys.ENCHANTABLE_VANISHING)));

    private final String label;
    private final List<TagEntry<ItemType>> entries;
    private final TagKey<ItemType> tagKey;

    Target(String label, List<TagEntry<ItemType>> entries) {
        this.label = label;
        this.entries = entries;
        this.tagKey = TagKey.create(RegistryKey.ITEM, Key.key("arcana", "target/" + name().toLowerCase(Locale.ROOT)));
    }

    public String label() {
        return label;
    }

    public List<TagEntry<ItemType>> entries() {
        return entries;
    }

    public TagKey<ItemType> tagKey() {
        return tagKey;
    }
}
