package fr.akiramc.uhc.world;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public interface WorldHandler {
    /**
     * Permet de récupérer le status actuel du monde uhc.
     * Si le monde n'existe pas, le status sera "NOT_CREATED".
     * Si le monde existe, mais qu'il n'a pas été généré, le status sera "CREATED".
     * Si le monde a été généré, le status sera "GENERATED".
     *
     * @return le status actuel du monde uhc
     */
    WorldConfigurationStatus getCurrentStatus();

    /**
     * Permet de changer le status du monde uhc.
     *
     * @param status le nouveau status du monde uhc
     */
    void setCurrentStatus(WorldConfigurationStatus status);

    /**
     * Permet de récupérer le taux de génération d'un bloc.
     *
     * @return le monde uhc
     */
    World getGameWorld();

    /**
     * Permet de load le monde de la partie.
     */
    void loadWorld();

    /**
     * Permet de téléporter un joueur dans le monde uhc.
     * Le joueur ne peut pas être téléporté si le monde n'est pas créé.
     *
     * @param player le joueur
     */
    void teleportToWorld(Player player);

    /**
     * Permet de générer le monde uhc.
     * Le monde ne peut pas être généré s'il n'est pas créé.l
     *
     * @param player le joueur
     */
    void generateWorld(Player player);

    void updateBorder();

    void cleanCenter(Player player);

    void pasteLobby();

    void removeLobby();

    float getDistance(Location loc);
}
