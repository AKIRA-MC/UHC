package fr.rhodless.uhc.events.game.list.player.list;

import fr.rhodless.uhc.events.game.list.player.GamePlayerEvent;
import fr.rhodless.uhc.profile.info.GameProfile;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class GameRespawnPlayerEvent extends GamePlayerEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    private final Location respawnLocation;

    /**
     * Cet event est appelée quand un joueur respawn.
     *
     * @param player          Le joueur qui respawn
     * @param gameProfile         Le profile du joueur
     * @param respawnLocation La location de respawn
     */
    public GameRespawnPlayerEvent(Player player, GameProfile gameProfile, Location respawnLocation) {
        super(player, gameProfile);
        this.respawnLocation = respawnLocation;
    }

    /**
     * Permet de récupérer la location de respawn.
     *
     * @return La location de respawn
     */
    public Location getRespawnLocation() {
        return respawnLocation;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
