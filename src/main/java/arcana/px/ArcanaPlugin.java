package arcana.px;

import arcana.px.command.EnchantsCommand;
import arcana.px.enchant.ArcanaEnchant;
import arcana.px.enchants.Enchants;
import arcana.px.loot.StructureLoot;
import arcana.px.menu.MenuListener;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class ArcanaPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        PluginManager plugins = getServer().getPluginManager();
        int missing = 0;
        for (ArcanaEnchant enchant : Enchants.all()) {
            if (enchant.handle() == null) {
                missing++;
                getLogger().warning("Enchantment " + enchant.key() + " is not registered, skipping it.");
                continue;
            }
            enchant.enable(this);
            plugins.registerEvents(enchant, this);
        }
        plugins.registerEvents(new MenuListener(), this);
        plugins.registerEvents(new StructureLoot(), this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
                event -> new EnchantsCommand().register(event.registrar()));
        getLogger().info("Loaded " + (Enchants.all().size() - missing) + " enchantments.");
    }
}
