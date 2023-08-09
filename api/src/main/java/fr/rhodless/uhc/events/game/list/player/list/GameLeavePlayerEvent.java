package fr.rhodless.uhc.events.game.list.player.list;

import fr.rhodless.uhc.events.game.list.player.GamePlayerEvent;
import fr.rhodless.uhc.profile.info.GameProfile;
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

/**
 * Cet event est appelée quand un joueur quitte une partie lorsqu'elle est en cours.
 * L'event n'est pas appelé si le joueur quitte la partie en tant que spectateur
 *
 * @see GameSpectatorJoinPlayerEvent
 * @see GameProfile#isAlive()
 * @see GameProfile#getRemainingTime()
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

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
