package fr.rhodless.uhc.profile.info.plate;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface GameProfileTeleportPlate {
    /**
     * Permet de récupérer le centre de la plaque.
     *
     * @return le centre de la plaque
     */
    Location getCenter();

    /**
     * Permet de créer la plaque.
     * Permet de créer la plaque.
     */
    void create();

    /**
     * Permet de supprimer la plaque.
     *
     * @param player le joueur à ajouter
     */
    void remove(Player player);
}
