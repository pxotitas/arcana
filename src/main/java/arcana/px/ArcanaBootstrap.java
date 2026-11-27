package arcana.px;

import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchant.Target;
import arcana.px.enchants.Enchants;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry.EnchantmentCost;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.tag.PreFlattenTagRegistrar;
import io.papermc.paper.tag.TagEntry;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;

import java.util.List;

public final class ArcanaBootstrap implements PluginBootstrap {
    @Override
    public void bootstrap(BootstrapContext context) {
        var lifecycle = context.getLifecycleManager();

        lifecycle.registerEventHandler(LifecycleEvents.TAGS.preFlatten(RegistryKey.ITEM), event -> {
            for (Target target : Target.values()) {
                event.registrar().setTag(target.tagKey(), target.entries());
            }
        });

        lifecycle.registerEventHandler(RegistryEvents.ENCHANTMENT.compose().newHandler(event -> {
            for (ArcanaEnchant enchant : Enchants.all()) {
                event.registry().register(enchant.typedKey(), builder -> builder
                        .description(Component.text(enchant.name()))
                        .supportedItems(event.getOrCreateTag(enchant.target().tagKey()))
                        .maxLevel(enchant.maxLevel())
                        .weight(enchant.weight())
                        .anvilCost(enchant.anvilCost())
                        .minimumCost(EnchantmentCost.of(10, 9))
                        .maximumCost(EnchantmentCost.of(45, 9))
                        .activeSlots(EquipmentSlotGroup.getByName(enchant.slots()))
                        .exclusiveWith(RegistrySet.keySet(RegistryKey.ENCHANTMENT, enchant.conflicts())));
            }
        }));

        lifecycle.registerEventHandler(LifecycleEvents.TAGS.preFlatten(RegistryKey.ENCHANTMENT), event -> {
            PreFlattenTagRegistrar<Enchantment> tags = event.registrar();
            for (ArcanaEnchant enchant : Enchants.all()) {
                List<TagEntry<Enchantment>> self = List.of(TagEntry.valueEntry(enchant.typedKey()));
                for (TagKey<Enchantment> tag : switch (enchant.acquisition()) {
                    case TABLE -> List.of(EnchantmentTagKeys.IN_ENCHANTING_TABLE, EnchantmentTagKeys.NON_TREASURE,
                            EnchantmentTagKeys.TRADEABLE, EnchantmentTagKeys.ON_RANDOM_LOOT);
                    case TRADE -> List.of(EnchantmentTagKeys.TREASURE, EnchantmentTagKeys.TRADEABLE);
                    case STRUCTURE -> List.of(EnchantmentTagKeys.TREASURE);
                }) {
                    tags.addToTag(tag, self);
                }
            }
        });
    }
}
