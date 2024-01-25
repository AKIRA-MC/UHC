package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class GameRespawnPlayerEvent extends GamePlayerEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    private final Location respawnLocation;

    public GameRespawnPlayerEvent(Player player, GameProfile gameProfile, Location respawnLocation) {
        super(player, gameProfile);
        this.respawnLocation = respawnLocation;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public Location getRespawnLocation() {
        return respawnLocation;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
