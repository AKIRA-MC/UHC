package fr.rhodless.uhc.events.game.list.player.list;

import fr.rhodless.uhc.events.game.list.player.GamePlayerEvent;
import fr.rhodless.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class GameHostRevivePlayerEvent extends GamePlayerEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    /**
     * Cet event est appelée quand un joueur respawn.
     *
     * @param player          Le joueur qui respawn
     * @param gameProfile         Le profile du joueur
     */
    public GameHostRevivePlayerEvent(Player player, GameProfile gameProfile) {
        super(player, gameProfile);
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
