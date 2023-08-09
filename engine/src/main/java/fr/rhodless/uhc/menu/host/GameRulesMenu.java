package fr.rhodless.uhc.menu.host;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.util.TimeUtil;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.menu.host.border.BorderConfigurationMenu;
import fr.rhodless.uhc.menu.host.limit.OreLimitMenu;
import fr.rhodless.uhc.menu.host.rates.DropRateMenu;
import fr.rhodless.uhc.menu.host.rules.RulesMenu;
import fr.rhodless.uhc.menu.host.timer.BorderTimerMenu;
import fr.rhodless.uhc.menu.host.timer.CycleTimerMenu;
import fr.rhodless.uhc.menu.host.timer.DeconnexionTimerMenu;
import fr.rhodless.uhc.menu.host.timer.PvPTimerMenu;
import fr.rhodless.uhc.world.WorldConfigurationStatus;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@RequiredArgsConstructor
public class GameRulesMenu extends GlassMenu {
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
            BukkitAPI.getMenuHandler().openMenu(player, new OreLimitMenu(new GameRulesMenu(oldMenu)));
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
            BukkitAPI.getMenuHandler().openMenu(player, new EnchantmentLimitMenu(new GameRulesMenu(oldMenu)));
        }
    }

    private class BorderTimerButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getBorderTimerItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new BorderTimerMenu(new GameRulesMenu(oldMenu)));
        }
    }

    private class PvPTimerButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getPvPTimerItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new PvPTimerMenu(new GameRulesMenu(oldMenu)));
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
            BukkitAPI.getMenuHandler().openMenu(player, new DropRateMenu(new GameRulesMenu(oldMenu)));
        }
    }

    private class CycleTimerButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getCycleTimerItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new CycleTimerMenu(new GameRulesMenu(oldMenu)));
        }
    }

    private class DeconnexionTimerButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getDeconnexionTimerItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player,new DeconnexionTimerMenu(new GameRulesMenu(oldMenu)));
        }
    }

    public static ItemBuilder getBorderTimerItem() {
        return new ItemBuilder(Material.IRON_FENCE).setName("§e§lRéduction de la Bordure").setLore(
                "§fPermet de définir le §atimer§f de la",
                "§fbordure.",
                "",
                "§8▎ §fBordure : §a" + TimeUtil.niceTime(GameAPI.getGameHandler().getGameConfiguration().getTimers().getBorderTimer()),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getPvPTimerItem() {
        return new ItemBuilder(Material.DIAMOND_SWORD).setName("§e§lActivation PvP").setLore(
                "§fPermet de définir le §atimer§f du",
                "§fPvP.",
                "",
                "§8▎ §fPvP : §a" + TimeUtil.niceTime(GameAPI.getGameHandler().getGameConfiguration().getTimers().getPvPTimer()),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getCycleTimerItem() {
        return new ItemBuilder(Material.WATCH).setName("§e§lCycle").setLore(
                "§fPermet de définir le §acycle§f de la",
                "§fpartie.",
                "",
                "§8▎ §fCycle : §a" + TimeUtil.niceTime(GameAPI.getGameHandler().getGameConfiguration().getTimers().getCycleTimer()),
                "",
                CC.CLICK_ME
        );
    }

    public static ItemBuilder getDeconnexionTimerItem() {
        return new ItemBuilder(Material.COMPASS).setName("§e§lLimite de Déconnexion").setLore(
                "§fPermet de définir la §alimite §fde temps",
                "§fde déconnexion.",
                "",
                "§8▎ §fLimite : §a" + TimeUtil.niceTime(GameAPI.getGameHandler().getGameConfiguration().getTimers().getDeconnexionTimer()),
                "",
                CC.CLICK_ME
        );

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
            if (GameAPI.getWorldHandler().getCurrentStatus() == WorldConfigurationStatus.GENERATED) {
                player.sendMessage(CC.error("Vous ne pouvez pas modifier la configuration de la bordure car la partie est déjà générée."));
                return;
            }
            BukkitAPI.getMenuHandler().openMenu(player, new BorderConfigurationMenu(new GameRulesMenu(oldMenu)));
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
            BukkitAPI.getMenuHandler().openMenu(player,new RulesMenu(new GameRulesMenu(oldMenu)));
        }
    }
}
