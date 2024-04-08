package fr.akiramc.uhc.module.menu.timer;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.module.menu.ModuleMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class RolesTimerMenu extends GlassMenu {
    private final GameEngine gameEngine;

    private final Menu oldMenu;

    @Override
    public int getGlassColor() {
        return 13;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(10, new RemoveValue(DyeColor.RED, ChatColor.RED, 10 * 60));
        buttons.put(11, new RemoveValue(DyeColor.ORANGE, ChatColor.GOLD, 5 * 60));
        buttons.put(12, new RemoveValue(DyeColor.YELLOW, ChatColor.YELLOW, 60));

        buttons.put(13, new DisplayButton(ModuleMenu.getRolesTimerItem(gameEngine).toItemStack()));

        buttons.put(14, new AddValue(DyeColor.LIGHT_BLUE, ChatColor.AQUA, 60));
        buttons.put(15, new AddValue(DyeColor.LIME, ChatColor.GREEN, 5 * 60));
        buttons.put(16, new AddValue(DyeColor.GREEN, ChatColor.DARK_GREEN, 10 * 60));

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return "Annonce des Rôles";
    }

    @RequiredArgsConstructor
    private class RemoveValue extends Button {
        private final DyeColor color;
        private final ChatColor chatColor;
        private final int value;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BANNER).setBannerColor(DyeColor.WHITE)
                    .addBannerPattern(new Pattern(color, PatternType.STRIPE_MIDDLE))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_TOP))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.BORDER))
                    .setName(chatColor + "-" + TimeUtil.niceTime(value))
                    .hideItemFlags()
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (gameEngine.getGameHandler().getGameConfiguration().getTimers().getRolesTimer() - value <= 60) {
                playFail(player);
                gameEngine.getGameHandler().getGameConfiguration().getTimers().setRolesTimer(60);
                return;
            }

            gameEngine.getGameHandler().getGameConfiguration().getTimers()
                    .setRolesTimer(gameEngine.getGameHandler().getGameConfiguration().getTimers().getRolesTimer() - value);
        }
    }

    @RequiredArgsConstructor
    private class AddValue extends Button {
        private final DyeColor color;
        private final ChatColor chatColor;
        private final int value;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.BANNER).setBannerColor(DyeColor.WHITE)
                    .addBannerPattern(new Pattern(color, PatternType.STRIPE_CENTER))
                    .addBannerPattern(new Pattern(color, PatternType.STRIPE_MIDDLE))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_TOP))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM))
                    .addBannerPattern(new Pattern(DyeColor.WHITE, PatternType.BORDER))
                    .setName(chatColor + "+" + TimeUtil.niceTime(value))
                    .hideItemFlags()
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = gameEngine.getGameHandler().getGameConfiguration();
            if (gameConfiguration.getTimers().getRolesTimer() + value > 120 * 60) {
                playFail(player);
                gameConfiguration.getTimers().setRolesTimer(120 * 60);
                return;
            }

            gameConfiguration.getTimers().setRolesTimer(gameConfiguration.getTimers().getRolesTimer() + value);
        }
    }
}
