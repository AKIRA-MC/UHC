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
    public String getPrePaginatedTitle(Player p0) {
        return "Co-Hosts";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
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

    private class AddButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Heads.LIME_PLUS.createItemStack(p0)).setName("§e§lAjouter un joueur").setLore(
                    "§fPermet d'ajouter un joueur à la",
                    "§fliste des §aco-hosts§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            player.closeInventory();
            player.sendMessage(CC.prefix("§fUtilisez la commande §e/h add <joueur>§f."));
        }
    }

    @RequiredArgsConstructor
    private class RemoveButton extends Button {
        private final OfflinePlayer coHost;

        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(3).setSkullOwner(coHost.getName()).setLore(
                    "§fLe joueur §a" + coHost.getName() + "§f fait",
                    "§fpartie des §aco-hosts§f.",
                    "",
                    "§f§l» §eCliquez-ici pour le retirer"
            ).setName("§e§l" + coHost.getName()).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            gameEngine.getGameHandler().getCoHosts().remove(coHost.getUniqueId());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
