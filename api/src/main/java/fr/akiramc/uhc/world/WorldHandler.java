package fr.akiramc.uhc.world;

import org.bukkit.World;
import org.bukkit.entity.Player;

public interface WorldHandler {
    World getGameWorld();

    void loadWorld();

    void teleportToWorld(Player player);

    void updateBorder();

    void pasteLobby();

    void removeLobby();
}
