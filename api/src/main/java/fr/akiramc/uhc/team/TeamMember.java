package fr.akiramc.uhc.team;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.common.location.ApolloLocation;
import com.lunarclient.apollo.module.team.TeamModule;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.actionbar.ActionBarHandler;
import fr.akiramc.uhc.actionbar.ActionBarValue;
import fr.akiramc.uhc.game.configuration.list.ConfigurationTeams;
import fr.akiramc.uhc.profile.info.GameProfile;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TeamMember {
    private final Team team;
    private final UUID uniqueId;

    private boolean lunarClient = false;

    public TeamMember(Team team, UUID uniqueId) {
        this.team = team;
        this.uniqueId = uniqueId;
    }

    public Team getTeam() {
        return team;
    }

    public UUID getUniqueId() {
        return uniqueId;
    }

    public void refreshView() {
        if (team.isInvisible()) {
            return;
        }

        ConfigurationTeams teams = GameAPI.getGameHandler().getGameConfiguration().getTeams();
        ConfigurationTeams.TeamView teamView = teams.getTeamView();

        GameProfile profile = GameAPI.getProfileHandler().getProfile(uniqueId);
        Player player = profile.getPlayer();
        if (!profile.isAlive() || player == null) {
            return;
        }

        if (teamView == ConfigurationTeams.TeamView.ACTION_BAR || teamView == ConfigurationTeams.TeamView.BOTH) {
            ActionBarHandler actionBarHandler = GameAPI.getActionBarHandler();

            for (TeamMember member : team.getMembers()) {
                if (member.getUniqueId().equals(uniqueId)) {
                    continue;
                }

                GameProfile memberProfile = GameAPI.getProfileHandler().getProfile(member.getUniqueId());

                if (!memberProfile.isAlive()) {
                    continue;
                }

                Player memberPlayer = memberProfile.getPlayer();
                actionBarHandler.addActionBarValue(player, new ActionBarValue("TRACKER_" + memberPlayer.getName(),
                        team.getPrefix() + memberPlayer.getName() + " §f" + profile.getArrowString(memberPlayer.getLocation())));
            }

        } else if (teamView == ConfigurationTeams.TeamView.LUNAR_CLIENT || teamView == ConfigurationTeams.TeamView.BOTH) {
            List<com.lunarclient.apollo.module.team.TeamMember> lunarMembers = new ArrayList<>();
            lunarClient = true;

            for (TeamMember member : team.getMembers()) {
                if (member.getUniqueId().equals(uniqueId)) {
                    continue;
                }

                GameProfile memberProfile = GameAPI.getProfileHandler().getProfile(member.getUniqueId());
                if (!memberProfile.isAlive()) {
                    continue;
                }

                Player memberPlayer = memberProfile.getPlayer();
                Location location = memberPlayer.getLocation();

                org.bukkit.Color bukkitColor = team.getDyeColor().getColor();
                lunarMembers.add(com.lunarclient.apollo.module.team.TeamMember.builder()
                        .playerUuid(memberProfile.getUniqueId())
                        .displayName(Component.text(team.getPrefix() + memberPlayer.getName()))
                        .markerColor(new Color(bukkitColor.getRed(), bukkitColor.getGreen(), bukkitColor.getBlue()))
                        .location(ApolloLocation.builder()
                                .world(location.getWorld().getName())
                                .x(location.getX())
                                .y(location.getY())
                                .z(location.getZ())
                                .build())
                        .build());
            }

            TeamModule teamModule = Apollo.getModuleManager().getModule(TeamModule.class);
            Apollo.getPlayerManager().getPlayer(uniqueId).ifPresent(apolloPlayer -> teamModule.updateTeamMembers(apolloPlayer, lunarMembers));
        } else {
            if (lunarClient) {
                TeamModule teamModule = Apollo.getModuleManager().getModule(TeamModule.class);
                Apollo.getPlayerManager().getPlayer(uniqueId).ifPresent(teamModule::resetTeamMembers);
            }
        }
    }
}
