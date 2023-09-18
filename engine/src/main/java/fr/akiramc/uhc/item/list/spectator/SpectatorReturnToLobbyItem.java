package fr.akiramc.uhc.item.list.spectator;

import fr.akiramc.uhc.item.Item;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class SpectatorReturnToLobbyItem extends Item {
    private final ItemStack itemStack = format(Material.BED, "Retour au Hub", ChatColor.RED, true);

    public SpectatorReturnToLobbyItem() {
        super(8, false, null, true, false);
    }

    @Override
    public ItemStack getItemStack() {
        return itemStack;
    }

    @Override
    public boolean isDisabledInStaffMode() {
        return true;
    }

    @Override
    public void clicked(Player player, Player target) {
        player.kickPlayer("Retour vers le lobby...");
    }
}
