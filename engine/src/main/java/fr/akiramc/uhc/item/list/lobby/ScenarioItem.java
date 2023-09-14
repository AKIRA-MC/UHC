package fr.akiramc.uhc.item.list.lobby;

import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;


public class ScenarioItem extends Item {
    private final ItemStack itemStack = format(Material.BOOK, "Scénarios", ChatColor.GOLD, true);

    public ScenarioItem() {
        super(5, false, "scenarios", false, false);
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }
}
