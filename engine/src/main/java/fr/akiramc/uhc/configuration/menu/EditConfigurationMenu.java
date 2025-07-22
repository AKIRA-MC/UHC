package fr.akiramc.uhc.configuration.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.parameter.defaults.MaterialType;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.AnvilButton;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.configuration.Configuration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@Getter
@RequiredArgsConstructor
public class EditConfigurationMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Configuration configuration;
    private final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return configuration.getName();
    }

    @Override
    public int getSize() {
        return 3 * 9;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {

        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(11, new ChangeNameButton());
        buttons.put(12, new ChooseIconButton());
        buttons.put(13, new SwitchPublicButton());
        buttons.put(14, new SaveConfigurationButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    private class SwitchPublicButton extends Button {
        @Override
        public ItemStack getItem(Player player) {

            ItemBuilder builder = new ItemBuilder(Material.NAME_TAG);
            builder.setName("§6§lVisibilité");
            builder.setLore(
                    "§7Permet de changer la visibilité",
                    "§7de la configuration",
                    " ",
                    " §6▪ §fStatus: " + (configuration.isPublicConfiguration() ? "§aPublic" : "§cPrivée"),
                    " ",
                    "§6§l» §eCliquez-ici pour changer le status"
            );

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            configuration.setPublicConfiguration(!configuration.isPublicConfiguration());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class ChangeNameButton extends AnvilButton {
        public ChangeNameButton() {
            super(new ItemBuilder(Material.PAPER).setName("§6§lChanger le nom").setLore(
                            "§7Permet de changer le §anom",
                            "§7de la configuration",
                            " ",
                            " §e▪ §fNom: §e" + configuration.getName(),
                            " ",
                            "§6§l» §eCliquez-ici pour changer le nom"
                    ).toItemStack(),
                    "Changer le nom",
                    configuration.getName(),
                    (player, text) -> {
                        configuration.setName(text);
                        player.sendMessage(CC.prefix("Le nom de la configuration a été changé en §a" + text + "§f.", CC.UHC_PREFIX));

                        BukkitAPI.getMenuHandler().openMenu(player, EditConfigurationMenu.this);
                    });
        }
    }

    private class ChooseIconButton extends Button {
        @Override
        public ItemStack getItem(Player player) {

            boolean isDefault = configuration.getIcon() == Material.AIR;
            ItemBuilder builder = new ItemBuilder(isDefault ? Heads.CHEST_MINECART.createItemStack(player) : new ItemStack(configuration.getIcon()));
            builder.setName("§6§lChanger l'icône");
            builder.setLore(
                    "§7Permet de changer l'icône",
                    "§7de la configuration",
                    " ",
                    " §e▪ §fStatus: §e" + (isDefault ? "Icône par défaut" : MaterialType.getItemInternalName(configuration.getIcon())),
                    " ",
                    "§6§l» §eCliquez pour changer l'icône");

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new ConfigurationIconMenu(gameEngine, configuration, EditConfigurationMenu.this));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private class SaveConfigurationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.LIME_PLUS.createItemStack(player)).setName("§a§lSauvegarder").setLore(
                    "§7Permet de §asauvegarder§7 la",
                    "§7configuration avec les",
                    "§7modifications apportées",
                    " ",
                    "§6§l» §eCliquez-ici pour sauvegarder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            int maxConfigurations = profile.getRanks().hasPermission(RankWeight.CUSTOM) ? 1000 : profile.getRanks().hasPermission(RankWeight.VIP_PLUS) ? 10 : 3;
            int configurationsCount = (int) gameEngine.getConfigurationHandler().getSavedConfigurations().stream()
                    .filter(savedConfiguration -> savedConfiguration.getAuthorId().equals(player.getUniqueId()))
                    .count();

            if (configurationsCount >= maxConfigurations) {
                player.sendMessage();
                player.sendMessage("  §6§lConfigurations §f▎ Tu as atteint la limite de §b§l" + maxConfigurations + " configurations§f.");
                player.sendMessage("  §f[§e⭐§f] §eAméliore ton grade pour augmenter la limite");
                player.sendMessage();
                player.closeInventory();
                return;
            }

            gameEngine.getConfigurationHandler().saveConfiguration(configuration);
            if (oldMenu.equals(EditConfigurationMenu.this)) {
                player.closeInventory();
            } else {
                BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
            }
            player.sendMessage(CC.prefix("§fConfiguration sauvegardée avec §asuccès§f.", CC.UHC_PREFIX));
        }
    }
}
