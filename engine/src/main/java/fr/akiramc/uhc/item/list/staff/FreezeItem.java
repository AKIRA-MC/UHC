package fr.akiramc.uhc.item.list.staff;

import fr.akiramc.uhc.item.Item;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
public class FreezeItem extends Item {
    private final ItemStack itemStack = format(Material.PACKED_ICE, "Freeze", ChatColor.AQUA, false);

    public FreezeItem() {
        super(4, false, "freeze <player>", false, true);
    }
}
