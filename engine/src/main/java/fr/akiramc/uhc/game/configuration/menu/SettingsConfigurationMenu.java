package fr.akiramc.uhc.game.configuration.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.EngineSavedConfiguration;
import fr.akiramc.uhc.game.configuration.EngineGameConfiguration;
import fr.akiramc.uhc.game.configuration.menu.configuration.SavedConfigurationMenu;
import fr.akiramc.uhc.game.configuration.menu.configuration.SavedFilter;
import fr.akiramc.uhc.game.configuration.menu.configuration.SavedModifyConfigurationMenu;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
public class SettingsConfigurationMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return "Pre-Configuration";
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new MyConfigurationButton());
        buttons.put(14, new SaveConfigurationButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    private class SaveConfigurationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BOOK_AND_QUILL).setName("§a§lSauvegarder").setLore(Arrays.asList(
                    "§7Permet de §asauvegarder§7 la",
                    "§7configuration actuelle pour",
                    "§7pouvoir la §acharger§7 plus tard.",
                    "",
                    "§f§l» §eCliquez-ici pour sauvegarder"
            )).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            int playerConfigs = (int) gameEngine.getConfigurationHandler().getSavedConfigurations().stream()
                    .filter(savedConfiguration -> savedConfiguration.getAuthorId().equals(player.getUniqueId()))
                    .filter(savedConfiguration -> !savedConfiguration.isPublicConfiguration())
                    .count();
            if (playerConfigs >= 5) {
                player.sendMessage(CC.error("Vous avez atteint la limite de cinq configurations."));
                return;
            }

            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
            if (!gameProfile.isMainHost()) {
                player.sendMessage(CC.error("Vous n'avez pas la permission de sauvegarder la configuration."));
                return;
            }

            UUID host = gameEngine.getGameHandler().getHost();
            if (host == null) {
                player.sendMessage(CC.error("Aucun hôte n'est défini pour la partie."));
                return;
            }

            EngineGameConfiguration clonedConfiguration = gameEngine.getGameHandler().getGameConfiguration().clone();
            EngineSavedConfiguration savedConfiguration = new EngineSavedConfiguration(gameEngine, host, clonedConfiguration);
            BukkitAPI.getMenuHandler().openMenu(player, new SavedModifyConfigurationMenu(gameEngine, savedConfiguration, SettingsConfigurationMenu.this));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class MyConfigurationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.HOPPER).setName("§6§lCharger une Configuration").setLore(
                    "§7Permet d'afficher la liste des",
                    "§7configurations disponibles",
                    "§7et de charger une configuration.",
                    " ",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new SavedConfigurationMenu(gameEngine, SettingsConfigurationMenu.this, SavedFilter.PUBLIC));
        }
    }
}
