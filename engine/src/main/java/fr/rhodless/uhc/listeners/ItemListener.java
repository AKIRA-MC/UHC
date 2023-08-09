package fr.rhodless.uhc.listeners;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.state.GameState;
import fr.rhodless.uhc.GameEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@RequiredArgsConstructor
public class ItemListener implements Listener {
    private final GameEngine plugin;

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        Player player = event.getPlayer();

        if (item == null || !event.getAction().name().contains("RIGHT")) {
            return;
        }

        if (plugin.getGameHandler().getGameState() == GameState.WAITING) {
            plugin.getItemHandler().handleInteraction(item, player, false);
        }

        if (plugin.getGameHandler().getGameState() == GameState.PLAYING && !GameAPI.getProfileHandler().getProfile(player).isAlive()) {
            plugin.getItemHandler().handleInteraction(item, player, true);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        ItemStack item = event.getCurrentItem();
        Player player = (Player) event.getWhoClicked();

        if (item == null) {
            return;
        }

        if (plugin.getGameHandler().getGameState() == GameState.WAITING) {
            plugin.getItemHandler().handleInteraction(item, player, false);
        }

        if (plugin.getGameHandler().getGameState() == GameState.PLAYING) {
            plugin.getItemHandler().handleInteraction(item, player, true);
        }
    }
}
