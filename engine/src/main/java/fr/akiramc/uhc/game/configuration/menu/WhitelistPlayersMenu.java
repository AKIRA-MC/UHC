package fr.akiramc.uhc.game.configuration.menu;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class WhitelistPlayersMenu extends PaginatedMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Joueurs whitelistés";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new AddToWhitelistButton());
        for (String whitelistedPlayer : gameEngine.getGameHandler().getWhitelistedPlayers()) {
            buttons.put(buttons.size(), new RemoveFromWhitelistButton(whitelistedPlayer));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    private class AddToWhitelistButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.LIME_PLUS.createItemStack(player)).setName("§6§lAjouter un joueur").setLore(
                    "§7Permet d'ajouter un joueur à",
                    "§7la §awhitelist§7.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            player.closeInventory();
            player.performCommand("whitelist setup");
        }
    }

    @RequiredArgsConstructor
    private class RemoveFromWhitelistButton extends Button {
        private final String whitelistedPlayer;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(3).setSkullOwner(whitelistedPlayer).setLore(
                    "§fLe joueur §a" + whitelistedPlayer + "§f fait",
                    "§fpartie de la §awhitelist§f.",
                    "",
                    "§f§l» §eCliquez-ici pour le retirer"
            ).setName("§e§l" + whitelistedPlayer).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            gameEngine.getGameHandler().getWhitelistedPlayers().remove(whitelistedPlayer);
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
