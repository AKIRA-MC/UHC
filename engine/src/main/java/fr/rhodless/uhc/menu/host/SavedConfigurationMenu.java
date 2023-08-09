package fr.rhodless.uhc.menu.host;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.shared.util.TimeUtil;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.config.GameConfiguration;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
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
public class SavedConfigurationMenu extends PaginatedMenu {
    private final Menu oldMenu;

    @Override
    public String getPrePaginatedTitle(Player p0) {
        return "Configurations";
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(18, new SaveConfigurationButton());

        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (GameConfiguration savedConfiguration : GameAPI.getSavedConfigurationHandler().getSavedConfigurations()) {
            buttons.put(buttons.size(), new SavedConfigurationButton(savedConfiguration));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private static class SavedConfigurationButton extends Button {
        private final GameConfiguration savedConfiguration;

        @Override
        public ItemStack getItem(Player p0) {
            List<String> lore = Arrays.asList(
                    "",
                    "§8Configuration :",
                    "§8▎ §fSlots : §a" + savedConfiguration.getSlots(),
                    "§8▎ §fBordure : §a" + TimeUtil.niceTimeOM(savedConfiguration.getTimers().getBorderTimer()) + " §8(§f±" + savedConfiguration.getBorder().getInitialBorder() + " §8)",
                    "§8▎ §fPvP : §a" + TimeUtil.niceTimeOM(savedConfiguration.getTimers().getPvPTimer()),
                    "§8▎ §fCycle : §a" + TimeUtil.niceTimeOM(savedConfiguration.getTimers().getCycleTimer()),
                    "",
                    "§8Enchantements :",
                    "§8▎ §fPower : §a" + savedConfiguration.getEnchantments().getPowerLimit(),
                    "§8▎ §fSharpness Fer : §a" + savedConfiguration.getEnchantments().getIronSharpnessLimit(),
                    "§8▎ §fSharpness Diamant : §a" + savedConfiguration.getEnchantments().getDiamondSharpnessLimit(),
                    "§8▎ §fProtection Fer : §a" + savedConfiguration.getEnchantments().getIronProtectionLimit(),
                    "§8▎ §fProtection Diamant : §a" + savedConfiguration.getEnchantments().getDiamondProtectionLimit(),
                    "",
                    "§6§l» §eCliquez-ici pour charger",
                    "§6§l» §eTouche drop pour supprimer"
            );

            return new ItemBuilder(Heads.CHEST_MINECART.toItemStack()).setName("§e§l" + savedConfiguration.getName()).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (clickType == ClickType.DROP) {
                GameAPI.getSavedConfigurationHandler().deleteConfiguration(savedConfiguration);
            } else {
                GameAPI.getSavedConfigurationHandler().loadConfiguration(savedConfiguration);
                player.sendMessage(CC.prefix("§fConfiguration chargée avec §asuccès§f."));
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private static class SaveConfigurationButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Heads.VALIDATE.toItemStack()).setName("§e§lSauvegarder").setLore(Arrays.asList(
                    "§fPermet de §asauvegarder §fla configuration",
                    "§fde la partie.",
                    "",
                    "§6§l» §eCliquez-ici pour sauvegarder"
            )).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (GameAPI.getSavedConfigurationHandler().exists(GameAPI.getGameHandler().getGameConfiguration())) {
                player.sendMessage(CC.error("Il semblerait que la configuration existe déjà."));
                return;
            }

            GameAPI.getSavedConfigurationHandler().saveConfiguration(GameAPI.getGameHandler().getGameConfiguration());
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
