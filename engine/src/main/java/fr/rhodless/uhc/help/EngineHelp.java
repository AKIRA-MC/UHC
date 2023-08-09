package fr.rhodless.uhc.help;

import fr.rhodless.uhc.profile.info.GameProfile;
import lombok.Getter;

@Getter
public class EngineHelp implements Help {
    private final GameProfile profile;
    private final long time;
    private final String message;

    public EngineHelp(GameProfile profile, String message) {
        this.profile = profile;
        this.time = System.currentTimeMillis();
        this.message = message;
    }
}
