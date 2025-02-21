package fr.akiramc.uhc.sidebar.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SimpleSidebarEntry;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.team.EngineTeamHandler;
import fr.akiramc.uhc.team.Team;
import fr.akiramc.uhc.team.TeamMember;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class ClassicLayoutAddon extends SidebarAddon {
    private final GameEngine gameEngine;

    public ClassicLayoutAddon(GameEngine gameEngine) {
        super(gameEngine, "ClassicLayout");
        this.gameEngine = gameEngine;
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> list) {
        return Arrays.asList(
                new SimpleSidebarEntry(sidebar, "Durée") {
                    @Override
                    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        ChatColor color = gameEngine.getModuleHandler().getCurrentModule().getScoreboardDarkColor();
                        if (!module.isClassicLayout()) {
                            return null;
                        }

                        return color + "┃ §f§lPartie";
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Joueurs") {
                    @Override
                    public String getKey() {
                        EngineTeamHandler teamHandler = gameEngine.getGameHandler().getTeamHandler();
                        if (teamHandler.hasTeams()) {
                            return "Équipes";
                        }
                        return "Joueurs";
                    }

                    @Override
                    public String getValueFor(Player player) {
                        EngineTeamHandler teamHandler = gameEngine.getGameHandler().getTeamHandler();
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        int normalAmount = gameEngine.getGameHandler().getPlayers().size();
                        if (!module.isClassicLayout()) {
                            return null;
                        }

                        if (teamHandler.hasTeams()) {
                            ChatColor lightColor = module.getScoreboardLightColor();
                            return lightColor.toString() + teamHandler.getAliveTeams() + " §7(" + normalAmount + ")" + lightColor;
                        }

                        int overridePlayerCount = module.getOverridePlayerCount(player);
                        return module.getScoreboardLightColor().toString() + (overridePlayerCount == -1 ? normalAmount : overridePlayerCount);
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Kills") {
                    @Override
                    public String getValueFor(Player player) {
                        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        if (!module.isClassicLayout()) {
                            return null;
                        }

                        int teamKills = -1;
                        if (profile.getTeam() != null) {
                            teamKills = 0;
                            for (TeamMember member : profile.getTeam().getMembers()) {
                                GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(member.getUniqueId());
                                teamKills += gameProfile.getKills();
                            }
                        }
                        String addon = teamKills == -1 ? "" : " §7(Team: " + teamKills + ")" + module.getScoreboardLightColor();
                        return module.getScoreboardLightColor().toString() + profile.getKills() + addon;
                    }
                },
                new SidebarEntry(sidebar) {
                    @Override
                    public String getLine(Player player, List<String> list, int i, int i1) {
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        if (!module.isClassicLayout()) {
                            return null;
                        }

                        return "§1§2§3§4§5§6";
                    }
                }
        );
    }
}
