package fr.akiramc.uhc.actionbar;

import org.bukkit.entity.Player;

import java.util.Set;

public interface ActionBarHandler {
    /**
     * Permet d'ajouter une valeur à l'actionbar du joueur.
     *
     * @param player         le joueur
     * @param actionBarValue la valeur à ajouter
     */
    void addActionBarValue(Player player, ActionBarValue actionBarValue);

    /**
     * Permet de supprimer une valeur de l'actionbar du joueur.
     *
     * @param player le joueur
     * @param id     l'id de la valeur
     */
    void removeActionBarValue(Player player, String id);

    /**
     * Permet de récupérer la valeur finale de l'actionbar du joueur.
     *
     * @param player le joueur
     * @return la valeur de la hotbar du joueur
     */
    String getFinalRender(Player player);

    Set<ActionBarValue> getActionBarValues(Player player);
}
