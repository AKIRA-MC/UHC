package fr.akiramc.uhc.item.list.spectator;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class TeleportToCenterItem extends Item {
    private final GameEngine gameEngine;

    private final ItemStack itemStack = format(Material.NETHER_STAR, "Centre", ChatColor.LIGHT_PURPLE, false);

    public TeleportToCenterItem(GameEngine gameEngine) {
        super(4, false, true, false);
        this.gameEngine = gameEngine;
    }

    @Override
    public void clicked(Player player, Player target) {
        player.teleport(new Location(gameEngine.getWorldHandler().getGameWorld(), 0, 100, 0));
    }

    @Override
    public boolean isDisabledInStaffMode() {
        return true;
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }
}
