package fr.akiramc.uhc.help;

import fr.akiramc.uhc.profile.info.GameProfile;

public interface Help {
    GameProfile getProfile();

    long getTime();

    String getMessage();
}
