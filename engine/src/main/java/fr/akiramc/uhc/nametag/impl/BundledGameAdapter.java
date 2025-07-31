package fr.akiramc.uhc.nametag.impl;

import fr.akiramc.bukkit.nametag.BufferedNametag;
import fr.akiramc.bukkit.nametag.HealthView;
import fr.akiramc.bukkit.nametag.NametagAdapter;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.list.AssignsScenario;
import fr.akiramc.uhc.game.scenario.list.MysteryTeamsScenario;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.module.role.health.HealthType;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.color.WrappedColor;
import fr.akiramc.uhc.game.team.Team;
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

        boolean teamsEnabled = gameEngine.getGameHandler().getTeamHandler().hasTeams();
        MysteryTeamsScenario mysteryTeams = gameEngine.getGameHandler().getScenarioHandler().getEnabledScenario(MysteryTeamsScenario.class);

        for (EngineGameProfile otherGameProfile : gameEngine.getProfileHandler().getProfiles()) {
            Profile otherApiProfile = API.getProfileHandler().getProfile(otherGameProfile.getUniqueId());
            Role onlineRole = otherGameProfile.getRole();
            Team otherTeam = otherGameProfile.getTeam();
            String forcedName = onlineRole == null || onlineRole.getCustomPlayerName() == null ? otherGameProfile.getName() : onlineRole.getCustomPlayerName();

            if (apiProfile.getStaff().isStaff() || (!profile.isAlive() && profile.hasHostAccess())) {
                if (otherGameProfile.isAlive()) {
                    String roleName = onlineRole == null ? null : otherTeam.getBaseColor() + onlineRole.getName();
                    String suffix = onlineRole == null ? "" : " §8» " + roleName;
                    if (suffix.length() > 16) {
                        suffix = suffix.substring(0, 16);
                    }
                    nametags.add(new BufferedNametag(otherGameProfile.getName(), "", suffix, true, true, forcedName));
                    continue;
                }

                if (otherApiProfile != null && otherApiProfile.getStaff().isStaff()) {
                    nametags.add(new BufferedNametag(otherGameProfile.getName(), "§8[§c§lS§8] §7§o", "", true, true, forcedName));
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

            if (teamsEnabled && otherPlayer != null) {
                Team team = otherGameProfile.getTeam();

                if (mysteryTeams == null && team != null) {
                    nametags.add(new BufferedNametag(team.getGroupName(), team.getPrefix(), "", false, true, otherPlayer.getDisplayName()));
                    continue;
                }
            }

            boolean visibility = otherPlayer == null || !otherPlayer.hasPotionEffect(PotionEffectType.INVISIBILITY);
            if (profile.isNametagsHidden(otherGameProfile)) {
                visibility = false;
            }

            String suffix = suffixes.getOrDefault(otherGameProfile, "");
            String prefix = prefixes.getOrDefault(otherGameProfile, "");
            if (onlineRole != null && onlineRole.getForcedSuffix() != null) {
                suffix = onlineRole.getForcedSuffix();
            }

            if (teamsEnabled && otherTeam != null && otherTeam.getPrefix() != null && (prefix != null && !prefix.isEmpty())) {
                prefix = otherTeam.getPrefix() + prefix;
            }

            if (!teamsEnabled) {
                WrappedColor color = profile.getColor().getColor(otherGameProfile);
                if (color != null && (prefix == null || !prefix.equals("§k"))) {
                    prefix = color.getChatColor() + prefix;
                }
            }

            if (prefix != null && prefix.length() > 16) {
                prefix = prefix.substring(0, 16);
            }

            AssignsScenario assignsScenario = gameEngine.getGameHandler().getScenarioHandler().getEnabledScenario(AssignsScenario.class);
            if (assignsScenario != null) {
                if (assignsScenario.isCorrectAssign(profile, otherGameProfile)) {
                    prefix = "§4[⚔] §c";
                }
            }

            nametags.add(new BufferedNametag(otherGameProfile.getName(), prefix, suffix, false, visibility, forcedName));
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
