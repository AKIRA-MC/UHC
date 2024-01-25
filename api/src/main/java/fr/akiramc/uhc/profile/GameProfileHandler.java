package fr.akiramc.uhc.profile;

import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public interface GameProfileHandler {
    Collection<? extends GameProfile> getProfiles();

    GameProfile getProfile(Player player);

    GameProfile getProfile(UUID uuid);

    GameProfile getProfile(String name);
}
