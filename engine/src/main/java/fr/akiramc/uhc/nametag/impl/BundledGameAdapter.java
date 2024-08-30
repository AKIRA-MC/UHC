package fr.akiramc.uhc.nametag.impl;

import fr.akiramc.bukkit.nametag.BufferedNametag;
import fr.akiramc.bukkit.nametag.HealthView;
import fr.akiramc.bukkit.nametag.NametagAdapter;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.module.role.health.HealthType;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.color.WrappedColor;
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
        Profile apiProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        Role role = profile.getRole();

        Map<GameProfile, String> suffixes = role == null ? new HashMap<>() : role.getSuffixes();
        Map<GameProfile, String> prefixes = role == null ? new HashMap<>() : role.getPrefixes();

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            GameProfile onlineGameProfile = gameEngine.getProfileHandler().getProfile(onlinePlayer);
            if (onlineGameProfile == null) {
                continue;
            }

            Profile onlineProfile = API.getProfileHandler().getProfile(onlinePlayer.getUniqueId());
            if (onlineProfile == null) {
                continue;
            }

            Role onlineRole = onlineGameProfile.getRole();
            if (apiProfile.getStaff().isStaff()) {
                if (onlineGameProfile.isAlive()) {
                    String roleName = onlineRole == null ? null : onlineRole.getCamp().getColor() + onlineRole.getName();
                    String suffix = onlineRole == null ? "" : " §8» " + roleName;
                    if (suffix.length() > 16) {
                        suffix = suffix.substring(0, 16);
                    }
                    nametags.add(new BufferedNametag(onlineProfile.getDisplayName(), "", suffix, true, true,
                            onlineProfile.getDisplayName()));
                    continue;
                }

                if (onlineProfile.getStaff().isStaff()) {
                    nametags.add(new BufferedNametag(onlineProfile.getDisplayName(), "§8[§cS§8] §7§o", "", true, true,
                            onlineProfile.getDisplayName()));
                    continue;
                }
            }

            if (!onlineGameProfile.isAlive() && player.canSee(onlinePlayer)) {
                String realName = onlineProfile.getDisplayName();
                String prefix = onlineRole == null ? "§f§o" : "§f☠ ";
                String suffix = onlineRole == null ? "" : " §7§o[" + onlineRole.getName() + "]";
                nametags.add(new BufferedNametag(onlineProfile.getDisplayName(), prefix, suffix, true, true, realName));
                continue;
            }

            boolean visibility = !onlinePlayer.hasPotionEffect(PotionEffectType.INVISIBILITY);
            if (profile.isNametagsHidden(onlineGameProfile)) {
                visibility = false;
            }

            String suffix = suffixes.getOrDefault(onlineGameProfile, "");
            String prefix = prefixes.getOrDefault(onlineGameProfile, "");
            WrappedColor color = profile.getColor().getColor(onlineGameProfile);

            if (color == null) {
                nametags.add(new BufferedNametag(onlineProfile.getDisplayName(), prefix, suffix, false, visibility, onlineProfile.getDisplayName()));
                continue;
            }

            nametags.add(new BufferedNametag(onlineProfile.getDisplayName(), prefix + color.getChatColor(), suffix, false, visibility,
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

        Profile apiProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (apiProfile.getStaff().isStaff()) {
            return HealthView.HEALTH;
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
