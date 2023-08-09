package fr.rhodless.uhc.menu.host.limit;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.menu.host.limit.list.DiamondOreLimitMenu;
import fr.rhodless.uhc.menu.host.limit.list.GoldOreLimitMenu;
import fr.rhodless.uhc.menu.host.limit.list.IronOreLimitMenu;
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
public class OreLimitMenu extends GlassMenu {
    private final Menu oldMenu;

    @Override
    public int getGlassColor() {
        return 3;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(12, new Button() {
            @Override
            public ItemStack getItem(Player p0) {
                return getDiamondItem().toItemStack();
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
                BukkitAPI.getMenuHandler().openMenu(player, new DiamondOreLimitMenu(new OreLimitMenu(oldMenu)));
            }
        });
        buttons.put(13, new Button() {
            @Override
            public ItemStack getItem(Player p0) {
                return getGoldItem().toItemStack();
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
                BukkitAPI.getMenuHandler().openMenu(player, new GoldOreLimitMenu(new OreLimitMenu(oldMenu)));
            }
        });
        buttons.put(14, new Button() {
            @Override
            public ItemStack getItem(Player p0) {
                return getIronItem().toItemStack();
            }

            @Override
            public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
                BukkitAPI.getMenuHandler().openMenu(player, new IronOreLimitMenu(new OreLimitMenu(oldMenu)));
            }
        });

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    public static ItemBuilder getDiamondItem() {
        return new ItemBuilder(Material.DIAMOND_ORE).setAmount(GameAPI.getGameHandler().getGameConfiguration().getLimits().getDiamondLimit())
                .setName("§e§lDiamant").setLore(
                        "§fPermet de définir la §alimite§f des",
                        "§fdiamants.",
                        "",
                        "§8▎ §fLimite : §a" + GameAPI.getGameHandler().getGameConfiguration().getLimits().getDiamondLimit(),
                        "",
                        CC.CLICK_ME
                );
    }

    public static ItemBuilder getGoldItem() {
        return new ItemBuilder(Material.GOLD_ORE).setAmount(GameAPI.getGameHandler().getGameConfiguration().getLimits().getGoldLimit())
                .setName("§e§lOr").setLore(
                        "§fPermet de définir la §alimite§f d'Or.",
                        "",
                        "§8▎ §fLimite : §a" + GameAPI.getGameHandler().getGameConfiguration().getLimits().getGoldLimit(),
                        "",
                        CC.CLICK_ME
                );
    }

    public static ItemBuilder getIronItem() {
        return new ItemBuilder(Material.IRON_ORE).setAmount(GameAPI.getGameHandler().getGameConfiguration().getLimits().getIronLimit())
                .setName("§8§lFer").setLore(
                        "§fPermet de définir la §alimite§f de",
                        "§ffer.",
                        "",
                        "§8▎ §fLimite : §a" + GameAPI.getGameHandler().getGameConfiguration().getLimits().getIronLimit(),
                        "",
                        CC.CLICK_ME
                );
    }

    @Override
    public String getTitle(Player paramPlayer) {
        return "Limite des minerais";
    }
}
