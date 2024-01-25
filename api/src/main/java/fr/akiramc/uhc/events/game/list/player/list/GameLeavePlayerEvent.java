package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class GameLeavePlayerEvent extends GamePlayerEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    private final int timeRemaining;

    public GameLeavePlayerEvent(Player player, GameProfile gameProfile, int timeRemaining) {
        super(player, gameProfile);
        this.timeRemaining = timeRemaining;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public int getTimeRemaining() {
        return timeRemaining;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
