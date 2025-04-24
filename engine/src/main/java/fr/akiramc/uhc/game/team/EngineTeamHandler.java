package fr.akiramc.uhc.game.team;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.EngineGameConfiguration;
import fr.akiramc.uhc.game.configuration.list.EngineConfigurationTeams;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.game.team.command.TeamCommands;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.*;

import static org.bukkit.ChatColor.*;

@Getter
@Setter
public class EngineTeamHandler implements TeamHandler {
    public static final List<ChatColor> VALID_COLORS = List.of(
            RED, BLUE, GOLD, GREEN, AQUA, YELLOW, LIGHT_PURPLE, DARK_RED, DARK_BLUE, DARK_GREEN, DARK_AQUA, DARK_GREEN, DARK_AQUA, DARK_PURPLE
    );

    public static final Map<Integer, String> SYMBOLS = new HashMap<>() {{
        put(0, "");
        put(1, "❤");
        put(2, "✪");
        put(3, "✱");
        put(4, "✿");
        put(5, "✦");
        put(6, "✸");
        put(7, "❂");
        put(8, "✥");
    }};

    private final GameEngine gameEngine;
    private final EngineGameHandler gameHandler;
    private final Map<UUID, Team> teams = new HashMap<>();
    private final List<Team> orderedTeams = new ArrayList<>();

    private int aliveTeams = 0;

    public EngineTeamHandler(GameEngine gameEngine, EngineGameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new TeamCommands(gameEngine));

        new Scheduler.Builder().asTimerTask(20).asTask(() -> {
            int tempAliveTeams = 0;
            for (Team value : teams.values()) {
                boolean match = value.getMembers().stream().anyMatch(member -> gameHandler.getPlayers().contains(member.getUniqueId()));
                if (match) {
                    tempAliveTeams++;
                }
            }

            aliveTeams = tempAliveTeams;
        }).run();
    }

    @Override
    public Team getTeam(UUID uuid) {
        return teams.get(uuid);
    }

    @Override
    public Collection<Team> getTeams() {
        return Collections.unmodifiableCollection(teams.values());
    }

    public void addTeam(Team team) {
        teams.put(team.getUniqueId(), team);
        orderedTeams.add(team);
    }

    @Override
    public boolean hasTeams() {
        Module module = gameEngine.getModuleHandler().getCurrentModule();

        if (module != null && module.hasTeam() && module.isForcedTeam()) {
            return true;
        }

        EngineConfigurationTeams configurationTeams = gameHandler.getGameConfiguration().getTeams();
        return configurationTeams.getTeamSize() > 1;
    }

    @Override
    public void clearTeams() {
        for (Team team : teams.values()) {
            for (TeamMember member : team.getMembers()) {
                GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(member.getUniqueId());
                gameProfile.setTeam(null);
            }
        }
        teams.clear();
        orderedTeams.clear();

        if (gameHandler.getGameState() != GameState.WAITING) {
            return;
        }

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(onlinePlayer);
            gameProfile.refreshHotbar();
        }
    }

    public void refreshTeams() {
        for (Team team : teams.values()) {
            if (team.isInvisible()) {
                continue;
            }

            for (TeamMember member : team.getMembers()) {
                GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(member.getUniqueId());
                gameProfile.setTeam(null);
            }
        }
        teams.clear();
        orderedTeams.clear();

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(onlinePlayer);
            gameProfile.refreshHotbar();
        }

        EngineGameConfiguration configuration = gameHandler.getGameConfiguration();
        EngineConfigurationTeams configurationTeams = configuration.getTeams();
        if (!hasTeams()) {
            return;
        }

        int slot = configuration.getSlots();
        int teamSize = configurationTeams.getTeamSize();
        int teamCount = slot / teamSize;

        int symbol = 0;
        for (int i = 0, j = 0; i < teamCount; i++) {
            ChatColor color = VALID_COLORS.get(j);
            String symbolChar = SYMBOLS.get(symbol);
            Team team = new Team(color, false, symbolChar);
            teams.put(team.getUniqueId(), team);
            orderedTeams.add(team);

            if (j == VALID_COLORS.size() - 1) {
                j = 0;
                symbol++;
            } else {
                j++;
            }
        }
    }

    public void updateTeams() {
        EngineGameConfiguration configuration = gameHandler.getGameConfiguration();
        EngineConfigurationTeams configurationTeams = configuration.getTeams();
        if (!hasTeams()) {
            return;
        }

        int slot = configuration.getSlots();
        int teamSize = configurationTeams.getTeamSize();
        int teamCount = slot / teamSize;

        if (teamCount > teams.size()) {
            int symbol = teams.size() / VALID_COLORS.size();
            int j = teams.size() % VALID_COLORS.size();
            for (int i = teams.size(); i < teamCount; i++) {
                ChatColor color = VALID_COLORS.get(j);
                String symbolChar = SYMBOLS.get(symbol);
                Team team = new Team(color, false, symbolChar);
                teams.put(team.getUniqueId(), team);
                orderedTeams.add(team);

                if (j == VALID_COLORS.size() - 1) {
                    j = 0;
                    symbol++;
                } else {
                    j++;
                }
            }
        }

        if (teams.size() > teamCount) {
            List<Team> toRemove = teams.values().stream()
                    .sorted(Comparator.comparingInt(o -> o.getMembers().size()))
                    .limit(teams.size() - teamCount)
                    .toList();
            for (Team team : toRemove) {
                for (TeamMember member : team.getMembers()) {
                    GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(member.getUniqueId());
                    gameProfile.setTeam(null);
                    gameProfile.refreshHotbar();
                }
                teams.remove(team.getUniqueId());
                orderedTeams.remove(team);
            }
        }
    }

    public void startTeamTask() {
        if (hasTeams()) {
            new TeamTask(this);
        }
    }
}
