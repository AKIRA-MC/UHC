package fr.akiramc.uhc.item.list.staff;

import fr.akiramc.uhc.item.Item;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
public class TopLuckItem extends Item {
    private final ItemStack itemStack = format(Material.GOLD_INGOT, "Top Luck", ChatColor.YELLOW, false);

    public TopLuckItem() {
        super(8, false, "topluck", false, true);
    }
}
