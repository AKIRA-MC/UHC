package fr.rhodless.uhc.events.game.list.player;

import fr.rhodless.uhc.events.game.GameEvent;
import fr.rhodless.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;


/**
 * Englobe tous les events qui implique un joueur de la partie.
 */
public abstract class GamePlayerEvent extends GameEvent {
    private final Player player;
    private final GameProfile gameProfile;

    /**
     * @param player      Le joueur qui a déclenché l'event
     * @param gameProfile Le profil du joueur
     */
    public GamePlayerEvent(Player player, GameProfile gameProfile) {
        this.player = player;
        this.gameProfile = gameProfile;
    }

    /**
     * Permet de récupérer le joueur qui a déclenché l'event.
     *
     * @return Le joueur qui a déclenché l'event
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Permet de récupérer le profil du joueur.
     *
     * @return Le profil du joueur
     */
    public GameProfile getProfile() {
        return gameProfile;
    }
}
