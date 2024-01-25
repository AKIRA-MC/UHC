package fr.akiramc.uhc.item;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.list.lobby.ConfigurationItem;
import fr.akiramc.uhc.item.list.lobby.ReturnToLobbyItem;
import fr.akiramc.uhc.item.list.lobby.ScenarioItem;
import fr.akiramc.uhc.item.list.spectator.RandomTeleportationItem;
import fr.akiramc.uhc.item.list.spectator.SpectatorNavigationItem;
import fr.akiramc.uhc.item.list.spectator.SpectatorReturnToLobbyItem;
import fr.akiramc.uhc.item.list.spectator.TeleportToCenterItem;
import fr.akiramc.uhc.item.list.staff.InventoryItem;
import fr.akiramc.uhc.item.list.staff.LogItem;
import fr.akiramc.uhc.item.list.staff.TopLuckItem;
import fr.akiramc.uhc.item.listener.ItemListener;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;

import java.util.ArrayList;
import java.util.List;

@Getter
public class EngineItemHandler implements ItemHandler {
    private final GameEngine gameEngine;

    private final List<Item> items = new ArrayList<>();

    public EngineItemHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        this.loadItems();
    }

    @Override
    public void loadItems() {
        // lobby
        this.items.add(new ScenarioItem(gameEngine));
        this.items.add(new ConfigurationItem(gameEngine));
        this.items.add(new ReturnToLobbyItem(gameEngine));

        // spectator
        this.items.add(new RandomTeleportationItem(gameEngine));
        this.items.add(new SpectatorNavigationItem(gameEngine));
        this.items.add(new SpectatorReturnToLobbyItem(gameEngine));
        this.items.add(new TeleportToCenterItem(gameEngine));

        //this.items.add(new KillCheckerItem());
        this.items.add(new LogItem(gameEngine));
        this.items.add(new InventoryItem(gameEngine));
        this.items.add(new TopLuckItem(gameEngine));

        PluginManager pluginManager = gameEngine.getServer().getPluginManager();
        pluginManager.registerEvents(new ItemListener(gameEngine, gameEngine.getGameHandler(), this), gameEngine);
    }

    @Override
    public void handleInteraction(ItemStack itemStack, Player player, Player target, boolean spectator) {
        if (player.hasMetadata("frozen")) {
            return;
        }

        for (Item lobbyItem : this.items) {
            if (!lobbyItem.isStaff() && lobbyItem.isSpectator() != spectator) {
                continue;
            }

            if (lobbyItem.getItemStack().isSimilar(itemStack)) {
                lobbyItem.clicked(player, target);
                break;
            }
        }
    }

    @Override
    public void handleInteraction(ItemStack itemStack, Player player, boolean spectator) {
        this.handleInteraction(itemStack, player, null, spectator);
    }
}
