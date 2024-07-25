package fr.akiramc.uhc.events.game.list;

import fr.akiramc.uhc.events.game.GameEvent;
import fr.akiramc.uhc.game.cycle.CycleState;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

public class CycleChangeEvent extends GameEvent implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final CycleState state;
    private final CycleState nextState;

    private boolean cancelled = false;

    public CycleChangeEvent(CycleState state, CycleState nextState) {
        this.state = state;
        this.nextState = nextState;
    }

    public CycleState getState() {
        return state;
    }

    public CycleState getNextState() {
        return nextState;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
