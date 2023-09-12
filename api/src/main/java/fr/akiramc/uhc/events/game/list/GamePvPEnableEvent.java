package fr.akiramc.uhc.events.game.list;

import fr.akiramc.uhc.events.game.GameEvent;
import org.bukkit.event.HandlerList;

public class GamePvPEnableEvent extends GameEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
