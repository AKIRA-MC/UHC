package fr.akiramc.uhc.item.list.spectator;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class SpectatorNavigationItem extends Item {
    private final GameEngine gameEngine;

    private final ItemStack itemStack = format(Material.COMPASS, "Spectateur", ChatColor.GREEN, false);

    public SpectatorNavigationItem(GameEngine gameEngine) {
        super(0, false, true, false);
        this.gameEngine = gameEngine;
    }

    @Override
    public void clicked(Player player, Player target) {
        player.performCommand("spec viewplayers");
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }
}
