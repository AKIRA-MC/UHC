package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.death.GameProfileDeathProcess;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class GameDeathPlayerEvent extends GamePlayerEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    private final GameProfileDeathProcess process;
    private final Location deathLocation;
    private final Player killer;
    private final boolean disconnect;

    /**
     * Cet event est appelée quand un joueur meurt.
     *
     * @param player        Le joueur qui meurt
     * @param gameProfile   Le profile du joueur
     * @param deathLocation L'emplacement de la mort
     * @param process       Le processus de mort
     * @param killer        Le joueur qui a tué le joueur
     * @param disconnect    Si le joueur est mort de déconnexion
     */
    public GameDeathPlayerEvent(GameProfileDeathProcess process, Location deathLocation, Player player,
                                GameProfile gameProfile, Player killer, boolean disconnect) {
        super(player, gameProfile);
        this.process = process;
        this.deathLocation = deathLocation;
        this.killer = killer;
        this.disconnect = disconnect;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public GameProfileDeathProcess getProcess() {
        return process;
    }

    /**
     * Permet de récupérer le joueur qui a tué le joueur.
     *
     * @return Le joueur qui a tué le joueur
     */
    public Player getKiller() {
        return killer;
    }

    /**
     * Permet de savoir si le joueur est mort de déconnexion.
     *
     * @return Si le joueur est mort de déconnexion
     */
    public boolean isDisconnect() {
        return disconnect;
    }

    public Location getDeathLocation() {
        return deathLocation;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
