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
public class GameDeathPlayerEvent extends GamePlayerEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    private final Location deathLocation;
    private final Player killer;
    private final boolean disconnect;

    /**
     * Cet event est appelée quand un joueur meurt.
     *
     * @param player     Le joueur qui meurt
     * @param gameProfile Le profile du joueur
     * @param killer     Le joueur qui a tué le joueur
     * @param disconnect Si le joueur est mort de déconnexion
     */
    public GameDeathPlayerEvent(Location deathLocation, Player player, GameProfile gameProfile, Player killer, boolean disconnect) {
        super(player, gameProfile);
        this.deathLocation = deathLocation;
        this.killer = killer;
        this.disconnect = disconnect;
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

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
