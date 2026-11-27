package arcana.px.enchant;

import io.papermc.paper.registry.TypedKey;
import org.bukkit.enchantments.Enchantment;

import java.util.ArrayList;
import java.util.List;

public final class EnchantInfo {
    final String id;
    final String name;
    final int maxLevel;
    final Target target;
    final Category category;
    Acquisition acquisition = Acquisition.TABLE;
    final List<String> structures = new ArrayList<>();
    final List<TypedKey<Enchantment>> conflicts = new ArrayList<>();
    final List<String> description = new ArrayList<>();
    String slots = "mainhand";
    int weight = 5;
    int anvilCost = 3;

    private EnchantInfo(String id, String name, int maxLevel, Target target, Category category) {
        this.id = id;
        this.name = name;
        this.maxLevel = maxLevel;
        this.target = target;
        this.category = category;
    }

    public static EnchantInfo of(String id, String name, int maxLevel, Target target, Category category) {
        return new EnchantInfo(id, name, maxLevel, target, category);
    }

    public EnchantInfo trade() {
        acquisition = Acquisition.TRADE;
        weight = 2;
        anvilCost = 5;
        return this;
    }

    public EnchantInfo structures(String... lootTables) {
        acquisition = Acquisition.STRUCTURE;
        weight = 1;
        anvilCost = 7;
        structures.addAll(List.of(lootTables));
        return this;
    }

    @SafeVarargs
    public final EnchantInfo conflicts(TypedKey<Enchantment>... keys) {
        conflicts.addAll(List.of(keys));
        return this;
    }

    public EnchantInfo slots(String slots) {
        this.slots = slots;
        return this;
    }

    public EnchantInfo describe(String... lines) {
        description.addAll(List.of(lines));
        return this;
    }
}
