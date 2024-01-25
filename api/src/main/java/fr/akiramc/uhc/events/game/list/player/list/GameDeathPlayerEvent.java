package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.death.ProfileDeath;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class GameDeathPlayerEvent extends GamePlayerEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    private final ProfileDeath process;
    private final Location deathLocation;
    private final Player killer;
    private final boolean disconnect;

    public GameDeathPlayerEvent(ProfileDeath process, Location deathLocation, Player player,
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

    public ProfileDeath getProcess() {
        return process;
    }

    public Player getKiller() {
        return killer;
    }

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
