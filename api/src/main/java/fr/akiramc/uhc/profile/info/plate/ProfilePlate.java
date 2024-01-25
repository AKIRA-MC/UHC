package fr.akiramc.uhc.profile.info.plate;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface ProfilePlate {
    Location getCenter();

    void create();

    void remove(Player player);
}
