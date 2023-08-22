package fr.akiramc.uhc.item.list.spectator;

import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;


public class SpectatorNavigationItem extends Item {
    private final ItemStack itemStack = format(Material.COMPASS, "Spectateur", ChatColor.LIGHT_PURPLE, false);

    public SpectatorNavigationItem() {
        super(4, false, "spec viewplayers", true);
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }
}
