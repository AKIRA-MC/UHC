package fr.akiramc.uhc.item.list.lobby;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ScenarioItem extends Item {
    private final GameEngine gameEngine;

    private final ItemStack itemStack = format(Material.BOOK, "Scénarios", ChatColor.GOLD, true);

    public ScenarioItem(GameEngine gameEngine) {
        super(6, false, false, false);
        this.gameEngine = gameEngine;
    }

    @Override
    public void clicked(Player player, Player target) {
        player.performCommand("scenarios");
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }
}
