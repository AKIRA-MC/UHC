package fr.akiramc.uhc.item.list.staff;

import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class EffectCheckerItem extends Item {

    public EffectCheckerItem() {
        super(3, false, "specmode <player>", false, true);
    }

    @Override
    public ItemStack getItemStack() {
        return format(Material.SUGAR, "Effect Checker", ChatColor.GREEN, true);
    }

}
