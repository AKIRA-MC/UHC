package fr.akiramc.uhc.item.list.spectator;

import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;


public class SpectatorNavigationItem extends Item {
    private final ItemStack itemStack = format(Material.COMPASS, "Spectateur", ChatColor.GREEN, false);

    public SpectatorNavigationItem() {
        super(0, false, "spec viewplayers", true, false);
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }
}
