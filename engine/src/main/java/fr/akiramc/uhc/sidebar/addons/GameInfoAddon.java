package fr.akiramc.uhc.sidebar.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.RegularSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SimpleSidebarEntry;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.team.EngineTeamHandler;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class GameInfoAddon extends SidebarAddon {
    private final GameEngine gameEngine;

    public GameInfoAddon(GameEngine gameEngine) {
        super(gameEngine, "GameInfo");
        this.gameEngine = gameEngine;
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> list) {
        return Arrays.asList(
                new SimpleSidebarEntry(sidebar, "Informations") {
                    @Override
                    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
                        ChatColor color = gameEngine.getModuleHandler().getCurrentModule().getScoreboardDarkColor();
                        return color + "┃ §f§lInformations    ";
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Groupes") {
                    @Override
                    public String getKey() {
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        if (module.hasTeam()) {
                            return "Épisode";
                        }

                        return "Groupes";
                    }

                    @Override
                    public String getValue() {
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        if (module.hasTeam()) {
                            return module.getScoreboardLightColor().toString() + gameEngine.getGameHandler().getEpisodeHandler().getEpisode();
                        }

                        return module.getScoreboardLightColor().toString() + gameEngine.getGameHandler().getGroupHandler().getGroupSize();
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Timer") {
                    @Override
                    public String getValueFor(Player player) {
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        if (module.isShowTimers()) {
                            return null;
                        }

                        return module.getScoreboardLightColor().toString() + formatTime(gameEngine.getGameHandler().getDuration());
                    }

                    public String formatTime(int seconds) {
                        if (seconds < 0) {
                            throw new IllegalArgumentException("Seconds cannot be negative");
                        }

                        int minutes = seconds / 60;
                        int remainingSeconds = seconds % 60;

                        return minutes + "min " + remainingSeconds + "s";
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

                        if (module.isClassicLayout()) {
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
                        if ((profile.getKills() == 0 && profile.getAssists() == 0) || !module.isShowKills()) {
                            return null;
                        }

                        if (module.isClassicLayout()) {
                            return null;
                        }

                        return module.getScoreboardLightColor().toString() + profile.getKills() + " §7(" + profile.getAssists() + "§7)" + module.getScoreboardLightColor();
                    }
                }
        );
    }
}
