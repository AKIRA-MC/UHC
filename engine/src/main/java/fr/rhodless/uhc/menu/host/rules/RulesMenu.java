package fr.rhodless.uhc.menu.host.rules;

import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.button.BackButton;
import fr.rhodless.bukkit.menu.defaults.GlassMenu;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.game.config.list.EngineConfigurationRules;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Field;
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
public class RulesMenu extends GlassMenu {
    public final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return "Règles";
    }

    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(11, new CustomButton(Material.DIAMOND_HELMET, "Casque en Diamant", "diamondHelmet"));
        buttons.put(12, new CustomButton(Material.DIAMOND_CHESTPLATE, "Plastron en Diamant", "diamondChestplate"));
        buttons.put(13, new CustomButton(Material.DIAMOND_LEGGINGS, "Pantalon en Diamant", "diamondLeggings"));
        buttons.put(14, new CustomButton(Material.DIAMOND_BOOTS, "Bottes en Diamant", "diamondBoots"));

        buttons.put(15, new CustomButton(Material.DIAMOND_SWORD, "Knockback", "knockback"));
        buttons.put(20, new CustomButton(Material.BOW, "Punch", "punch"));
        buttons.put(21, new CustomButton(Material.FISHING_ROD, "Canne à pêche", "fishingRod"));
        buttons.put(22, new CustomButton(Material.LAVA_BUCKET, "Seau de Lave", "lavaBucket"));

        buttons.put(23, new CustomButton(Material.GRASS, "Dig Down", "digDown"));
        buttons.put(24, new CustomButton(Material.LADDER, "Tower", "towers"));
        buttons.put(29, new CustomButton(Material.ENDER_PEARL, "Ender Pearl", "enderPearl"));

        buttons.put(30, new CustomButton(Material.SADDLE, "Cheveaux", "horses"));
        buttons.put(31, new CustomButton(Material.FLINT_AND_STEEL, "Briquets", "flintAndSteel"));

        if (oldMenu != null) {
            buttons.put(49, new BackButton(oldMenu));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    public static class CustomButton extends Button {
        private final Material material;
        private final String name;
        private final String method;

        @Override
        @SneakyThrows
        public ItemStack getItem(Player player) {
            Field field = EngineConfigurationRules.class.getDeclaredField(this.method);
            field.setAccessible(true);
            boolean b = field.getBoolean(GameEngine.getInstance().getGameHandler().getGameConfiguration().getRules());

            return new ItemBuilder(material).setAmount(b ? 1 : 0).setName("§e§l" + name + " §8(" + (b ? "§aActivé" : "§cDésactivé") + "§8)").toItemStack();
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }

        @Override
        @SneakyThrows
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            Field field = EngineConfigurationRules.class.getDeclaredField(this.method);
            field.setAccessible(true);
            Object object = GameEngine.getInstance().getGameHandler().getGameConfiguration().getRules();
            boolean b = field.getBoolean(object);

            field.setBoolean(object, !b);
        }
    }

}
