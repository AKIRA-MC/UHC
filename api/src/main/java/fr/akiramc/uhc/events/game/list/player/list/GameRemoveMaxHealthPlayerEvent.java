package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

public class GameRemoveMaxHealthPlayerEvent extends GamePlayerEvent implements Cancellable {
    public static final HandlerList HANDLERS = new HandlerList();

    private final float healthRemoved;

    private boolean cancelled;

    public GameRemoveMaxHealthPlayerEvent(Player player, GameProfile gameProfile, float healthRemoved) {
        super(player, gameProfile);
        this.healthRemoved = healthRemoved;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public float getHealthRemoved() {
        return healthRemoved;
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
