package fr.akiramc.uhc.profile.menu;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.module.role.Role;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class ViewClaimMenu extends PaginatedMenu {
    private final GameEngine gameEngine;
    private final Role role;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Items à claim";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<ItemPower> powers = role.getPowers().stream()
                .filter(power -> power instanceof ItemPower)
                .map(power -> (ItemPower) power)
                .filter(itemPower -> !itemPower.isGiven())
                .toList();
        for (ItemPower notReceivedPower : powers) {
            buttons.put(buttons.size(), new ClaimButton(notReceivedPower));
        }

        return buttons;
    }

    @RequiredArgsConstructor
    private class ClaimButton extends Button {
        private final ItemPower itemPower;

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(itemPower.getItemStack()).setLore(
                    "§7Vous n'aviez pas assez de §aplace",
                    "§7dans votre inventaire lors de",
                    "§7l'annonce des §6rôles§f.",
                    " ",
                    "§f§l» §eCliquez-ici pour récupérer l'item"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (role.canFitInventory(player, itemPower.getItemStack())) {
                player.getInventory().addItem(itemPower.getItemStack());
                itemPower.setGiven(true);

                BukkitAPI.getMenuHandler().openMenu(player, new ViewClaimMenu(gameEngine, role));
            } else {
                player.sendMessage(CC.prefix("§cTu n'a pas assez de place dans ton inventaire pour récupérer cet item.", CC.GAME_PREFIX));
                Button.playFail(player);
            }
        }
    }
}
