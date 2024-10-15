package fr.akiramc.uhc.item.listener;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.item.ItemHandler;
import lombok.RequiredArgsConstructor;
import org.bukkit.GameMode;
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
    private final GameHandler gameHandler;
    private final ItemHandler itemHandler;

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        Player player = event.getPlayer();

        if (item == null || !event.getAction().name().contains("RIGHT") || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }

        if (gameHandler.getGameState() == GameState.WAITING) {
            itemHandler.handleInteraction(item, player, false);
        }

        if (gameHandler.getGameState() == GameState.PLAYING && !gameEngine.getProfileHandler().getProfile(player).isAlive()) {
            itemHandler.handleInteraction(item, player, true);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        ItemStack item = event.getCurrentItem();
        Player player = (Player) event.getWhoClicked();

        if (item == null) {
            return;
        }

        if (gameHandler.getGameState() == GameState.WAITING) {
            itemHandler.handleInteraction(item, player, false);
        }

        if (gameHandler.getGameState() == GameState.PLAYING) {
            itemHandler.handleInteraction(item, player, true);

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

        if (gameHandler.getGameState() == GameState.WAITING) {
            itemHandler.handleInteraction(item, player, target, false);
        }

        if (gameHandler.getGameState() == GameState.PLAYING) {
            itemHandler.handleInteraction(item, player, target, true);
        }
    }
}
