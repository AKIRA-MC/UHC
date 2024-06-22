package fr.akiramc.uhc.item.list.spectator;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ToggleSpectatorItem extends Item {
    private final GameEngine gameEngine;

    private final ItemStack itemStack = format(Material.NAME_TAG, "Gamemode Spectateur", ChatColor.GOLD, false);

    public ToggleSpectatorItem(GameEngine gameEngine) {
        super(4, false, true, false);
        this.gameEngine = gameEngine;
    }

    @Override
    public void clicked(Player player, Player target) {
        if (player.getGameMode() != GameMode.SPECTATOR) {
            player.setGameMode(GameMode.SPECTATOR);
            player.sendMessage("§4⚠ §fOuvrez votre §ainventaire§f et cliquez sur l'item du milieu pour §crevenir§f au gamemode §bprécedent§f.");
        } else {
            player.setGameMode(GameMode.ADVENTURE);
            player.setAllowFlight(true);
            player.setFlying(true);

            Location location = player.getLocation();
            if (location.getBlock().getType().isSolid() && location.getBlock().getRelative(BlockFace.UP).getType().isSolid()) {
                location.setY(location.getWorld().getHighestBlockYAt(location));
                player.teleport(location);
            }
        }
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }
}
