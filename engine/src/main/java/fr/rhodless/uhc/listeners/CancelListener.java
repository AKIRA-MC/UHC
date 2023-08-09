package fr.rhodless.uhc.listeners;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.GameHandler;
import fr.rhodless.uhc.game.state.GameState;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.weather.WeatherChangeEvent;

import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@RequiredArgsConstructor
public class CancelListener implements Listener {
    private final GameHandler gameHandler;

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING || !gameHandler.getPlayers().contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING || !gameHandler.getPlayers().contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onTarget(EntityTargetEvent event) {
        Entity target = event.getTarget();

        if (target instanceof Player && !gameHandler.getPlayers().contains(target.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity().hasMetadata("npc_hit_cooldown")) {
            return;
        }

        if (gameHandler.getGameState() == GameState.WAITING || (!gameHandler.getPlayers().contains(event.getEntity().getUniqueId()) && event.getEntity() instanceof Player)) {
            event.setCancelled(true);
        }
    }


    @EventHandler
    public void onDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getDamager().hasMetadata("npc_hit_cooldown")) {
            return;
        }

        if (gameHandler.getGameState() == GameState.WAITING || (!gameHandler.getPlayers().contains(event.getDamager().getUniqueId())) && event.getDamager() instanceof Player) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!gameHandler.getPlayers().contains(event.getWhoClicked().getUniqueId())) {
            event.setCancelled(true);
            return;
        }

        if (gameHandler.getGameState() != GameState.WAITING) {
            return;
        }

        UUID inventoryEditor = GameAPI.getGameHandler().getGameConfiguration().getInventories().getInventoryEditor();
        if (inventoryEditor != null && inventoryEditor.equals(event.getWhoClicked().getUniqueId())) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING || !gameHandler.getPlayers().contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING || !gameHandler.getPlayers().contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrop(PlayerPickupItemEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING || !gameHandler.getPlayers().contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    // Exp pickup
    @EventHandler
    public void onExpPickup(PlayerExpChangeEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING || !gameHandler.getPlayers().contains(event.getPlayer().getUniqueId())) {
            event.setAmount(0);
        }
    }

    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (gameHandler.getGameState() == GameState.WAITING || !gameHandler.getPlayers().contains(event.getEntity().getUniqueId())) {
            player.setFoodLevel(20);
            player.setSaturation(20);
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onAchievement(PlayerAchievementAwardedEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onSpawn(EntitySpawnEvent event) {
        if (!(event.getEntity() instanceof ArmorStand) && gameHandler.getGameState() == GameState.WAITING) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onWeatherChange(WeatherChangeEvent event) {
        event.setCancelled(true);
    }
}
