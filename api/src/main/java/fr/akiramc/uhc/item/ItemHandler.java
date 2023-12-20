package fr.akiramc.uhc.item;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface ItemHandler {
    /**
     * Permet de récupérer la liste de tous les items du lobby
     *
     * @return la liste de tous les items du lobby
     */
    List<Item> getItems();

    /**
     * Permet de charger tous les items du lobby afin de les faire spawn.
     */
    void loadItems();

    /**
     * Permet de gérer l'interaction avec un item.
     *
     * @param itemStack l'item avec lequel l'interaction a été faite
     * @param player    le joueur qui a fait l'interaction
     * @param target    le joueur ciblé par l'interaction (peut être null)
     * @param spectator si le joueur est spectateur
     */
    void handleInteraction(ItemStack itemStack, Player player, Player target, boolean spectator);

    void handleInteraction(ItemStack itemStack, Player player, boolean spectator);
}
