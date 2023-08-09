package fr.rhodless.uhc.menu.host.module;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.button.DisplayButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.util.TimeUtil;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.menu.host.module.roles.EditRolesCamp;
import fr.rhodless.uhc.menu.host.module.timer.ModuleTimersMenu;
import fr.rhodless.uhc.menu.host.module.timer.RolesTimerMenu;
import fr.rhodless.uhc.module.Module;
import fr.rhodless.uhc.module.camp.Camp;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
public class ModuleMenu extends GlassMenu {
    private final Menu oldMenu;

    @Override
    public int getGlassColor() {
        return 10;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(3, new EventsButton());
        buttons.put(4, new TimersButton());
        buttons.put(5, new DisplayButton(new ItemBuilder(Heads.SOON.toItemStack()).setName("§8§lProchainement").setLore(
                "§fCette fonctionnalité n'est toujours pas",
                "§fdisponible, mais elle le sera bientôt."
        ).toItemStack()));

        buttons.put(18, new RolesTimerButton());
        buttons.put(26, new HiddenCompositionButton());

        buttons.put(21, new ViewCampButton(new ModuleMenu(oldMenu), GameAPI.getModuleHandler().getCurrentModule().getHeroesCamp()));
        buttons.put(22, new ViewOtherCampsButton());
        buttons.put(23, new ViewCampButton(new ModuleMenu(oldMenu), GameAPI.getModuleHandler().getCurrentModule().getVillainsCamp()));
        buttons.put(31, new ViewCampButton(new ModuleMenu(oldMenu), GameAPI.getModuleHandler().getCurrentModule().getOtherCamp()));

        if (oldMenu != null) {
            buttons.put(40, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player player) {
        return "Module " + GameAPI.getModuleHandler().getCurrentModule().getName();
    }

    private class TimersButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.WATCH).setName("§e§lTimers").setLore(
                    "§fPermet de §aconfigurer §ftous les timers",
                    "§fdu §emodule§f.",
                    "",
                    "§8▎ §fNombre de timers : §a" + GameAPI.getModuleHandler().getTimers().size(),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ModuleTimersMenu(new ModuleMenu(oldMenu)));
        }
    }

    private class EventsButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BOOK).setName("§e§lEvents").setLore(
                    "§fPermet de §aconfigurer §ftous les events",
                    "§fdu §emodule§f.",
                    "",
                    "§8▎ §fNombre d'events : §a" + GameAPI.getModuleHandler().getEvents().size(),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ModuleEventsMenu(new ModuleMenu(oldMenu)));
        }
    }

    public static ItemBuilder getRolesTimerItem() {
        return new ItemBuilder(Material.COMPASS).setName("§e§lAnnonce des Rôles").setLore(
                "§fPermet de §aconfigurer §fle timer de",
                "§fl'annonce des §erôles§f.",
                "",
                "§8▎ §fRôles : §a" + TimeUtil.niceTime(GameAPI.getGameHandler().getGameConfiguration().getTimers().getRolesTimer()),
                "",
                CC.CLICK_ME
        );
    }

    private class RolesTimerButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getRolesTimerItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new RolesTimerMenu(new ModuleMenu(oldMenu)));
        }
    }

    private static class HiddenCompositionButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.EYE_OF_ENDER).setName("§e§lComposition cachée").setLore(
                    "§fPermet de §adéfinir §fsi la composition",
                    "§fsera visible par tous.",
                    "",
                    "§8▎ §fComposition: " + (GameAPI.getGameHandler().getGameConfiguration().isHiddenComposition() ? "§cCachée" : "§aVisible"),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameAPI.getGameHandler().getGameConfiguration().setHiddenComposition(!GameAPI.getGameHandler().getGameConfiguration().isHiddenComposition());
        }
    }

    @RequiredArgsConstructor
    public static class ViewCampButton extends Button {
        private final Menu oldMenu;
        private final Camp camp;

        @Override
        public ItemStack getItem(Player p0) {
            int count = (int) GameAPI.getModuleHandler().getCurrentModule().getRoles().stream()
                    .filter(role -> role.getCamp().equals(camp))
                    .count();
            int enabledCount = (int) GameAPI.getModuleHandler().getCurrentModule().getRoles().stream()
                    .filter(role -> role.getCamp().equals(camp))
                    .filter(GameAPI.getGameHandler().getGameConfiguration().getEnabledRoles()::contains)
                    .count();
            int allCount = GameAPI.getGameHandler().getGameConfiguration().getEnabledRoles().size();
            return new ItemBuilder(camp.getDisplay()).setName(camp.getColor() + camp.getName()).setLore(
                    "§fPermet de configurer tous les §arôles§f",
                    "§fdu camp.",
                    "",
                    "§8▎ §fNombre de rôles : §a" + count,
                    "§8▎ §fRôles activés : §a" + enabledCount,
                    "§8▎ §fTous les rôles : §a" + allCount,
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new EditRolesCamp(camp, oldMenu));
        }
    }

    private class ViewOtherCampsButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.NETHER_STAR).setName("§e§lAutres Camps").setLore(
                    "§fPermet de configurer tous les §arôles§f",
                    "§fdes autres camps.",
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            List<Camp> otherCamps = new ArrayList<>();
            Module module = GameAPI.getModuleHandler().getCurrentModule();
            for (Camp camp : module.getCamps()) {
                if (camp.equals(module.getVillainsCamp()) || camp.equals(module.getHeroesCamp()) || camp.equals(module.getOtherCamp())) {
                    continue;
                }

                otherCamps.add(camp);
            }
            BukkitAPI.getMenuHandler().openMenu(player, new EditRolesCamp(otherCamps, new ModuleMenu(oldMenu)));
        }
    }
}
