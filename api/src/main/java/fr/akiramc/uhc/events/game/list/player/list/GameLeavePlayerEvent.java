package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

/**
 * Cet event est appelée quand un joueur quitte une partie lorsqu'elle est en cours.
 * L'event n'est pas appelé si le joueur quitte la partie en tant que spectateur
 *
 * @see GameSpectatorJoinPlayerEvent
 * @see GameProfile#isAlive()
 * @see GameProfile#getOfflineRemainingTime()
 */
public class GameLeavePlayerEvent extends GamePlayerEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    private final int timeRemaining;

    /**
     * @param player        Le joueur qui a déclenché l'event
     * @param gameProfile   Le profil du joueur
     * @param timeRemaining Le temps restant avant que le joueur meure de déconnexion
     */
    public GameLeavePlayerEvent(Player player, GameProfile gameProfile, int timeRemaining) {
        super(player, gameProfile);
        this.timeRemaining = timeRemaining;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    /**
     * Permet de récupérer le temps restant avant que le joueur meure de déconnexion
     *
     * @return Le temps restant avant que le joueur meure de déconnexion
     */
    public int getTimeRemaining() {
        return timeRemaining;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
