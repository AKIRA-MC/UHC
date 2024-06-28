package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

public class GameFireTicksPlayerEvent extends GamePlayerEvent implements Cancellable {
    public static final HandlerList HANDLERS = new HandlerList();

    private final int fireTicks;

    private boolean cancelled;

    public GameFireTicksPlayerEvent(Player player, GameProfile gameProfile, int fireTicks) {
        super(player, gameProfile);
        this.fireTicks = fireTicks;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public int getFireTicks() {
        return fireTicks;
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
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
