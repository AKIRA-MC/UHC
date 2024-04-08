package fr.akiramc.uhc.game.configuration.menu.rules;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.list.EngineConfigurationRules;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class RulesMenu extends GlassMenu {
    private final GameEngine gameEngine;
    public final Menu oldMenu;

    @Override
    public String getTitle(Player player) {
        return "Règles";
    }

    @Override
    public int getGlassColor() {
        return 14;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(11, new CustomButton(Material.DIAMOND_HELMET, "Casque", "diamondHelmet"));
        buttons.put(12, new CustomButton(Material.DIAMOND_CHESTPLATE, "Plastron", "diamondChestplate"));
        buttons.put(13, new CustomButton(Material.DIAMOND_LEGGINGS, "Pantalon", "diamondLeggings"));
        buttons.put(14, new CustomButton(Material.DIAMOND_BOOTS, "Bottes", "diamondBoots"));

        buttons.put(15, new CustomButton(Material.STICK, "Knockback", "knockback"));
        buttons.put(20, new CustomButton(Material.BOW, "Punch", "punch"));
        buttons.put(21, new CustomButton(Material.FISHING_ROD, "Rod", "fishingRod"));
        buttons.put(22, new CustomButton(Material.LAVA_BUCKET, "Lave", "lavaBucket"));

        buttons.put(23, new CustomButton(Material.GRASS, "Dig Down", "digDown"));
        buttons.put(24, new CustomButton(Material.LADDER, "Tower", "towers"));
        buttons.put(29, new CustomButton(Material.ENDER_PEARL, "Pearl", "enderPearl"));

        buttons.put(30, new CustomButton(Material.SADDLE, "Cheveaux", "horses"));
        buttons.put(31, new CustomButton(Material.FLINT_AND_STEEL, "Briquets", "flintAndSteel"));

        if (oldMenu != null) {
            buttons.put(40, new BackButton(oldMenu));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    public class CustomButton extends Button {
        private final Material material;
        private final String name;
        private final String method;

        @Override
        @SneakyThrows
        public ItemStack getItem(Player player) {
            Field field = EngineConfigurationRules.class.getDeclaredField(this.method);
            field.setAccessible(true);
            boolean b = field.getBoolean(gameEngine.getGameHandler().getGameConfiguration().getRules());

            ItemBuilder itemBuilder = new ItemBuilder(material).setAmount(b ? 1 : 0)
                    .setName("§6§l" + name + " §8[" + (b ? "§a✔" : "§c✗") + "§8]");
            if (b) {
                itemBuilder.addEnchant(Enchantment.DURABILITY, 1);
            }

            return itemBuilder.hideItemFlags().toItemStack();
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
            Object object = gameEngine.getGameHandler().getGameConfiguration().getRules();
            boolean b = field.getBoolean(object);

            field.setBoolean(object, !b);
        }
    }

}
