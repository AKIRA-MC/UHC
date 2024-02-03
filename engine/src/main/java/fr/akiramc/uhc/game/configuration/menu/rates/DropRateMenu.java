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
        return new ItemBuilder(Material.APPLE).setName("§c§lApple Rate").setLore(
                "§fPermet de §aconfigurer §fle taux de",
                "§fpommes.",
                "",
                " §8» §fTaux actuel : §a" + gameEngine.getGameHandler().getGameConfiguration().getRates().getAppleRate() + "%",
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getFlintRateItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.FLINT).setName("§8§lFlint Rate").setLore(
                "§fPermet de §aconfigurer §fle taux de",
                "§fflint.",
                "",
                " §8» §fTaux actuel : §a" + gameEngine.getGameHandler().getGameConfiguration().getRates().getFlintRate() + "%",
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getEnderPearlRateItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.ENDER_PEARL).setName("§5§lPearl Rate").setLore(
                "§fPermet de §aconfigurer §fle taux d'ender",
                "§fpearl.",
                "",
                " §8» §fTaux actuel : §a" + gameEngine.getGameHandler().getGameConfiguration().getRates().getEnderPearlRate() + "%",
                "",
                CC.CLICK_ME
        );
    }

    @Override
    public int getGlassColor() {
        return 12;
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
    public String getTitle(Player paramPlayer) {
        return "Drop Rate";
    }

    private class AppleRateButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getAppleRateItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new AppleRateMenu(gameEngine, DropRateMenu.this));
        }
    }

    private class FlintRateButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getFlintRateItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new FlintRateMenu(gameEngine, DropRateMenu.this));
        }
    }

    private class PearlRateButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getEnderPearlRateItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new PearlRateMenu(gameEngine, DropRateMenu.this));
        }
    }
}
