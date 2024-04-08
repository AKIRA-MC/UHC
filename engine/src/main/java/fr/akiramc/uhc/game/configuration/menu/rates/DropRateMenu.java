package fr.akiramc.uhc.game.configuration.menu.rates;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.menu.rates.list.AppleRateMenu;
import fr.akiramc.uhc.game.configuration.menu.rates.list.FlintRateMenu;
import fr.akiramc.uhc.game.configuration.menu.rates.list.PearlRateMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class DropRateMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    public static ItemBuilder getAppleRateItem(GameEngine gameEngine) {
        int rate = gameEngine.getGameHandler().getGameConfiguration().getRates().getAppleRate();
        return new ItemBuilder(Material.APPLE).setName("§c§lApple Rate").setLore(
                "§7Permet de changer le taux",
                "§7de drop des pommes.",
                "",
                " §8» §7Taux actuel: §a" + rate + "%",
                "",
                CC.CLICK_ME
        ).setAmount(rate);
    }

    public static ItemBuilder getFlintRateItem(GameEngine gameEngine) {
        int rate = gameEngine.getGameHandler().getGameConfiguration().getRates().getFlintRate();
        return new ItemBuilder(Material.FLINT).setName("§8§lFlint Rate").setLore(
                "§7Permet de changer le taux",
                "§7de drop de flint.",
                "",
                " §8» §7Taux actuel: §a" + rate + "%",
                "",
                CC.CLICK_ME
        ).setAmount(rate);
    }

    public static ItemBuilder getEnderPearlRateItem(GameEngine gameEngine) {
        int rate = gameEngine.getGameHandler().getGameConfiguration().getRates().getEnderPearlRate();
        return new ItemBuilder(Material.ENDER_PEARL).setName("§5§lPearl Rate").setLore(
                "§7Permet de changer le taux",
                "§7de drop d'ender pearl.",
                "",
                " §8» §7Taux actuel: §a" + rate + "%",
                "",
                CC.CLICK_ME
        ).setAmount(rate);
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new AppleRateButton());
        buttons.put(13, new FlintRateButton());
        buttons.put(14, new PearlRateButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return "Taux de drop";
    }

    private class AppleRateButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return getAppleRateItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new AppleRateMenu(gameEngine, DropRateMenu.this));
        }
    }

    private class FlintRateButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return getFlintRateItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new FlintRateMenu(gameEngine, DropRateMenu.this));
        }
    }

    private class PearlRateButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return getEnderPearlRateItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new PearlRateMenu(gameEngine, DropRateMenu.this));
        }
    }
}
