package fr.akiramc.uhc.nametag.impl;

import fr.akiramc.bukkit.nametag.BufferedNametag;
import fr.akiramc.bukkit.nametag.HealthView;
import fr.akiramc.bukkit.nametag.NametagAdapter;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.module.role.health.HealthType;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BundledGameAdapter implements NametagAdapter {
    private final GameEngine gameEngine;

    public BundledGameAdapter(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    @Override
    public List<BufferedNametag> getPlate(Player player) {
        List<BufferedNametag> nametags = new ArrayList<>();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        for (UUID uuid : gameEngine.getGameHandler().getPlayers()) {
            GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(uuid);
            if (targetProfile == null) {
                continue;
            }

            Profile targetProfileData = API.getProfileHandler().getProfile(uuid);
            if (targetProfileData == null) {
                continue;
            }

            Player nullablePlayer = targetProfile.getPlayer();
            boolean same = uuid.equals(player.getUniqueId());
            boolean visibility = !(nullablePlayer != null && nullablePlayer.hasPotionEffect(PotionEffectType.INVISIBILITY));
            if (profile.isNametagsHidden(targetProfile)) {
                visibility = false;
            }

            Camp camp = profile.getColor().getColor(targetProfile);
            if (camp == null) {
                nametags.add(new BufferedNametag(targetProfileData.getDisplayName(), "", "", same, visibility,
                        targetProfileData.getDisplayName()));
                continue;
            }

            nametags.add(new BufferedNametag(targetProfileData.getDisplayName(), camp.getColor().toString(), "", same, visibility,
                    targetProfileData.getDisplayName()));
        }

        return nametags;
    }

    @Override
    public HealthView showHealthBelowName(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        Role role = profile.getRole();
        if (role == null) {
            return null;
        }

        HealthType healthType = role.getShowHealthType();
        if (healthType == HealthType.NONE) {
            return null;
        } else if (healthType == HealthType.HEARTS) {
            return HealthView.HEALTH;
        } else {
            return HealthView.PERCENT;
        }
    }
}
