package fr.akiramc.uhc.item.list.spectator;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class TeleportToCenterItem extends Item {
    private final GameEngine gameEngine;

    private final ItemStack itemStack = format(Material.LEASH, "Retourner au Centre", ChatColor.RED, false);

    public TeleportToCenterItem(GameEngine gameEngine) {
        super(7, false, true, false);
        this.gameEngine = gameEngine;
    }

    @Override
    public void clicked(Player player, Player target) {
        Location center = new Location(gameEngine.getWorldHandler().getGameWorld(), 0, 100, 0);
        if (player.getLocation().distance(center) <= 20) {
            player.sendMessage(CC.error("Vous êtes déjà au centre."));
            return;
        }

        player.teleport(center);
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }
}
