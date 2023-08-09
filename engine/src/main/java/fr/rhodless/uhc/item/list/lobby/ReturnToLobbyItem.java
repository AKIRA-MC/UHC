package fr.rhodless.uhc.item.list.lobby;

import fr.rhodless.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ReturnToLobbyItem extends Item {
    private final ItemStack itemStack = format(Material.BED, "Retour au Hub", ChatColor.RED, true);

    public ReturnToLobbyItem() {
        super(8, false, null, false);
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }

    @Override
    public void clicked(Player player) {
        player.kickPlayer("Retour vers le lobby...");
    }
}
