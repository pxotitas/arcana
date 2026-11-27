package arcana.px.api;

import arcana.px.enchant.ArcanaEnchant;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jspecify.annotations.NonNull;

public final class EnchantProcEvent extends PlayerEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final ArcanaEnchant enchant;
    private final int level;
    private boolean cancelled;

    public EnchantProcEvent(Player player, ArcanaEnchant enchant, int level) {
        super(player);
        this.enchant = enchant;
        this.level = level;
    }

    public ArcanaEnchant enchant() {
        return enchant;
    }

    public int level() {
        return level;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public @NonNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
