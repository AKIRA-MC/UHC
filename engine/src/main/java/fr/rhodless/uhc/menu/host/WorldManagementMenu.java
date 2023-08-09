package fr.rhodless.uhc.menu.host;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.menu.host.rates.list.ExperienceRateMenu;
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
public class WorldManagementMenu extends GlassMenu {
    private final Menu oldMenu;

    @Override
    public int getGlassColor() {
        return 8;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(13, new RateChangeButton());
        buttons.put(21, new CleanCenterButton());
        buttons.put(22, new TeleportToWorldButton());
        buttons.put(23, new StartGenerationButton());

        if (oldMenu != null) {
            buttons.put(40, new BackButton(oldMenu));
        }

        return buttons;
    }

    @Override
    public String getTitle(Player paramPlayer) {
        return "Configuration du monde";
    }

    private static class TeleportToWorldButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.COMPASS).setName("§e§lSe téléporter").setLore(
                    "§fPermet de se §ateleporter §fau monde.",
                    "",
                    "§6§l» §eCliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameAPI.getWorldHandler().teleportToWorld(player);
        }
    }

    private static class StartGenerationButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Heads.VALIDATE.toItemStack()).setName("§e§lGénérer le monde").setLore(
                    "§fPermet de §agénérer §fle monde.",
                    "",
                    "§8» " + (GameAPI.getWorldHandler().getCurrentStatus() == WorldConfigurationStatus.NOT_GENERATED ? "§e" : "§c§m") +
                            "Cliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameAPI.getWorldHandler().generateWorld(player);
        }
    }

    private static class CleanCenterButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.NETHER_STAR).setName("§e§lNettoyer le Centre").setLore(
                    "§fPermet de §anettoyer §fle centre du monde en",
                    "§fsupprimant les §erivieres§f et les §elacs§f.",
                    "",
                    "§6§l» " + (GameAPI.getWorldHandler().getCurrentStatus() == WorldConfigurationStatus.GENERATED ? "§e" : "§c§m") + "Cliquez-ici pour y accéder"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameAPI.getWorldHandler().cleanCenter(player);
        }
    }

    private class RateChangeButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return getRateItem().toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            BukkitAPI.getMenuHandler().openMenu(player, new ExperienceRateMenu(WorldManagementMenu.this));
        }
    }

    public static ItemBuilder getRateItem() {
        return new ItemBuilder(Material.APPLE).setName("§c§LBoost d'XP").setLore(
                "§fPermet de §aconfigurer §fle taux",
                "§fd'XP.",
                "",
                "§8▎ §fTaux actuel : §a" + (GameAPI.getGameHandler().getGameConfiguration().getRates().getExperienceRate() - 100) + "%",
                "",
                CC.CLICK_ME
        );
    }
}
