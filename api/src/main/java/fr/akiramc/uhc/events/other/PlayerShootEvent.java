package fr.akiramc.uhc.events.other;

import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class PlayerShootEvent extends Event {
    public static final HandlerList HANDLERS = new HandlerList();

    private final EntityDamageByEntityEvent entityEvent;
    private final Player player;
    private final Player shooter;
    private final Arrow arrow;

    public PlayerShootEvent(EntityDamageByEntityEvent entityEvent, Player player, Player shooter, Arrow arrow) {
        this.entityEvent = entityEvent;
        this.player = player;
        this.shooter = shooter;
        this.arrow = arrow;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public EntityDamageByEntityEvent getEntityEvent() {
        return entityEvent;
    }

    public Player getPlayer() {
        return player;
    }

    public Player getShooter() {
        return shooter;
    }

    public Arrow getArrow() {
        return arrow;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
