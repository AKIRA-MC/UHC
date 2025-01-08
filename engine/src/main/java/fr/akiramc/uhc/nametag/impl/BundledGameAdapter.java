package fr.akiramc.uhc.nametag.impl;

import fr.akiramc.bukkit.nametag.BufferedNametag;
import fr.akiramc.bukkit.nametag.HealthView;
import fr.akiramc.bukkit.nametag.NametagAdapter;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.module.role.health.HealthType;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.color.WrappedColor;
import fr.akiramc.uhc.team.Team;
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

        if (!gameEngine.getModuleHandler().getCurrentModule().hasRoles()) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(onlinePlayer);
                Profile profile = API.getProfileHandler().getProfile(onlinePlayer.getUniqueId());
                if (profile == null) {
                    continue;
                }

                if (!gameProfile.isAlive()) {
                    String realName = gameProfile.getName();
                    String prefix = gameProfile.getDeathLocation() == null ? "§7§o" : "§7☠ ";
                    nametags.add(new BufferedNametag(gameProfile.getName(), prefix, "", true, true, realName));
                    continue;
                }

                Team team = gameProfile.getTeam();
                boolean showNameTag = !onlinePlayer.hasPotionEffect(PotionEffectType.INVISIBILITY);
                if (team == null) {
                    nametags.add(new BufferedNametag(profile.getDisplayName(), "", "", false, showNameTag, onlinePlayer.getDisplayName()));
                    continue;
                }

                nametags.add(new BufferedNametag(team.getGroupName(), team.getPrefix(), "", false, showNameTag, onlinePlayer.getDisplayName()));
            }
            return nametags;
        }

        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        Profile apiProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        Role role = profile.getRole();

        Map<GameProfile, String> suffixes = role == null ? new HashMap<>() : role.getSuffixes();
        Map<GameProfile, String> prefixes = role == null ? new HashMap<>() : role.getPrefixes();
        for (EngineGameProfile otherGameProfile : gameEngine.getProfileHandler().getProfiles()) {
            Profile otherApiProfile = API.getProfileHandler().getProfile(otherGameProfile.getUniqueId());
            Role onlineRole = otherGameProfile.getRole();
            String forcedName = onlineRole == null || onlineRole.getCustomPlayerName() == null ? otherGameProfile.getName() : onlineRole.getCustomPlayerName();

            if (apiProfile.getStaff().isStaff() || (!profile.isAlive() && profile.hasHostAccess())) {
                if (otherGameProfile.isAlive()) {
                    String roleName = onlineRole == null ? null : otherGameProfile.getCamp().getColor() + onlineRole.getName();
                    String suffix = onlineRole == null ? "" : " §8» " + roleName;
                    if (suffix.length() > 16) {
                        suffix = suffix.substring(0, 16);
                    }
                    nametags.add(new BufferedNametag(otherGameProfile.getName(), "", suffix, true, true, forcedName));
                    continue;
                }

                if (otherApiProfile != null && otherApiProfile.getStaff().isStaff()) {
                    nametags.add(new BufferedNametag(otherGameProfile.getName(), "§8[§cS§8] §7§o", "", true, true, forcedName));
                    continue;
                }
            }

            Player otherPlayer = otherGameProfile.getPlayer();
            if (!otherGameProfile.isAlive() && !otherGameProfile.isObfuscatedDeath()) {
                String realName = otherGameProfile.getName();
                String prefix = onlineRole == null ? "§7§o" : "§7☠ ";
                String suffix = onlineRole == null ? "" : " [" + onlineRole.getName() + "]";
                nametags.add(new BufferedNametag(otherGameProfile.getName(), prefix, suffix, true, true, realName));
                continue;
            }

            boolean visibility = otherPlayer == null || !otherPlayer.hasPotionEffect(PotionEffectType.INVISIBILITY);
            if (profile.isNametagsHidden(otherGameProfile)) {
                visibility = false;
            }

            String suffix = suffixes.getOrDefault(otherGameProfile, "");
            String prefix = prefixes.getOrDefault(otherGameProfile, "");
            WrappedColor color = profile.getColor().getColor(otherGameProfile);

            if (color == null) {
                nametags.add(new BufferedNametag(otherGameProfile.getName(), prefix, suffix, false, visibility, forcedName));
                continue;
            }

            nametags.add(new BufferedNametag(otherGameProfile.getName(), prefix + color.getChatColor(), suffix, false, visibility, forcedName));
        }
        
        return nametags;
    }

    @Override
    public HealthView showHealthBelowName(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        Profile apiProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (apiProfile.getStaff().isStaff() || (!profile.isAlive() && profile.hasHostAccess())) {
            return HealthView.HEALTH;
        }

        if (gameEngine.getModuleHandler().getCurrentModule().isShowHealth()) {
            return HealthView.HEALTH;
        }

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
