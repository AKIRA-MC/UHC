package fr.rhodless.uhc.menu.player;

import fr.rhodless.bukkit.BukkitAPI;
import fr.rhodless.bukkit.menu.Button;
import fr.rhodless.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.item.ItemBuilder;
import fr.rhodless.uhc.module.power.defaults.ItemPower;
import fr.rhodless.uhc.module.role.Role;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class ViewClaimMenu extends PaginatedMenu {
    private final Role role;

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Items à claim";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        for (ItemPower notReceivedPower : role.getNotReceivedPowerItems()) {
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
                    "§fVous n'aviez pas assez de §aplace §fdans",
                    "§fvotre inventaire lors de l'annonce des",
                    "§erôles§f.",
                    " ",
                    "§6§l» §eCliquez-ici pour récupérer l'item"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, int slot, ClickType clickType, int hotbarButton) {
            if (role.hasEnoughSpace(itemPower.getItemStack())) {
                player.getInventory().addItem(itemPower.getItemStack());
                role.getNotReceivedPowerItems().remove(itemPower);

                if (role.getNotReceivedPowerItems().isEmpty()) {
                    player.closeInventory();
                } else {
                    BukkitAPI.getMenuHandler().openMenu(player, new ViewClaimMenu(role));
                }
            } else {
                player.sendMessage(CC.error("Vous n'avez pas assez de place dans votre inventaire."));
                Button.playFail(player);
            }
        }
    }
}
