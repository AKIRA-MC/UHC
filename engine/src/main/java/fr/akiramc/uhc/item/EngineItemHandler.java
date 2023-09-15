package fr.akiramc.uhc.item;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.list.lobby.ConfigurationItem;
import fr.akiramc.uhc.item.list.lobby.ReturnToLobbyItem;
import fr.akiramc.uhc.item.list.lobby.ScenarioItem;
import fr.akiramc.uhc.item.list.spectator.RandomTeleportationItem;
import fr.akiramc.uhc.item.list.spectator.SpectatorNavigationItem;
import fr.akiramc.uhc.item.list.spectator.SpectatorReturnToLobbyItem;
import fr.akiramc.uhc.item.list.spectator.TeleportToCenterItem;
import fr.akiramc.uhc.item.list.staff.DiamondCheckerItem;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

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
        this.items.add(new ScenarioItem());
        this.items.add(new ConfigurationItem());
        this.items.add(new ReturnToLobbyItem());

        // spectator
        this.items.add(new RandomTeleportationItem());
        this.items.add(new SpectatorNavigationItem());
        this.items.add(new SpectatorReturnToLobbyItem());
        this.items.add(new TeleportToCenterItem());

        // staff
        this.items.add(new DiamondCheckerItem());
    }

    @Override
    public void handleInteraction(ItemStack itemStack, Player player, boolean spectator) {
        for (Item lobbyItem : this.items) {
            if (!lobbyItem.isStaff() && lobbyItem.isSpectator() != spectator) continue;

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
