package fr.akiramc.uhc.game.configuration.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.menu.border.BorderConfigurationMenu;
import fr.akiramc.uhc.game.configuration.menu.limit.OreLimitMenu;
import fr.akiramc.uhc.game.configuration.menu.rates.DropRateMenu;
import fr.akiramc.uhc.game.configuration.menu.rules.RulesMenu;
import fr.akiramc.uhc.game.configuration.menu.timer.BorderTimerMenu;
import fr.akiramc.uhc.game.configuration.menu.timer.CycleTimerMenu;
import fr.akiramc.uhc.game.configuration.menu.timer.DeconnexionTimerMenu;
import fr.akiramc.uhc.game.configuration.menu.timer.PvPTimerMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class GameRulesMenu extends GlassMenu {
    private final GameEngine gameEngine;
    private final Menu oldMenu;

    @Override
    public int getGlassColor() {
        return 6;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(10, new OreLimitButton());
        buttons.put(11, new EnchantementLimitButton());

        buttons.put(15, new BorderTimerButton());
        buttons.put(16, new PvPTimerButton());

        buttons.put(28, new DropRateButton());
        buttons.put(29, new CycleTimerButton());

        buttons.put(22, new RulesButton());

        buttons.put(34, new DeconnexionTimerButton());
        buttons.put(33, new BorderConfigurationButton());

        if (oldMenu != null) {
            buttons.put(40, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player paramPlayer) {
        return "Régles de la partie";
    }

    private class OreLimitButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Heads.DIAMOND_ORE.toItemStack()).setName("§e§lLimites des minerais").setLore(
                    "§fPermet de définir les §alimites§f des",
                    "§fminerais.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new OreLimitMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class EnchantementLimitButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.ENCHANTED_BOOK).setName("§e§lLimites des enchantements").setLore(
                    "§fPermet de définir les §alimites§f des",
                    "§fenchantements.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new EnchantmentLimitMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class BorderTimerButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getBorderTimerItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new BorderTimerMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class PvPTimerButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getPvPTimerItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new PvPTimerMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class DropRateButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.APPLE).setName("§e§lDrop Rates").setLore(
                    "§fPermet de §amodifier §fles taux de",
                    "§fdrops.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new DropRateMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class CycleTimerButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getCycleTimerItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new CycleTimerMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class DeconnexionTimerButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getDisconnectTimerItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new DeconnexionTimerMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class BorderConfigurationButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.STAINED_GLASS).setDurability(9).setName("§e§lConfiguration Bordure").setLore(
                    "§fPermet de §aconfigurer §ftoutes les",
                    "§finformations de la §cbordure§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new BorderConfigurationMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class RulesButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.ITEM_FRAME).setName("§e§lRègles").setLore(
                    "§fPermet de §aconfigurer §fles items",
                    "§fet les règles de partie.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new RulesMenu(gameEngine, GameRulesMenu.this));
        }
    }

    public static ItemBuilder getBorderTimerItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.IRON_FENCE).setName("§e§lRéduction de la Bordure").setLore(
                "§fPermet de définir le §atimer§f de la",
                "§fbordure.",
                "",
                " §8» §fBordure : §a" + TimeUtil.niceTime(gameEngine.getGameHandler().getGameConfiguration().getTimers().getBorderTimer()),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getPvPTimerItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.DIAMOND_SWORD).setName("§e§lActivation PvP").setLore(
                "§fPermet de définir le §atimer§f du",
                "§fPvP.",
                "",
                " §8» §fPvP : §a" + TimeUtil.niceTime(gameEngine.getGameHandler().getGameConfiguration().getTimers().getPvPTimer()),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getCycleTimerItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.WATCH).setName("§e§lCycle").setLore(
                "§fPermet de définir le §acycle§f de la",
                "§fpartie.",
                "",
                " §8» §fCycle : §a" + TimeUtil.niceTime(gameEngine.getGameHandler().getGameConfiguration().getTimers().getCycleTimer()),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getDisconnectTimerItem(GameEngine gameEngine) {
        return new ItemBuilder(Material.COMPASS).setName("§e§lLimite de Déconnexion").setLore(
                "§fPermet de définir la §alimite §fde temps",
                "§fde déconnexion.",
                "",
                " §8» §fLimite : §a" + TimeUtil.niceTime(gameEngine.getGameHandler().getGameConfiguration().getTimers().getDeconnexionTimer()),
                "",
                CC.CLICK_ME
        );
    }
}
