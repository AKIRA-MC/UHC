package fr.akiramc.uhc.item.list.staff;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.menu.staff.TopLuckMenu;
import fr.akiramc.uhc.item.Item;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@Getter
public class TopLuckItem extends Item {
    private final GameEngine gameEngine;

    private final ItemStack itemStack = format(Material.GOLD_INGOT, "Top Luck", ChatColor.WHITE, false);

    public TopLuckItem(GameEngine gameEngine) {
        super(8, false, false, true);
        this.gameEngine = gameEngine;
    }

    @Override
    public void clicked(Player player, Player target) {
        BukkitAPI.getMenuHandler().openMenu(player, new TopLuckMenu(gameEngine));
    }
}
