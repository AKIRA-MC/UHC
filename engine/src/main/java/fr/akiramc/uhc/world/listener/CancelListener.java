package fr.akiramc.uhc.world.listener;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.state.GameState;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.weather.WeatherChangeEvent;

import java.util.UUID;

@RequiredArgsConstructor
public class CancelListener implements Listener {
    private final GameEngine gameEngine;
    private final GameHandler gameHandler;

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING || !gameHandler.getPlayers().contains(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockFromTo(BlockFromToEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onFade(BlockFadeEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBurn(BlockBurnEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onSpread(BlockSpreadEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPhysics(BlockPhysicsEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onGrow(BlockGrowEvent event) {
        if (gameHandler.getGameState() == GameState.WAITING) {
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

        if (gameHandler.getGameState() == GameState.WAITING || (!gameHandler.getPlayers().contains(event.getEntity().getUniqueId())
                && event.getEntity() instanceof Player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getDamager().hasMetadata("npc_hit_cooldown")) {
            return;
        }

        if (gameHandler.getGameState() == GameState.WAITING || (!gameHandler.getPlayers().contains(event.getDamager().getUniqueId()))
                && event.getDamager() instanceof Player) {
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

        UUID inventoryEditor = gameHandler.getGameConfiguration().getInventories().getInventoryEditor();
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
