package fr.akiramc.uhc.game.configuration.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.impl.uhc.UHCMode;
import fr.akiramc.shared.mode.impl.uhc.WorldType;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.menu.border.BorderConfigurationMenu;
import fr.akiramc.uhc.game.configuration.menu.inventory.StartInventoryMenu;
import fr.akiramc.uhc.game.configuration.menu.limit.OreLimitMenu;
import fr.akiramc.uhc.game.configuration.menu.nether.NetherConfigurationMenu;
import fr.akiramc.uhc.game.configuration.menu.rates.DropRateMenu;
import fr.akiramc.uhc.game.configuration.menu.rules.RulesMenu;
import fr.akiramc.uhc.game.configuration.menu.timer.BorderTimerMenu;
import fr.akiramc.uhc.game.configuration.menu.timer.CycleTimerMenu;
import fr.akiramc.uhc.game.configuration.menu.timer.DeconnexionTimerMenu;
import fr.akiramc.uhc.game.configuration.menu.timer.PvPTimerMenu;
import fr.akiramc.uhc.module.Module;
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
        return 14;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(10, new OreLimitButton());
        buttons.put(11, new EnchantementLimitButton());

        buttons.put(15, new NetherConfigurationButton());
        buttons.put(16, new PvPTimerButton());

        buttons.put(28, new DropRateButton());
        buttons.put(29, new CycleTimerButton());

        buttons.put(22, new RulesButton());

        buttons.put(34, new DeconnexionTimerButton());
        buttons.put(33, new BorderConfigurationButton());

        buttons.put(18, new InventoriesButton());
        buttons.put(26, new SpectatorButton());

        if (oldMenu != null) {
            buttons.put(40, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return "Règles de la partie";
    }

    private class InventoriesButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.CHEST).setName("§6§lInventaire").setLore(
                    "§7Permet de §bconfigurer§7 les",
                    "§7inventaires de la partie.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new StartInventoryMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class SpectatorButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean spectators = gameEngine.getGameHandler().getGameConfiguration().isSpectator();
            return new ItemBuilder(Material.FIREWORK_CHARGE).setName("§6§lSpectateurs").setLore(
                    "§7Permet d'activer l'§baccès§7 aux",
                    "§7spectateurs.",
                    "",
                    " §8» §7Spectateurs: " + (spectators ? "§aActivés" : "§cDésactivés"),
                    "",
                    CC.CLICK_ME
            ).setAmount(spectators ? 1 : 0).hideItemFlags().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            gameEngine.getGameHandler().getGameConfiguration().setSpectator(!gameEngine.getGameHandler().getGameConfiguration().isSpectator());
        }
    }

    private class OreLimitButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.DIAMOND_ORE.createItemStack(player)).setName("§6§lLimites des minerais").setLore(
                    "§7Permet de définir la §blimite",
                    "§7des §aminerais§7.",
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
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.ENCHANTED_BOOK).setName("§6§lLimites des enchantements").setLore(
                    "§7Permet de définir la §blimite",
                    "§7des §aenchantements§7.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new EnchantmentLimitMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class PvPTimerButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return getPvPTimerItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new PvPTimerMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class DropRateButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.APPLE).setName("§6§lDrop Rates").setLore(
                    "§7Permet de modifier les taux",
                    "§7de drops.",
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
        public ItemStack getItem(Player player) {
            return getCycleTimerItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new CycleTimerMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class DeconnexionTimerButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return getDisconnectTimerItem(gameEngine).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new DeconnexionTimerMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class NetherConfigurationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.NETHERRACK).setName("§6§lConfiguration Nether").setLore(
                    "§7Permet de §bconfigurer §7toutes",
                    "§7les options du §cnether§7.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            Module module = gameEngine.getModuleHandler().getCurrentModule();

            boolean nether = module != null && ((UHCMode) API.getModeHandler().getMode(module.getModeId())).getWorldTypes().contains(WorldType.NETHER);

            if (!nether) {
                player.sendMessage(CC.prefix("§cLa gestion du Nether est désactivée pour ce mode de jeu.", CC.UHC_PREFIX));
                return;
            }

            BukkitAPI.getMenuHandler().openMenu(player, new NetherConfigurationMenu(gameEngine, GameRulesMenu.this));
        }
    }

    private class BorderConfigurationButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.STAINED_GLASS).setDurability(9).setName("§6§lConfiguration Bordure").setLore(
                    "§7Permet de §bconfigurer §7toutes",
                    "§7les options de la §cbordure§7.",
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
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.ITEM_FRAME).setName("§6§lRègles").setLore(
                    "§7Permet de §bconfigurer §7les",
                    "§7règles de la partie.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new RulesMenu(gameEngine, GameRulesMenu.this));
        }
    }

    public static ItemBuilder getPvPTimerItem(GameEngine gameEngine) {
        int pvpTimer = gameEngine.getGameHandler().getGameConfiguration().getTimers().getPvPTimer();
        return new ItemBuilder(Material.DIAMOND_SWORD).setName("§6§lActivation PvP").setLore(
                "§7Permet de définir le §atimer§7",
                "§7d'activation du §cPvP§7.",
                "",
                " §8» §7PvP: §b" + TimeUtil.niceTime(pvpTimer),
                "",
                CC.CLICK_ME
        ).setAmount(pvpTimer / 60).hideItemFlags();
    }

    public static ItemBuilder getCycleTimerItem(GameEngine gameEngine) {
        int cycleTime = gameEngine.getGameHandler().getGameConfiguration().getTimers().getCycleTimer();
        return new ItemBuilder(Material.WATCH).setName("§6§lCycle").setLore(
                "§7Permet de définir le §atimer§7",
                "§7du §ccycle§7.",
                "",
                " §8» §7Cycle: §b" + TimeUtil.niceTime(cycleTime),
                "",
                CC.CLICK_ME
        ).setAmount(cycleTime / 60).hideItemFlags();
    }

    public static ItemBuilder getDisconnectTimerItem(GameEngine gameEngine) {
        int disconnectTime = gameEngine.getGameHandler().getGameConfiguration().getTimers().getDeconnexionTimer();
        return new ItemBuilder(Material.COMPASS).setName("§6§lLimite de Déconnexion").setLore(
                "§7Permet de définir la §blimite§7",
                "§7de §cdéconnexion§7.",
                "",
                " §8» §7Limite: §b" + TimeUtil.niceTime(disconnectTime),
                "",
                CC.CLICK_ME
        ).setAmount(disconnectTime / 60).hideItemFlags();
    }
}
