package fr.akiramc.uhc.game.configuration.menu.border;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.menu.GameRulesMenu;
import fr.akiramc.uhc.game.configuration.menu.border.list.BlocksPerSecondBorderMenu;
import fr.akiramc.uhc.game.configuration.menu.border.list.FinalBorderMenu;
import fr.akiramc.uhc.game.configuration.menu.border.list.InitialBorderMenu;
import fr.akiramc.uhc.game.configuration.menu.timer.BorderTimerMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class BorderConfigurationMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new BorderTimerButton());

        buttons.put(12, new ChangeInitialBorderButton());
        buttons.put(13, new ChangeFinalBorderButton());
        buttons.put(14, new ChangeBorderSpeedButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return "Configuration de la bordure";
    }

    private class ChangeInitialBorderButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return getInitialBorderItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new InitialBorderMenu(gameEngine, BorderConfigurationMenu.this));
        }
    }

    private class ChangeFinalBorderButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return getFinalBorderItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new FinalBorderMenu(gameEngine, BorderConfigurationMenu.this));
        }
    }

    private class ChangeBorderSpeedButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return getBorderBlocksPerSecondItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new BlocksPerSecondBorderMenu(gameEngine, BorderConfigurationMenu.this));
        }
    }

    private class BorderTimerButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return getBorderTimerItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new BorderTimerMenu(gameEngine, BorderConfigurationMenu.this));
        }
    }

    public static ItemBuilder getBorderTimerItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.IRON_FENCE).setName("§6§lRéduction de la Bordure").setLore(
                "§7Permet de définir le §atimer§7 de",
                "§7réduction de la §cbordure§7.",
                "",
                " §b▪ §fBordure: §b" + TimeUtil.niceTime(gameEngine.getGameHandler().getGameConfiguration().getTimers().getBorderTimer()),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getInitialBorderItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.STAINED_GLASS).setDurability(9).setName("§6§lBordure initial").setLore(
                "§7Permet de §aconfigurer §7la taille",
                "§7initiale de la bordure.",
                "",
                " §a▪ §fBordure: §a" + "±" + gameEngine.getGameHandler().getGameConfiguration().getBorder().getInitialBorder(),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getFinalBorderItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.STAINED_GLASS).setDurability(14).setName("§6§lBordure finale").setLore(
                "§7Permet de §aconfigurer §7la taille",
                "§7finale de la bordure.",
                "",
                " §a▪ §fBordure: §a" + "±" + gameEngine.getGameHandler().getGameConfiguration().getBorder().getFinalBorder(),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getBorderBlocksPerSecondItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.WATCH).setName("§e§lVitesse").setLore(
                "§7Permet de §aconfigurer §7la vitesse",
                "§7de réduction de la bordure.",
                "",
                " §a▪ §fVitesse: §a" + gameEngine.getGameHandler().getGameConfiguration().getBorder().getBorderBlockPerSecond() + " b/s",
                "",
                CC.CLICK_ME
        );
    }
}
