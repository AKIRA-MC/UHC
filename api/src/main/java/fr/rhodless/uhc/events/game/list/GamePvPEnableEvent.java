package fr.rhodless.uhc.events.game.list;

import fr.rhodless.uhc.events.game.GameEvent;
import org.bukkit.event.HandlerList;

public class GamePvPEnableEvent extends GameEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
