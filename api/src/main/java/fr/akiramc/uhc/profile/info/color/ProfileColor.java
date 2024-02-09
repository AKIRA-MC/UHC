package fr.akiramc.uhc.profile.info.color;

import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

public interface ProfileColor {
    Camp getColor(GameProfile targetProfile);

    void setColor(GameProfile targetProfile, Camp camp);

    boolean isSameColor(Player target);

    boolean isSameColor(GameProfile targetProfile);
}
