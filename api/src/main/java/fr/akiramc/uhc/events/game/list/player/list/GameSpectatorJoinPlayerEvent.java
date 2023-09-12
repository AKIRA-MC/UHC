package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;


/**
 * Cet event est appelée quand un joueur rejoint le mode spectateur.
 */
public class GameSpectatorJoinPlayerEvent extends GamePlayerEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    private Result result = Result.ALLOW;
    private String resultMessage;

    /**
     * Cet event est appelée quand un joueur rejoint le mode spectateur.
     *
     * @param player      Le joueur qui a déclenché l'event
     * @param gameProfile Le profil du joueur
     */
    public GameSpectatorJoinPlayerEvent(Player player, GameProfile gameProfile) {
        super(player, gameProfile);
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    /**
     * Permet de récupérer le résultat de l'event.
     *
     * @return Le résultat de l'event
     */
    public Result getResult() {
        return result;
    }

    /**
     * Permet de définir le résultat de l'event.
     *
     * @param result Le résultat de l'event
     */
    public void setResult(Result result) {
        this.result = result;
    }

    /**
     * Permet de récupérer le message de résultat de l'event.
     *
     * @return Le message de résultat de l'event
     */
    public String getResultMessage() {
        return resultMessage;
    }

    /**
     * Permet de définir le message de résultat de l'event.
     *
     * @param resultMessage Le message de résultat de l'event
     */
    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    /**
     * Les résultats possibles de l'event.
     */
    public enum Result {
        /**
         * Le joueur est autorisé à rejoindre le mode spectateur.
         */
        ALLOW,
        /**
         * Le joueur est refusé à rejoindre le mode spectateur.
         */
        KICK
    }
}
