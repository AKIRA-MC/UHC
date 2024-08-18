package fr.akiramc.uhc.item;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface ItemHandler {
    List<Item> getItems();

    void loadItems();

    void registerItem(Item item);

    void handleInteraction(ItemStack itemStack, Player player, Player target, boolean spectator);

    void handleInteraction(ItemStack itemStack, Player player, boolean spectator);
}
