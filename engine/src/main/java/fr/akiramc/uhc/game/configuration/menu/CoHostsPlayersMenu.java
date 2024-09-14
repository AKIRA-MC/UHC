package fr.akiramc.uhc.game.configuration.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
public class CoHostsPlayersMenu extends PaginatedMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Co-Hosts";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new AddButton());
        for (UUID coHost : gameEngine.getGameHandler().getCoHosts()) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(coHost);
            if (offlinePlayer == null)
                continue;
            buttons.put(buttons.size(), new RemoveButton(offlinePlayer));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    private static class AddButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.LIME_PLUS.createItemStack(player)).setName("§6§lAjouter un joueur").setLore(
                    "§7Permet d'ajouter un joueur",
                    "§7à la liste des §aco-hosts§7.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            player.closeInventory();
            player.sendMessage(CC.prefix("§fUtilisez la commande §6/§eh add <joueur>§f."));
        }
    }

    @RequiredArgsConstructor
    private class RemoveButton extends Button {
        private final OfflinePlayer coHost;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(3).setSkullOwner(coHost.getName()).setLore(
                    "§7Le joueur §a" + coHost.getName() + "§7 fait",
                    "§7partie des §aco-hosts§f.",
                    "",
                    "§f§l» §cTouche-drop: §fRetirer"
            ).setName("§6§l" + coHost.getName()).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (clickType == ClickType.DROP) {
                gameEngine.getGameHandler().getCoHosts().remove(coHost.getUniqueId());
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
