package fr.akiramc.uhc.events.game.list;

import fr.akiramc.uhc.events.game.GameEvent;
import org.bukkit.event.HandlerList;

public class GameSecondEvent extends GameEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    private final int second;

    public GameSecondEvent(int second) {
        this.second = second;
    }

    public int getSecond() {
        return second;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
