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

        buttons.put(11, new ChangeNameButton(configuration));
        buttons.put(12, new ChooseIconButton(configuration));
        buttons.put(13, new SwitchPublicButton(configuration));
        buttons.put(14, new SaveConfigurationButton(configuration));

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class SwitchPublicButton extends Button {

        private final Configuration configuration;

        @Override
        public ItemStack getItem(Player player) {

            ItemBuilder builder = new ItemBuilder(Material.NAME_TAG);
            builder.setName("§6§lVisibilité");
            builder.setLore(
                    "§7Permet de changer la visibilité",
                    "§7de la configuration",
                    " ",
                    " §8» §7Status: " + (configuration.isPublicConfiguration() ? "§aPublic" : "§cPrivée"),
                    " ",
                    "§f§l» §eCliquez-ici pour changer le status"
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

        public ChangeNameButton(Configuration configuration) {
            super(new ItemBuilder(Material.PAPER).setName("§6§lChanger le nom").setLore(
                            "§7Permet de changer le §anom",
                            "§7de la configuration",
                            " ",
                            " §8» §7Nom: §e" + configuration.getName(),
                            " ",
                            "§f§l» §eCliquez-ici pour changer le nom"
                    ).toItemStack(),
                    "Changer le nom",
                    configuration.getName(),
                    (player, text) -> {
                        configuration.setName(text);
                        player.sendMessage(CC.prefix("Le nom de la configuration a été changé en §a" + text + "§f."));

                        BukkitAPI.getMenuHandler().openMenu(player, EditConfigurationMenu.this);
                    });
        }
    }

    @RequiredArgsConstructor
    private class ChooseIconButton extends Button {
        private final Configuration configuration;

        @Override
        public ItemStack getItem(Player player) {

            boolean isDefault = configuration.getIcon() == Material.AIR;
            ItemBuilder builder = new ItemBuilder(isDefault ? Heads.CHEST_MINECART.createItemStack(player) : new ItemStack(configuration.getIcon()));
            builder.setName("§6§lChanger l'icône");
            builder.setLore(
                    "§7Permet de changer l'icône",
                    "§7de la configuration",
                    " ",
                    " §8» §7Status: §e" + (isDefault ? "Icône par défaut" : MaterialType.getItemInternalName(configuration.getIcon())),
                    " ",
                    "§f§l» §eCliquez pour changer l'icône");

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

    @RequiredArgsConstructor
    private class SaveConfigurationButton extends Button {
        private final Configuration configuration;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.LIME_PLUS.createItemStack(player)).setName("§a§lSauvegarder").setLore(
                    "§7Permet de §asauvegarder§7 la",
                    "§7configuration avec les",
                    "§7modifications apportées",
                    " ",
                    "§f§l» §eCliquez-ici pour sauvegarder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            gameEngine.getConfigurationHandler().saveConfiguration(configuration);
            if (oldMenu.equals(EditConfigurationMenu.this)) {
                player.closeInventory();
            } else {
                BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
            }
            player.sendMessage(CC.prefix("§fConfiguration sauvegardée avec §asuccès§f."));
        }
    }
}
