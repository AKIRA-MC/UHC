package fr.akiramc.uhc.events.other;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class PlayerDamageByPlayerEvent extends Event {
    public static final HandlerList HANDLERS = new HandlerList();

    private final EntityDamageByEntityEvent entityEvent;
    private final Player player;
    private final Player damager;

    public PlayerDamageByPlayerEvent(EntityDamageByEntityEvent entityEvent, Player player, Player damager) {
        this.entityEvent = entityEvent;
        this.player = player;
        this.damager = damager;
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

    public Player getDamager() {
        return damager;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
