package fr.akiramc.uhc.game.configuration.menu.border;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.game.configuration.menu.border.list.BlocksPerSecondBorderMenu;
import fr.akiramc.uhc.game.configuration.menu.border.list.FinalBorderMenu;
import fr.akiramc.uhc.game.configuration.menu.border.list.InitialBorderMenu;
import fr.akiramc.uhc.world.WorldConfigurationStatus;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class BorderConfigurationMenu extends GlassMenu {
    private final Menu oldMenu;

    public static ItemBuilder getInitialBorderItem() {
        return new ItemBuilder(Material.STAINED_GLASS).setDurability(9).setName("§e§lBordure initial").setLore(
                "§fPermet de §aconfigurer §fla bordure",
                "§finitiale.",
                "",
                " §8» §fBordure : §a" + "±" + GameAPI.getGameHandler().getGameConfiguration().getBorder().getInitialBorder(),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getFinalBorderItem() {
        return new ItemBuilder(Material.STAINED_GLASS).setDurability(14).setName("§e§lBordure finale").setLore(
                "§fPermet de §aconfigurer §fla bordure",
                "§ffinale.",
                "",
                " §8» §fBordure : §a" + "±" + GameAPI.getGameHandler().getGameConfiguration().getBorder().getFinalBorder(),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getBorderBlocksPerSecondItem() {
        return new ItemBuilder(Material.WATCH).setName("§e§lVitesse").setLore(
                "§fPermet de §aconfigurer §fla vitesse",
                "§fà laquelle la bordure se rétrécie.",
                "",
                " §8» §fBordure : §a" + GameAPI.getGameHandler().getGameConfiguration().getBorder().getBorderBlockPerSecond() + " b/s",
                "",
                CC.CLICK_ME
        );
    }

    @Override
    public int getGlassColor() {
        return 2;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new ChangeInitialBorderButton());
        buttons.put(13, new ChangeFinalBorderButton());
        buttons.put(14, new ChangeBorderSpeedButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player paramPlayer) {
        return "Configuration de la bordure";
    }

    private class ChangeInitialBorderButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getInitialBorderItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (GameAPI.getWorldHandler().getCurrentStatus() == WorldConfigurationStatus.GENERATED) {
                player.sendMessage(CC.error("Vous ne pouvez pas modifier la configuration de la bordure car la map est déjà générée."));
                return;
            }
            BukkitAPI.getMenuHandler().openMenu(player, new InitialBorderMenu(BorderConfigurationMenu.this));
        }
    }

    private class ChangeFinalBorderButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getFinalBorderItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new FinalBorderMenu(BorderConfigurationMenu.this));
        }
    }

    private class ChangeBorderSpeedButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getBorderBlocksPerSecondItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new BlocksPerSecondBorderMenu(BorderConfigurationMenu.this));
        }
    }
}
