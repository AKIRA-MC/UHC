package fr.akiramc.uhc.game.configuration.menu.enchant;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.button.DisplayButton;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.utils.GlobalUtils;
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

@RequiredArgsConstructor
public class EnchantmentMenu extends PaginatedMenu {
    private final GameEngine gameEngine;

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
    public class EnchantmentButton extends Button {
        private final Enchantment enchantment;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();
            if (player.getItemInHand().containsEnchantment(enchantment)) {
                lore.add(" ");
                lore.add(" §a▪ §fLevel: §a" + player.getItemInHand().getEnchantmentLevel(enchantment));
            }
            lore.add(" ");
            lore.add("§6§l» §eClic-gauche: §fAugmenter");
            lore.add("§6§l» §eClic-droit: §fDiminuer");
            lore.add("§6§l» §eTouche-drop: §cReset");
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
                    player.sendMessage(CC.prefix("§cTu as atteint le niveau maximum pour cet enchantement.", CC.UHC_PREFIX));
                    return;
                }

                itemInHand.removeEnchantment(enchantment);
                itemInHand.addUnsafeEnchantment(enchantment, old + 1);
            } else if (clickType == ClickType.RIGHT) {
                if (!itemInHand.containsEnchantment(enchantment))
                    return;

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

    private class UnbreakableButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            boolean unbreakable;
            if (player.getItemInHand().hasItemMeta()) {
                unbreakable = player.getItemInHand().getItemMeta().spigot().isUnbreakable();
            } else {
                unbreakable = false;
            }
            return new ItemBuilder(Material.DIAMOND_AXE).setName("§6§lUnbreakable").setLore(
                    "§7Permet de mettre l'item",
                    "§7unbreakable (incassable)",
                    "",
                    " §6▪ §fUnbreakable: " + (unbreakable ? "§aActivé" : "§cDésactivé"),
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
