package fr.rhodless.uhc.menu.host.enchant;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.button.DisplayButton;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.utils.GlobalUtils;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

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
public class EnchantmentMenu extends PaginatedMenu {

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Enchant";
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new DisplayButton(player.getItemInHand()));
        buttons.put(18, new UnbreakableButton());

        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (Enchantment enchantment : Enchantment.values()) {
            if (enchantment.canEnchantItem(player.getItemInHand()))
                buttons.put(buttons.size(), new EnchantmentButton(enchantment));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    public static class EnchantmentButton extends Button {
        private final Enchantment enchantment;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            if (player.getItemInHand().containsEnchantment(enchantment)) {
                lore.add(" ");
                lore.add("§8▎ §fLevel : §a" + player.getItemInHand().getEnchantmentLevel(enchantment));
            }
            lore.add(" ");
            lore.add("§6§l» §eClic-gauche pour augmenter");
            lore.add("§6§l» §eClic-droit pour diminuer");
            lore.add("§6§l» §eTouche Drop pour reset");
            return new ItemBuilder(Material.ENCHANTED_BOOK).setName("§e§l" + GlobalUtils.fromEnchant(enchantment)).setLore(lore).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            ItemStack itemInHand = player.getItemInHand();

            if (clickType == ClickType.DROP) {
                itemInHand.removeEnchantment(enchantment);
                return;
            }
            if (clickType == ClickType.LEFT) {
                if (!itemInHand.containsEnchantment(enchantment)) {
                    itemInHand.addUnsafeEnchantment(enchantment, 1);
                    return;
                }

                int old = itemInHand.getEnchantmentLevel(enchantment);
                if (old >= enchantment.getMaxLevel()) {
                    playFail(player);
                    player.sendMessage(CC.error("Vous avez atteint l'enchantement maximum"));
                    return;
                }

                itemInHand.removeEnchantment(enchantment);
                itemInHand.addUnsafeEnchantment(enchantment, old + 1);
            } else if (clickType == ClickType.RIGHT) {
                if (!itemInHand.containsEnchantment(enchantment)) return;

                if (itemInHand.getEnchantmentLevel(enchantment) == 1) {
                    itemInHand.removeEnchantment(enchantment);
                    return;
                }

                int old = itemInHand.getEnchantmentLevel(enchantment);
                itemInHand.removeEnchantment(enchantment);
                itemInHand.addUnsafeEnchantment(enchantment, old - 1);
            }
        }


        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    private static class UnbreakableButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean unbreakable;
            if (player.getItemInHand().hasItemMeta()) {
                unbreakable = player.getItemInHand().getItemMeta().spigot().isUnbreakable();
            } else {
                unbreakable = false;
            }
            return new ItemBuilder(Material.DIAMOND_AXE).setName("§e§lUnbreakable").setLore(
                    "§fPermet de mettre l'item unbreakable",
                    "§f(incassable)",
                    "",
                    "§8▎ §fUnbreakable: " + (unbreakable ? "§aActivé" : "§cDésactivé"),
                    "",
                    CC.CLICK_ME
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            ItemStack itemInHand = player.getItemInHand();

            if (itemInHand.hasItemMeta()) {
                ItemStack itemStack = new ItemBuilder(itemInHand).toItemStack();
                ItemMeta meta = itemStack.getItemMeta();
                meta.spigot().setUnbreakable(!itemInHand.getItemMeta().spigot().isUnbreakable());
                itemStack.setItemMeta(meta);
                player.setItemInHand(itemStack);
            } else {
                ItemStack is = new ItemBuilder(itemInHand).toItemStack();
                ItemMeta meta = is.getItemMeta();
                meta.spigot().setUnbreakable(true);
                is.setItemMeta(meta);
                player.setItemInHand(is);
            }
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

}
