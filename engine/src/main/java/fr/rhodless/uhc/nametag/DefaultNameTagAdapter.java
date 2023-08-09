package fr.rhodless.uhc.nametag;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.module.role.Role;
import fr.rhodless.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Collections;

public class DefaultNameTagAdapter implements EffectNameTagAdapter {
    @Override
    public Collection<BufferedEffectNameTag> getPlate(Player player) {
        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        Role role = profile.getRole();

        if (role != null) {
            return role.getPlate(player);
        }

        return Collections.emptyList();
    }
}
