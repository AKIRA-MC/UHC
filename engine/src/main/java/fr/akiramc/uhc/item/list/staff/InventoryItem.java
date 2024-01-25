package fr.akiramc.uhc.item.list.staff;

import fr.akiramc.uhc.item.Item;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
public class InventoryItem extends Item {
    private final ItemStack itemStack = format(Material.CHEST, "Inventaire", ChatColor.GOLD, false);

    public InventoryItem() {
        super(4, false, "insvee <player>", false, true);
    }
}
