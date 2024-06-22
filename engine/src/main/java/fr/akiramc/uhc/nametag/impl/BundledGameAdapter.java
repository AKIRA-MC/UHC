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
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BundledGameAdapter implements NametagAdapter {
    private final GameEngine gameEngine;

    public BundledGameAdapter(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    @Override
    public List<BufferedNametag> getPlate(Player player) {
        List<BufferedNametag> nametags = new ArrayList<>();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        Map<GameProfile, String> suffixes = profile.getRole() == null ? new HashMap<>() : profile.getRole().getSuffixes();
        Map<GameProfile, String> prefixes = profile.getRole() == null ? new HashMap<>() : profile.getRole().getPrefixes();
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            GameProfile onlineGameProfile = gameEngine.getProfileHandler().getProfile(onlinePlayer);
            if (onlineGameProfile == null) {
                continue;
            }

            Profile onlineProfile = API.getProfileHandler().getProfile(onlinePlayer.getUniqueId());
            if (onlineProfile == null) {
                continue;
            }

            Player nullablePlayer = onlineGameProfile.getPlayer();
            boolean same = onlinePlayer.getUniqueId().equals(player.getUniqueId());
            if (same && !onlineGameProfile.isAlive()) {
                Role role = profile.getRole();
                String roleName = role == null ? "" : role.getName().length() > 9 ? role.getName().substring(0, 9) : role.getName();

                String prefix = role == null ? "§7§o" : "§7☠ ";
                String suffix = role == null ? "" : " §7§o[" + roleName + "]";
                nametags.add(new BufferedNametag(onlinePlayer.getDisplayName(), prefix, suffix, false, true,
                        onlineProfile.getDisplayName()));
                continue;
            }

            boolean visibility = !(nullablePlayer != null && nullablePlayer.hasPotionEffect(PotionEffectType.INVISIBILITY));
            if (profile.isNametagsHidden(onlineGameProfile)) {
                visibility = false;
            }

            Role role = onlineGameProfile.getRole();
            String suffix = suffixes.getOrDefault(onlineGameProfile, "");
            String prefix = prefixes.getOrDefault(onlineGameProfile, "");
            Camp camp = profile.getColor().getColor(onlineGameProfile);
            if (camp == null) {
                nametags.add(new BufferedNametag(onlineProfile.getDisplayName(), prefix, suffix, false, visibility,
                        onlineProfile.getDisplayName()));
                continue;
            }

            nametags.add(new BufferedNametag(onlineProfile.getDisplayName(), prefix + camp.getColor().toString(), suffix, false, visibility,
                    onlineProfile.getDisplayName()));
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
