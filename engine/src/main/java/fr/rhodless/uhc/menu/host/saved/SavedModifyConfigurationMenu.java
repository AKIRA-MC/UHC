package fr.rhodless.uhc.menu.host.saved;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.AnvilButton;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.ClientAPI;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.profile.modules.rank.ProfileGrant;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.menu.host.saved.list.SavedChooseIconMenu;
import fr.rhodless.uhc.saves.SavedConfiguration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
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

    @RequiredArgsConstructor
    private static class ChooseIconButton extends Button {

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
                    "§8▎ §fStatus: §e" + (isDefault ? "Icône par défaut" : savedConfiguration.getIcon().name()),
                    " ",
                    "§6§l» §eCliquez pour changer l'icône");

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            BukkitAPI.getMenuHandler().openMenu(player, new SavedChooseIconMenu(savedConfiguration, oldMenu));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private static class ChangeNameButton extends AnvilButton {

        public ChangeNameButton(SavedConfiguration savedConfiguration, Menu oldMenu) {
            super(new ItemBuilder(Material.PAPER).setName("§e§lChanger le nom").setLore(
                            "§fPermet de changer le §anom§f de la configuration",
                            " ",
                            "§8▎ §fStatus: §e" + savedConfiguration.getName(),
                            " ",
                            "§6§l» §eCliquez pour changer le nom"
                    ).toItemStack(),
                    "Changer le nom",
                    savedConfiguration.getName(),
                    (player, text) -> {
                        savedConfiguration.setName(text);
                        player.sendMessage(CC.prefix("§aLe nom de la configuration a été changé en §e" + text + "§a."));
                        BukkitAPI.getMenuHandler().openMenu(player, new SavedModifyConfigurationMenu(savedConfiguration, oldMenu));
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
                    "§fPermet de rendre la configuration §apublique",
                    " ",
                    "§8▎ §fStatus: §e" + (savedConfiguration.isPublicConfiguration() ? "§aOui" : "§cNon"),
                    " ",
                    "§6§l» §eCliquez pour rendre la configuration publique");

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
            builder.setName("§e§lCharger la configuration");
            builder.setLore(
                    "§fPermet de §acharger §fla configuration",
                    "§fde la partie dans cette sauvegarde.",
                    " ",
                    "§6§l» §eCliquez pour charger la configuration");

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            player.sendMessage(CC.prefix("§fLa configuration de la partie a été chargée avec §asuccès§f à l'intérieur de cette §asauvegarde§f."));
            savedConfiguration.setGameConfiguration(GameAPI.getGameHandler().getGameConfiguration());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
