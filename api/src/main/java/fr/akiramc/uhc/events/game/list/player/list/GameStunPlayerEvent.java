package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

public class GameStunPlayerEvent extends GamePlayerEvent implements Cancellable {
    public static final HandlerList HANDLERS = new HandlerList();

    private boolean cancelled = false;

    public GameStunPlayerEvent(Player player, GameProfile gameProfile) {
        super(player, gameProfile);
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public void setCancelled(boolean canceled) {
        this.cancelled = canceled;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
