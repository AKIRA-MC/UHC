package fr.akiramc.uhc.game.configuration.menu.configuration;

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
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.rank.ProfileGrant;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.EngineGameConfiguration;
import fr.akiramc.uhc.game.configuration.menu.configuration.list.SavedChooseIconMenu;
import fr.akiramc.uhc.configuration.SavedConfiguration;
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
public class SavedModifyConfigurationMenu extends GlassMenu {
    private final SavedConfiguration savedConfiguration;
    private final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return savedConfiguration.getName();
    }

    @Override
    public int getGlassColor() {
        return 6;
    }

    @Override
    public int getSize() {
        return 3 * 9;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {

        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(11, new ChangeNameButton(savedConfiguration, oldMenu));
        buttons.put(12, new SaveGameConfigurationButton(savedConfiguration));
        buttons.put(13, new ChooseIconButton(savedConfiguration, oldMenu));

        Profile profile = ClientAPI.getInstance().getProfileHandler().getProfile(player.getUniqueId());
        ProfileGrant grant = profile.getRanks().getActiveGrant();

        if (grant.getRank().isAdministrator()) {
            buttons.put(14, new SwitchPublicButton(savedConfiguration));
        }

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public void onClose(Player player) {
        GameAPI.getSavedConfigurationHandler().updateConfiguration(savedConfiguration);
    }

    private class ChangeNameButton extends AnvilButton {

        public ChangeNameButton(SavedConfiguration savedConfiguration, Menu oldMenu) {
            super(new ItemBuilder(Material.PAPER).setName("§e§lChanger le nom").setLore(
                            "§fPermet de changer le §anom§f de la",
                            "§fconfiguration",
                            " ",
                            " §8» §7Nom : §e" + savedConfiguration.getName(),
                            " ",
                            "§6§l» §eCliquez-ici pour changer le nom"
                    ).toItemStack(),
                    "Changer le nom",
                    savedConfiguration.getName(),
                    (player, text) -> {
                        savedConfiguration.setName(text);
                        player.sendMessage(CC.prefix("Le nom de la configuration a été changé en §a" + text + "§f."));

                        BukkitAPI.getMenuHandler().openMenu(player, SavedModifyConfigurationMenu.this);
                    });
        }
    }

    @RequiredArgsConstructor
    private static class SwitchPublicButton extends Button {

        private final SavedConfiguration savedConfiguration;

        @Override
        public ItemStack getItem(Player player) {

            ItemBuilder builder = new ItemBuilder(Material.NAME_TAG);
            builder.setName("§e§lRendre la configuration publique");
            builder.setLore(
                    "§fPermet de rendre la configuration",
                    "§apublique§f.",
                    " ",
                    " §8» §7Status : " + (savedConfiguration.isPublicConfiguration() ? "§aPublique" : "§cPrivée"),
                    " ",
                    "§6§l» §eCliquez-ici pour changer le status"
            );

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            savedConfiguration.setPublicConfiguration(!savedConfiguration.isPublicConfiguration());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    @RequiredArgsConstructor
    private static class SaveGameConfigurationButton extends Button {
        private final SavedConfiguration savedConfiguration;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.STORAGE_MINECART);
            builder.setName("§a§lCharger la configuration");
            builder.setLore(
                    "§fPermet de §acharger §fla configuration",
                    "§fde la partie avec cette §asauvegarde§f.",
                    " ",
                    "§6§l» §eCliquez-ici pour charger");

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            player.sendMessage(CC.prefix("§fLa configuration de la partie a été chargée avec §asuccès§f à " +
                    "l'intérieur de cette §asauvegarde§f."));
            EngineGameConfiguration gameConfiguration = GameEngine.getInstance().getGameHandler().getGameConfiguration();
            savedConfiguration.setGameConfiguration(gameConfiguration.clone());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    @RequiredArgsConstructor
    private class ChooseIconButton extends Button {

        private final SavedConfiguration savedConfiguration;
        private final Menu oldMenu;

        @Override
        public ItemStack getItem(Player player) {

            boolean isDefault = savedConfiguration.getIcon() == Material.AIR;
            ItemBuilder builder = new ItemBuilder(isDefault ? Heads.CHEST_MINECART.toItemStack() : new ItemStack(savedConfiguration.getIcon()));
            builder.setName("§e§lChanger l'icône");
            builder.setLore(
                    "§fPermet de changer l'§aicône§f de la configuration",
                    " ",
                    " §8» §fStatus : §e" + (isDefault ? "Icône par défaut" : MaterialType.getItemInternalName(savedConfiguration.getIcon())),
                    " ",
                    "§6§l» §eCliquez pour changer l'icône");

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new SavedChooseIconMenu(savedConfiguration, SavedModifyConfigurationMenu.this));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
