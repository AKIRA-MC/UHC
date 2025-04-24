package fr.akiramc.uhc.game.team;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.common.location.ApolloLocation;
import com.lunarclient.apollo.module.team.TeamModule;
import fr.akiramc.uhc.actionbar.ActionBarHandler;
import fr.akiramc.uhc.actionbar.ActionBarValue;
import fr.akiramc.uhc.game.configuration.list.ConfigurationTeams;
import fr.akiramc.uhc.profile.GameProfileHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TeamTask extends BukkitRunnable {
    private final Map<UUID, Boolean> lunarClientMap = new HashMap<>();

    private final EngineTeamHandler teamHandler;

    public TeamTask(EngineTeamHandler teamHandler) {
        this.teamHandler = teamHandler;

        this.runTaskTimer(teamHandler.getGameEngine(), 0, 5);
    }

    @Override
    public void run() {
        ConfigurationTeams teams = teamHandler.getGameHandler().getGameConfiguration().getTeams();
        ConfigurationTeams.TeamView teamView = teams.getTeamView();

        GameProfileHandler profileHandler = teamHandler.getGameEngine().getProfileHandler();
        ActionBarHandler actionBarHandler = teamHandler.getGameEngine().getActionBarHandler();

        for (Team team : teamHandler.getTeams()) {
            if (!team.isInvisible()) {
                continue;
            }

            for (TeamMember member : team.getMembers()) {
                GameProfile profile = profileHandler.getProfile(member.getUniqueId());
                Player player = profile.getPlayer();

                if (!profile.isAlive() || player == null) {
                    continue;
                }

                List<GameProfile> members = team.getMembers().stream()
                        .filter(otherMember -> !otherMember.getUniqueId().equals(member.getUniqueId()))
                        .map(otherMember -> profileHandler.getProfile(otherMember.getUniqueId()))
                        .filter(gameProfile -> gameProfile.getPlayer() != null && gameProfile.isAlive())
                        .toList();


                if (teamView == ConfigurationTeams.TeamView.ACTION_BAR || teamView == ConfigurationTeams.TeamView.BOTH) {
                    for (GameProfile otherMember : members) {
                        Player memberPlayer = otherMember.getPlayer();
                        actionBarHandler.addActionBarValue(player, new ActionBarValue("TRACKER_" + memberPlayer.getName(),
                                team.getPrefix() + memberPlayer.getName() + " §f" + profile.getArrowString(memberPlayer.getLocation())));
                    }
                }

                if (teamView == ConfigurationTeams.TeamView.LUNAR_CLIENT || teamView == ConfigurationTeams.TeamView.BOTH) {
                    List<com.lunarclient.apollo.module.team.TeamMember> lunarMembers = members.stream().map(otherMember -> {
                        org.bukkit.Color bukkitColor = team.getDyeColor().getColor();
                        Location location = otherMember.getPlayer().getLocation();

                        return com.lunarclient.apollo.module.team.TeamMember.builder()
                                .playerUuid(otherMember.getUniqueId())
                                .displayName(Component.text(team.getPrefix() + otherMember.getName()))
                                .markerColor(new Color(bukkitColor.getRed(), bukkitColor.getGreen(), bukkitColor.getBlue()))
                                .location(ApolloLocation.builder()
                                        .world(location.getWorld().getName())
                                        .x(location.getX())
                                        .y(location.getY())
                                        .z(location.getZ())
                                        .build())
                                .build();
                    }).toList();

                    TeamModule teamModule = Apollo.getModuleManager().getModule(TeamModule.class);
                    Apollo.getPlayerManager().getPlayer(member.getUniqueId()).ifPresent(apolloPlayer -> teamModule.updateTeamMembers(apolloPlayer, lunarMembers));
                    lunarClientMap.put(member.getUniqueId(), true);
                } else {
                    if (lunarClientMap.getOrDefault(member.getUniqueId(), false)) {
                        lunarClientMap.remove(member.getUniqueId());

                        TeamModule teamModule = Apollo.getModuleManager().getModule(TeamModule.class);
                        Apollo.getPlayerManager().getPlayer(member.getUniqueId()).ifPresent(teamModule::resetTeamMembers);
                    }
                }
            }
        }
    }
}
