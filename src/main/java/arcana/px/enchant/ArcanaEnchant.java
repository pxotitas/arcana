package arcana.px.enchant;

import arcana.px.api.Arcana;
import arcana.px.api.EnchantProcEvent;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import net.kyori.adventure.key.Key;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.List;

public abstract class ArcanaEnchant implements Listener {
    private final EnchantInfo info;
    private Enchantment handle;
    protected Plugin plugin;

    protected ArcanaEnchant(EnchantInfo info) {
        this.info = info;
    }

    public String id() {
        return info.id;
    }

    public String name() {
        return info.name;
    }

    public int maxLevel() {
        return info.maxLevel;
    }

    public Target target() {
        return info.target;
    }

    public Category category() {
        return info.category;
    }

    public Acquisition acquisition() {
        return info.acquisition;
    }

    public List<String> structures() {
        return info.structures;
    }

    public List<TypedKey<Enchantment>> conflicts() {
        return info.conflicts;
    }

    public List<String> description() {
        return info.description;
    }

    public String slots() {
        return info.slots;
    }

    public int weight() {
        return info.weight;
    }

    public int anvilCost() {
        return info.anvilCost;
    }

    public Key key() {
        return Key.key("arcana", info.id);
    }

    public TypedKey<Enchantment> typedKey() {
        return EnchantmentKeys.create(key());
    }

    public Enchantment handle() {
        if (handle == null) {
            handle = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).get(key());
        }
        return handle;
    }

    public final void enable(Plugin plugin) {
        this.plugin = plugin;
        onEnable();
    }

    protected void onEnable() {
    }

    protected int level(LivingEntity holder, ItemStack item) {
        return Arcana.level(holder, item, this);
    }

    protected int mainHand(LivingEntity holder) {
        EntityEquipment equipment = holder.getEquipment();
        return equipment == null ? 0 : level(holder, equipment.getItemInMainHand());
    }

    protected int worn(LivingEntity holder, EquipmentSlot slot) {
        EntityEquipment equipment = holder.getEquipment();
        return equipment == null ? 0 : level(holder, equipment.getItem(slot));
    }

    protected boolean proc(Player player, int level) {
        return new EnchantProcEvent(player, this, level).callEvent();
    }
}
