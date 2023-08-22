package fr.rhodless.uhc.item;

import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.item.list.lobby.ConfigurationItem;
import fr.rhodless.uhc.item.list.lobby.ReturnToLobbyItem;
import fr.rhodless.uhc.item.list.lobby.ScenarioItem;
import fr.rhodless.uhc.item.list.spectator.SpectatorNavigationItem;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

@Getter
public class EngineItemHandler implements ItemHandler {
    private final GameEngine plugin;

    private final List<Item> items = new ArrayList<>();

    public EngineItemHandler(GameEngine plugin) {
        this.plugin = plugin;

        this.loadItems();
    }

    @Override
    public void loadItems() {
        // lobby
        this.items.add(new ScenarioItem());
        this.items.add(new ConfigurationItem());
        this.items.add(new ReturnToLobbyItem());

        // spectator
        this.items.add(new SpectatorNavigationItem());
    }

    @Override
    public void handleInteraction(ItemStack itemStack, Player player, boolean spectator) {
        for (Item lobbyItem : this.items) {
            if (lobbyItem.isSpectator() != spectator) continue;

            if (lobbyItem.getItemStack().isSimilar(itemStack)) {
                if (lobbyItem.getCommand() != null) {
                    player.performCommand(lobbyItem.getCommand());
                } else {
                    lobbyItem.clicked(player);
                }
                break;
            }
        }
    }
}
