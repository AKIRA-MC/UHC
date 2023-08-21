package fr.rhodless.uhc.menu.host.saved.list;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.Menu;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.item.Heads;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.menu.host.saved.SavedModifyConfigurationMenu;
import fr.rhodless.uhc.saves.SavedConfiguration;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class SavedChooseIconMenu extends PaginatedMenu {

    private final SavedConfiguration savedConfiguration;
    private final Menu oldMenu;

    private static final List<Material> COMPATIBLE_MATERIALS = Arrays.asList(
            Material.DIAMOND_ORE, Material.GOLD_ORE, Material.IRON_ORE, Material.COAL_ORE, Material.LAPIS_ORE, Material.REDSTONE_ORE, Material.EMERALD_ORE,
            Material.DIAMOND_BLOCK, Material.GOLD_BLOCK, Material.IRON_BLOCK, Material.COAL_BLOCK, Material.LAPIS_BLOCK, Material.REDSTONE_BLOCK, Material.EMERALD_BLOCK,
            Material.DIAMOND, Material.GOLD_INGOT, Material.IRON_INGOT, Material.COAL, Material.INK_SACK, Material.REDSTONE, Material.EMERALD,
            Material.DIAMOND_SWORD, Material.GOLD_SWORD, Material.IRON_SWORD, Material.STONE_SWORD, Material.WOOD_SWORD,
            Material.DIAMOND_PICKAXE, Material.GOLD_PICKAXE, Material.IRON_PICKAXE, Material.STONE_PICKAXE, Material.WOOD_PICKAXE,
            Material.DIAMOND_AXE, Material.GOLD_AXE, Material.IRON_AXE, Material.STONE_AXE, Material.WOOD_AXE,
            Material.DIAMOND_SPADE, Material.GOLD_SPADE, Material.IRON_SPADE, Material.STONE_SPADE, Material.WOOD_SPADE,
            Material.DIAMOND_HOE, Material.GOLD_HOE, Material.IRON_HOE, Material.STONE_HOE, Material.WOOD_HOE
            );

    @Override
    public String getPrePaginatedTitle(Player player) {
        return savedConfiguration.getName();
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {

        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new DefaultIconButton(savedConfiguration, oldMenu));

        return buttons;
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {

        Map<Integer, Button> buttons = new HashMap<>();

        for (Material material : COMPATIBLE_MATERIALS) {
            buttons.put(buttons.size(), new SavedChooseIconButton(savedConfiguration, oldMenu, material));
        }

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    @RequiredArgsConstructor
    private static class DefaultIconButton extends Button {

        private final SavedConfiguration savedConfiguration;
        private final Menu oldMenu;

        @Override
        public ItemStack getItem(Player player) {

            ItemBuilder builder = new ItemBuilder(Heads.CHEST_MINECART.toItemStack());
            builder.setName("§eIcône par défaut");
            builder.setLore("§fCliquez pour choisir cette icône.");

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            savedConfiguration.setIcon(Material.AIR);
            BukkitAPI.getMenuHandler().openMenu(player, new SavedModifyConfigurationMenu(savedConfiguration, oldMenu));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }

    @RequiredArgsConstructor
    private static class SavedChooseIconButton extends Button {

        private final SavedConfiguration savedConfiguration;
        private final Menu oldMenu;
        private final Material material;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(material);

            String formatName = material.name().replaceAll("_", " ");
            builder.setName("§e" + formatName);
            builder.setLore("§fCliquez pour choisir cette icône.");

            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarSlot) {
            savedConfiguration.setIcon(material);
            BukkitAPI.getMenuHandler().openMenu(player, new SavedModifyConfigurationMenu(savedConfiguration, oldMenu));
        }

        @Override
        public boolean shouldUpdate(Player player, ClickType clickType) {
            return true;
        }
    }
}
