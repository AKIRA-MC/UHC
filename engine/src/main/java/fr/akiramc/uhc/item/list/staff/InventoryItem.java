package fr.akiramc.uhc.item.list.staff;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.player.menu.staff.ViewInventoryMenu;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.Item;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Getter
public class InventoryItem extends Item {
    private final GameEngine gameEngine;

    private final ItemStack itemStack = format(Material.CHEST, "Inventaire", ChatColor.GOLD, false);

    public InventoryItem(GameEngine gameEngine) {
        super(2, false, false, true);
        this.gameEngine = gameEngine;
    }

    @Override
    public void clicked(Player player, Player target) {
        if (target != null) {
            BukkitAPI.getMenuHandler().openMenu(player, new ViewInventoryMenu(target));
        }
    }
}
