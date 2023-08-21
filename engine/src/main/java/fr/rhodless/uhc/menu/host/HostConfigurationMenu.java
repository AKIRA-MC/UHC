package fr.rhodless.uhc.menu.host;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.button.AnvilButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.EngineGameHandler;
import fr.rhodless.uhc.game.start.task.StartTask;
import fr.rhodless.uhc.game.state.GameState;
import fr.rhodless.uhc.menu.host.inventory.StartInventoryMenu;
import fr.rhodless.uhc.menu.host.module.ModuleMenu;
import fr.rhodless.uhc.menu.host.saved.SavedConfigurationMenu;
import fr.rhodless.uhc.menu.host.saved.SavedFilter;
import org.bukkit.DyeColor;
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
public class HostConfigurationMenu extends GlassMenu {
    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(13, new ChangeSlotsButton());
        buttons.put(22, new GameRulesButton());

        buttons.put(10, new SpectatorButton());
        buttons.put(18, new ScenarioButton());

        buttons.put(16, new WorldManagementButton());
        buttons.put(26, new InventoriesButton());

        buttons.put(30, new TeamsButton());
        buttons.put(32, new ModuleButton());

        buttons.put(37, new ChangeServerNameButton());
        buttons.put(47, new SavedConfigurationButton());

        buttons.put(43, new WhitelistPlayersButton());
        buttons.put(51, new PartyAccessibilityButton());

        if (GameAPI.getGameHandler().getGameState() == GameState.WAITING) {
            buttons.put(49, new StartButton());
        }

