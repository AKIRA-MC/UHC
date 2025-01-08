package fr.akiramc.uhc.team;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.EngineGameConfiguration;
import fr.akiramc.uhc.game.configuration.list.EngineConfigurationTeams;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.team.command.TeamCommands;
import fr.akiramc.uhc.utils.ColorUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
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
            DARK_GREEN, DARK_AQUA, DARK_PURPLE, GOLD, BLUE, GREEN, AQUA, RED, LIGHT_PURPLE, YELLOW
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
    private final Map<UUID, EngineTeam> teams = new HashMap<>();
    private final List<EngineTeam> orderedTeams = new ArrayList<>();

    private int aliveTeams = 0;

    public EngineTeamHandler(GameEngine gameEngine, EngineGameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new TeamCommands(gameEngine));

        new Scheduler.Builder().asTimerTask(20).asTask(() -> {
            int tempAliveTeams = 0;
            for (EngineTeam value : teams.values()) {
                boolean match = value.getMembers().stream().map(uuid -> gameEngine.getProfileHandler().getProfile(uuid)).anyMatch(EngineGameProfile::isAlive);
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

    @Override
    public Team createTeam(String name, ChatColor color, String symbol, boolean invisible) {
        EngineTeam team = new EngineTeam(teams.size(), name, color, ColorUtils.getDyeByColor(color), symbol, invisible);
        teams.put(team.getUniqueId(), team);
        return team;
    }

    @Override
    public boolean hasTeams() {
        EngineConfigurationTeams configurationTeams = gameHandler.getGameConfiguration().getTeams();
        return configurationTeams.getTeamSize() > 1;
    }

    public void refreshTeams() {
        for (EngineTeam team : teams.values()) {
            if (team.isInvisible()) {
                continue;
            }

            for (UUID uuid : team.getMembers()) {
                GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(uuid);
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
            String name = ColorUtils.getAllNamesByColor(color);
            String symbolChar = SYMBOLS.get(symbol);
            EngineTeam team = new EngineTeam(teams.size(), name, color, ColorUtils.getDyeByColor(color), symbolChar, false);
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
                String name = ColorUtils.getAllNamesByColor(color);
                String symbolChar = SYMBOLS.get(symbol);
                EngineTeam team = new EngineTeam(teams.size(), name, color, ColorUtils.getDyeByColor(color), symbolChar, false);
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
            List<EngineTeam> toRemove = teams.values().stream()
                    .sorted(Comparator.comparingInt(o -> o.getMembers().size()))
                    .limit(teams.size() - teamCount)
                    .toList();
            for (EngineTeam team : toRemove) {
                for (UUID uuid : team.getMembers()) {
                    GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(uuid);
                    gameProfile.setTeam(null);
                    gameProfile.refreshHotbar();
                }
                teams.remove(team.getUniqueId());
                orderedTeams.remove(team);
            }
        }
    }
}
