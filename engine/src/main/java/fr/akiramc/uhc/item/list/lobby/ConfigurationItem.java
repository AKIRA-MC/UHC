package fr.akiramc.uhc.item.list.lobby;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.menu.HostConfigurationMenu;
import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ConfigurationItem extends Item {
    private final GameEngine gameEngine;

    private final ItemStack itemStack = format(Material.REDSTONE_COMPARATOR, "Configuration", ChatColor.LIGHT_PURPLE, true);

    public ConfigurationItem(GameEngine gameEngine) {
        super(1, true, false, false);
        this.gameEngine = gameEngine;
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }

    @Override
    public void clicked(Player player, Player target) {
        BukkitAPI.getMenuHandler().openMenu(player, new HostConfigurationMenu(gameEngine));
    }
}
