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

    /**
     * Cet event est appelée quand un joueur est touché par une flèche d'un autre joueur.
     *
     * @param entityEvent L'EntityDamageByEntityEvent de Bukkit
     * @param player      Le joueur attaqué
     * @param shooter     Le joueur qui a tiré
     * @param arrow       La flèche qui a touché le joueur
     */
    public PlayerShootEvent(EntityDamageByEntityEvent entityEvent, Player player, Player shooter, Arrow arrow) {
        this.entityEvent = entityEvent;
        this.player = player;
        this.shooter = shooter;
        this.arrow = arrow;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    /**
     * Permet de récupérer l'EntityDamageByEntityEvent de Bukkit.
     * Pour annuler l'event, il faut utiliser {@link EntityDamageByEntityEvent#setCancelled(boolean)}
     *
     * @return L'EntityDamageByEntityEvent de Bukkit
     */
    public EntityDamageByEntityEvent getEntityEvent() {
        return entityEvent;
    }

    /**
     * Permet de récupérer le joueur attaqué.
     *
     * @return Le joueur attaqué
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Permet de récupérer le joueur qui a tiré.
     *
     * @return Le joueur qui a tiré
     */
    public Player getShooter() {
        return shooter;
    }

    /**
     * Permet de récupérer la flèche qui a touché le joueur.
     *
     * @return La flèche qui a touché le joueur
     */
    public Arrow getArrow() {
        return arrow;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
