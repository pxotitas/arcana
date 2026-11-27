package arcana.px.loot;

import arcana.px.api.Arcana;
import arcana.px.enchant.Acquisition;
import arcana.px.enchant.ArcanaEnchant;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.LootGenerateEvent;

import java.util.concurrent.ThreadLocalRandom;

public final class StructureLoot implements Listener {
    private static final double CHANCE = 0.12;

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onLoot(LootGenerateEvent event) {
        String table = event.getLootTable().getKey().getKey();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (ArcanaEnchant enchant : Arcana.all()) {
            if (enchant.acquisition() != Acquisition.STRUCTURE || enchant.handle() == null
                    || !enchant.structures().contains(table) || random.nextDouble() >= CHANCE) {
                continue;
            }
            event.getLoot().add(Arcana.book(enchant, 1 + random.nextInt(enchant.maxLevel())));
        }
    }
}
