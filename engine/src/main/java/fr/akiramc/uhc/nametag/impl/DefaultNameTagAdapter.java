package fr.akiramc.uhc.nametag.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.nametag.BufferedEffectNameTag;
import fr.akiramc.uhc.nametag.EffectNameTagAdapter;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Collections;

public class DefaultNameTagAdapter implements EffectNameTagAdapter {
    private final GameEngine gameEngine;

    public DefaultNameTagAdapter(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    @Override
    public Collection<BufferedEffectNameTag> getPlate(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        Role role = profile.getRole();

        if (role != null) {
            return role.getPlate(player);
        }

        return Collections.emptyList();
    }
}
