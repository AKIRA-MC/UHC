package fr.akiramc.uhc.profile.info.color;

import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Map;

public interface ProfileColor {
    WrappedColor getColor(GameProfile targetProfile);

    void setColor(GameProfile targetProfile, WrappedColor color);

    Map<GameProfile, WrappedColor> getColors();
}
