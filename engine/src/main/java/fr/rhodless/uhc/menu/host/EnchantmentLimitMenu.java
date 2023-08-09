package fr.rhodless.uhc.menu.host;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.config.GameConfiguration;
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
public class EnchantmentLimitMenu extends GlassMenu {
    private final Menu oldMenu;

    @Override
    public String getTitle(Player p0) {
        return "Enchantement Limit";
    }

    @Override
    public int getGlassColor() {
        return 2;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player p0) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(11, new PowerLimitButton());
        buttons.put(12, new IronProtectionLimit());
        buttons.put(13, new DiamondProtectionLimit());
        buttons.put(14, new IronSharpnessLimit());
        buttons.put(15, new DiamondSharpnessLimit());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    private static class PowerLimitButton extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.BOW).setName("§e§lPower")
                    .setAmount(GameAPI.getGameHandler().getGameConfiguration().getEnchantments().getPowerLimit()).setLore(
                            "§fPermet de définir la §alimite §fde",
                            "§fl'enchantement §apower§f.",
                            "",
                            "§8▎ §fLimite : §a" + GameAPI.getGameHandler().getGameConfiguration().getEnchantments().getPowerLimit(),
                            "",
                            CC.CLICK_ME
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = GameAPI.getGameHandler().getGameConfiguration();

            if (gameConfiguration.getEnchantments().getPowerLimit() >= 5) {
                gameConfiguration.getEnchantments().setPowerLimit(1);
            } else {
                gameConfiguration.getEnchantments().setPowerLimit(gameConfiguration.getEnchantments().getPowerLimit() + 1);
            }
        }
    }

    private static class IronProtectionLimit extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.IRON_CHESTPLATE).setName("§e§lIron Protection")
                    .setAmount(GameAPI.getGameHandler().getGameConfiguration().getEnchantments().getIronProtectionLimit()).setLore(
                            "§fPermet de définir la §alimite §fde",
                            "§fl'enchantement §aprotection §fsur le",
                            "§ffer.",
                            "",
                            "§8▎ §fLimite : §a" + GameAPI.getGameHandler().getGameConfiguration().getEnchantments().getIronProtectionLimit(),
                            "",
                            CC.CLICK_ME
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = GameAPI.getGameHandler().getGameConfiguration();

            if (gameConfiguration.getEnchantments().getIronProtectionLimit() >= 4) {
                gameConfiguration.getEnchantments().setIronProtectionLimit(1);
            } else {
                gameConfiguration.getEnchantments().setIronProtectionLimit(gameConfiguration.getEnchantments().getIronProtectionLimit() + 1);
            }
        }
    }

    private static class DiamondProtectionLimit extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.DIAMOND_CHESTPLATE).setName("§e§lDiamond Protection")
                    .setAmount(GameAPI.getGameHandler().getGameConfiguration().getEnchantments().getDiamondProtectionLimit()).setLore(
                            "§fPermet de définir la §alimite §fde",
                            "§fl'enchantement §aprotection §fsur le",
                            "§fdiamant.",
                            "",
                            "§8▎ §fLimite : §a" + GameAPI.getGameHandler().getGameConfiguration().getEnchantments().getDiamondProtectionLimit(),
                            "",
                            CC.CLICK_ME
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = GameAPI.getGameHandler().getGameConfiguration();

            if (gameConfiguration.getEnchantments().getDiamondProtectionLimit() >= 4) {
                gameConfiguration.getEnchantments().setDiamondProtectionLimit(1);
            } else {
                gameConfiguration.getEnchantments().setDiamondProtectionLimit(gameConfiguration.getEnchantments().getDiamondProtectionLimit() + 1);
            }
        }
    }

    private static class IronSharpnessLimit extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.IRON_SWORD).setName("§e§lIron Sharpness")
                    .setAmount(GameAPI.getGameHandler().getGameConfiguration().getEnchantments().getIronSharpnessLimit()).setLore(
                            "§fPermet de définir la §alimite §fde",
                            "§fl'enchantement §asharpness §fsur le",
                            "§ffer.",
                            "",
                            "§8▎ §fLimite : §a" + GameAPI.getGameHandler().getGameConfiguration().getEnchantments().getIronSharpnessLimit(),
                            "",
                            CC.CLICK_ME
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = GameAPI.getGameHandler().getGameConfiguration();

            if (gameConfiguration.getEnchantments().getIronSharpnessLimit() >= 5) {
                gameConfiguration.getEnchantments().setIronSharpnessLimit(1);
            } else {
                gameConfiguration.getEnchantments().setIronSharpnessLimit(gameConfiguration.getEnchantments().getIronSharpnessLimit() + 1);
            }
        }
    }

    private static class DiamondSharpnessLimit extends Button {
        @Override
        public ItemStack getItem(Player p0) {
            return new ItemBuilder(Material.DIAMOND_SWORD).setName("§e§lDiamond Sharpness")
                    .setAmount(GameAPI.getGameHandler().getGameConfiguration().getEnchantments().getDiamondSharpnessLimit()).setLore(
                            "§fPermet de définir la §alimite §fde",
                            "§fl'enchantement §asharpness §fsur le",
                            "§fdiamant.",
                            "",
                            "§8▎ §fLimite : §a" + GameAPI.getGameHandler().getGameConfiguration().getEnchantments().getDiamondSharpnessLimit(),
                            "",
                            CC.CLICK_ME
                    ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            GameConfiguration gameConfiguration = GameAPI.getGameHandler().getGameConfiguration();

            if (gameConfiguration.getEnchantments().getDiamondSharpnessLimit() >= 5) {
                gameConfiguration.getEnchantments().setDiamondSharpnessLimit(1);
            } else {
                gameConfiguration.getEnchantments().setDiamondSharpnessLimit(gameConfiguration.getEnchantments().getDiamondSharpnessLimit() + 1);
            }
        }
    }
}
