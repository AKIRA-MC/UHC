package fr.akiramc.uhc.item.list.staff;

import fr.akiramc.uhc.item.Item;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
public class LogItem extends Item {
    private final ItemStack itemStack = format(Material.BOOK, "Logs", ChatColor.RED, true);

    public LogItem() {
        super(7, false, "logs <player>", false, true);
    }
}