        return buttons;
    }

    @Override
    public String getTitle(Player paramPlayer) {
        return "Configuration";
    }

    public static class ChangeSlotsButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.SKULL_ITEM).setDurability(3).setName("§e§lSlots").setLore(
                    "§fPermet de changer le §anombre§f de slots",
                    "§fde la §epartie§f.", "",
                    "§8▎ §fNombre de slots : §a" + GameAPI.getGameHandler().getGameConfiguration().getSlots(),
                    "",
                    CC.CLICK_ME
            ).setAmount(GameAPI.getGameHandler().getGameConfiguration().getSlots()).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ChangeSlotsMenu(new HostConfigurationMenu()));
        }
    }

    private static class TeamsButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BANNER).setBannerColor(DyeColor.RED).setName("§e§lTeams").setLore(
                    "§fPermet de §aconfigurer §ftoutes les",
                    "§finformations concernant les §eteams§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            player.sendMessage(CC.error("Cette fonctionnalité n'est pas disponible pour le moment."));
            Button.playFail(player);
        }
    }

    private static class SpectatorButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.EYE_OF_ENDER).setName("§e§lSpectateur").setLore(
                    "§fPermet d'§aactiver §fou §cdésactiver §fles",
                    "§fspectateurs.",
                    "",
                    "§8▎ §fSpectateurs: " + (GameAPI.getGameHandler().getGameConfiguration().isSpectator() ? "§aActivés" : "§cDésactivés"),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameAPI.getGameHandler().getGameConfiguration().setSpectator(!GameAPI.getGameHandler().getGameConfiguration().isSpectator());
        }
    }

    private static class StartButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            if (GameEngine.getInstance().getGameHandler().getStartExecutorRunnable() == null)
                return new ItemBuilder(Material.EMERALD_BLOCK).setName("§a§lLancer").setLore(
                        "§fPermet de §alancer §fla partie. Vous pouvez",
                        "§cannuler §fle lancement.",
                        "",
                        CC.CLICK_ME
                ).toItemStack();
            else
                return new ItemBuilder(Material.REDSTONE_BLOCK).setName("§c§lAnnuler").setLore(
                        "§fPermet d'§canuler §fle lancement de la",
                        "§fpartie.",
                        "",
                        CC.CLICK_ME
                ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            EngineGameHandler gameHandler = GameEngine.getInstance().getGameHandler();

            if (gameHandler.getStartExecutorRunnable() == null) {
                gameHandler.setStartExecutorRunnable(new StartTask());
            } else {
                gameHandler.getStartExecutorRunnable().cancel();
                gameHandler.setStartExecutorRunnable(null);
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private static class ScenarioButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BOOK).setName("§e§lScénarios").setLore(
                    "§fPermet d'§aactiver §fou §cdésactiver §fles",
                    "§fscénarios.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new EditScenariosMenu(new HostConfigurationMenu()));
        }
    }

    private static class WorldManagementButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Heads.WORLD.toItemStack()).setName("§e§lGestion du monde").setLore(
                    "§fPermet de §aconfigurer §ftoutes les",
                    "§finformations concernant le §emonde§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new WorldManagementMenu(new HostConfigurationMenu()));
        }
    }

    private static class ChangeServerNameButton extends AnvilButton {
        public ChangeServerNameButton() {
            super(new ItemBuilder(Material.NAME_TAG).setName("§e§lNom du serveur").setLore(
                    "§fPermet de changer le §anom §fdu serveur.",
                    "",
                    "§8▎ §fNom actuel : §a" + GameAPI.getGameHandler().getGameConfiguration().getName(),
                    "",
                    CC.CLICK_ME
            ).toItemStack(), "Renommer la partie", GameAPI.getGameHandler().getGameConfiguration().getName(), (player, s) -> {
                GameAPI.getGameHandler().getGameConfiguration().setName(s);
                player.sendMessage(CC.prefix("§fVous avez changé le nom de la partie en §e" + s + "§f."));
                Button.playSuccess(player);
                BukkitAPI.getMenuHandler().openMenu(player, new HostConfigurationMenu());
            });
        }
    }

    private static class ModuleButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.PRISMARINE_SHARD).setName("§e§lMode de jeu").setLore(
                    "§fPermet de §aconfigurer §fle mode de jeu",
                    "§fde la §epartie§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ModuleMenu(new HostConfigurationMenu()));
        }
    }

    private static class PartyAccessibilityButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Heads.CHEST_MINECART.toItemStack()).setName("§e§lAccès à la partie").setLore(
                    "§fPermet de §aconfigurer §fl'accès à la partie.",
                    "",
                    "§8▎ §fAccès: " + (GameAPI.getGameHandler().getGameConfiguration().isWhitelist() ? "§cPrivé" : "§aPublic"),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameAPI.getGameHandler().getGameConfiguration().setWhitelist(!GameAPI.getGameHandler().getGameConfiguration().isWhitelist());
        }
    }

    private static class WhitelistPlayersButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BOOK_AND_QUILL).setName("§e§lJoueurs Whitelist").setLore(
                    "§fPermet de §aconfigurer §fles joueurs whitelist",
                    "§fde la §epartie§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new WhitelistPlayersMenu(new HostConfigurationMenu()));
        }
    }

    private static class GameRulesButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.ITEM_FRAME).setName("§e§lRègles de la partie").setLore(
                    "§fPermet de §aconfigurer §fles règles",
                    "§fde la §epartie§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new GameRulesMenu(new HostConfigurationMenu()));
        }
    }

    // removed from the menu
    private static class CoHostsPlayersButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.COMPASS).setName("§e§lCo-Hosts").setLore(
                    "§fPermet de §aconfigurer §fles joueurs co-hosts",
                    "§fde la §epartie§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new CoHostsPlayersMenu(new HostConfigurationMenu()));
        }
    }

    private static class InventoriesButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.CHEST).setName("§e§lInventaire").setLore(
                    "§fPermet de §aconfigurer §fles inventaires",
                    "§fde la §epartie§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new StartInventoryMenu(new HostConfigurationMenu()));
        }
    }

    private static class SavedConfigurationButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.COMPASS).setName("§e§lConfiguration sauvegardée").setLore(
                    "§fPermet de §avoir §ftoutes les",
                    "§fconfigurations §asauvegardées§f.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new SavedConfigurationMenu(new HostConfigurationMenu(), SavedFilter.MINE));
        }
    }
}
