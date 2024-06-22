package fr.akiramc.uhc.item.list.staff;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.Item;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Getter
public class LogItem extends Item {
    private final GameEngine gameEngine;

    private final ItemStack itemStack = format(Material.BOOK, "Logs", ChatColor.RED, true);

    public LogItem(GameEngine gameEngine) {
        super(6, false, false, true);
        this.gameEngine = gameEngine;
    }

    @Override
    public void clicked(Player player, Player target) {
        if (target != null) {
            player.performCommand("logs " + target.getName());
        }
    }
}
