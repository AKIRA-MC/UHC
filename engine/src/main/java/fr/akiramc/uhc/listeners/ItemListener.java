package fr.akiramc.uhc.listeners;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.state.GameState;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

@RequiredArgsConstructor
public class ItemListener implements Listener {
    private final GameEngine gameEngine;

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        Player player = event.getPlayer();

        if (item == null || !event.getAction().name().contains("RIGHT")) {
            return;
        }

        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            gameEngine.getItemHandler().handleInteraction(item, player, false);
        }

        if (gameEngine.getGameHandler().getGameState() == GameState.PLAYING && !GameAPI.getProfileHandler().getProfile(player).isAlive()) {
            gameEngine.getItemHandler().handleInteraction(item, player, true);

        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        ItemStack item = event.getCurrentItem();
        Player player = (Player) event.getWhoClicked();

        if (item == null) {
            return;
        }

        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            gameEngine.getItemHandler().handleInteraction(item, player, false);
        }

        if (gameEngine.getGameHandler().getGameState() == GameState.PLAYING) {
            gameEngine.getItemHandler().handleInteraction(item, player, true);

        }
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getItemInHand();

        if (item == null) {
            return;
        }

        Entity entity = event.getRightClicked();
        if (!(entity instanceof Player target)) {
            return;
        }

        if (gameEngine.getGameHandler().getGameState() == GameState.WAITING) {
            gameEngine.getItemHandler().handleInteraction(item, player, target, false);
        }

        if (gameEngine.getGameHandler().getGameState() == GameState.PLAYING) {
            gameEngine.getItemHandler().handleInteraction(item, player, target, true);
        }
    }
}
