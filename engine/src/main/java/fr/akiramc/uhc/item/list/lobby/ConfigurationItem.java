package fr.akiramc.uhc.item.list.lobby;

import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;


public class ConfigurationItem extends Item {
    private final ItemStack itemStack = format(Material.REDSTONE_COMPARATOR, "Configuration", ChatColor.LIGHT_PURPLE, true);

    public ConfigurationItem() {
        super(1, true, "h config", false, false);
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }
}
