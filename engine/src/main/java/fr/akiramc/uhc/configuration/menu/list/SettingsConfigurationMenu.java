package fr.akiramc.uhc.configuration.menu.list;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.EngineConfiguration;
import fr.akiramc.uhc.configuration.menu.ConfigurationFilter;
import fr.akiramc.uhc.configuration.menu.EditConfigurationMenu;
import fr.akiramc.uhc.configuration.menu.ShowConfigurationsMenu;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.configuration.EngineGameConfiguration;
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
                    "§6§l» §eCliquez-ici pour sauvegarder"
            )).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            int maxConfigurations = profile.getRanks().hasPermission(RankWeight.CUSTOM) ? 1000 : profile.getRanks().hasPermission(RankWeight.VIP_PLUS) ? 10 : 3;
            int configurationsCount = (int) gameEngine.getConfigurationHandler().getSavedConfigurations().stream()
                    .filter(savedConfiguration -> savedConfiguration.getAuthorId().equals(player.getUniqueId()))
                    .count();

            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
            if (!gameProfile.isMainHost()) {
                player.sendMessage(CC.prefix("§cTu dois être l'hôte de la partie pour sauvegarder une configuration.", CC.UHC_PREFIX));
                return;
            }

            if (configurationsCount >= maxConfigurations) {
                player.sendMessage();
                player.sendMessage("  §6§lConfigurations §f▎ Tu as atteint la limite de §b§l" + maxConfigurations + " configurations§f.");
                player.sendMessage("  §f[§e⭐§f] §eAméliore ton grade pour augmenter la limite");
                player.sendMessage();
                player.closeInventory();
                return;
            }

            UUID host = gameEngine.getGameHandler().getHost();
            EngineGameConfiguration clonedConfiguration = gameEngine.getGameHandler().getGameConfiguration().clone();
            EngineConfiguration savedConfiguration = new EngineConfiguration(gameEngine, host, clonedConfiguration);
            BukkitAPI.getMenuHandler().openMenu(player, new EditConfigurationMenu(gameEngine, savedConfiguration, SettingsConfigurationMenu.this));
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
            GameHandler gameHandler = gameEngine.getGameHandler();

            int configurations = (int) gameEngine.getConfigurationHandler().getSavedConfigurations().stream()
                    .filter(savedConfiguration -> savedConfiguration.getAuthorId().equals(gameHandler.getHost()))
                    .count();

            ConfigurationFilter filter = configurations > 0 ? ConfigurationFilter.MINE : ConfigurationFilter.PUBLIC;
            BukkitAPI.getMenuHandler().openMenu(player, new ShowConfigurationsMenu(gameEngine, SettingsConfigurationMenu.this,
                    filter));
        }
    }
}
