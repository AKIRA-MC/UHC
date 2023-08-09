package fr.rhodless.uhc.help;

import fr.rhodless.uhc.profile.info.GameProfile;

public interface Help {
    GameProfile getProfile();

    long getTime();

    String getMessage();
}
