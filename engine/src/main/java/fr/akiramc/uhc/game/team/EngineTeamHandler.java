package fr.akiramc.uhc.game.team;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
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
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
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

    public static final Map<String, List<Pattern>> BANNER_PATTERNS = new HashMap<>() {{
        put("", new ArrayList<>());

        put("❤", Arrays.asList(
                new Pattern(DyeColor.WHITE, PatternType.CIRCLE_MIDDLE)
        ));

        put("✪", Arrays.asList(
                new Pattern(DyeColor.WHITE, PatternType.FLOWER)
        ));

        put("✱", Arrays.asList(
                new Pattern(DyeColor.BLUE, PatternType.SQUARE_BOTTOM_LEFT),
                new Pattern(DyeColor.BLUE, PatternType.SQUARE_BOTTOM_RIGHT),
                new Pattern(DyeColor.BLUE, PatternType.SQUARE_TOP_LEFT),
                new Pattern(DyeColor.BLUE, PatternType.SQUARE_TOP_RIGHT),
                new Pattern(DyeColor.WHITE, PatternType.CROSS),
                new Pattern(DyeColor.WHITE, PatternType.STRAIGHT_CROSS)
        ));

        put("✿", Arrays.asList(
                new Pattern(DyeColor.MAGENTA, PatternType.FLOWER),
                new Pattern(DyeColor.PINK, PatternType.RHOMBUS_MIDDLE),
                new Pattern(DyeColor.GREEN, PatternType.STRIPE_BOTTOM)
        ));

        put("✦", Arrays.asList(
                new Pattern(DyeColor.CYAN, PatternType.CROSS),
                new Pattern(DyeColor.LIGHT_BLUE, PatternType.RHOMBUS_MIDDLE),
                new Pattern(DyeColor.WHITE, PatternType.BORDER)
        ));

        put("✸", Arrays.asList(
                new Pattern(DyeColor.ORANGE, PatternType.STRAIGHT_CROSS),
                new Pattern(DyeColor.YELLOW, PatternType.CROSS),
                new Pattern(DyeColor.RED, PatternType.RHOMBUS_MIDDLE),
                new Pattern(DyeColor.WHITE, PatternType.CIRCLE_MIDDLE)
        ));

        put("❂", Arrays.asList(
                new Pattern(DyeColor.PURPLE, PatternType.FLOWER),
                new Pattern(DyeColor.MAGENTA, PatternType.RHOMBUS_MIDDLE),
                new Pattern(DyeColor.PINK, PatternType.CIRCLE_MIDDLE),
                new Pattern(DyeColor.WHITE, PatternType.CURLY_BORDER)
        ));

        put("✥", Arrays.asList(
                new Pattern(DyeColor.GRAY, PatternType.RHOMBUS_MIDDLE),
                new Pattern(DyeColor.GRAY, PatternType.TRIANGLE_TOP),
                new Pattern(DyeColor.GRAY, PatternType.TRIANGLE_BOTTOM),
                new Pattern(DyeColor.WHITE, PatternType.TRIANGLES_TOP),
                new Pattern(DyeColor.BLACK, PatternType.BORDER)
        ));
    }};

    private final GameEngine gameEngine;
    private final EngineGameHandler gameHandler;
    private final Map<String, Team> teams = new HashMap<>();

    public EngineTeamHandler(GameEngine gameEngine, EngineGameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new TeamCommands(gameEngine));
    }

    @Override
    public Team getTeam(String id) {
        return teams.get(id);
    }

    @Override
    public Collection<Team> getTeams() {
        return Collections.unmodifiableCollection(teams.values());
    }

    public void addTeam(Team team) {
        teams.put(team.getId(), team);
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
            for (GameProfile member : team.getMembers()) {
                member.setTeam(null);
                member.setOriginalTeam(null);
            }
        }
        teams.clear();

        if (gameHandler.getGameState() != GameState.WAITING) {
            return;
        }

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(onlinePlayer);
            gameProfile.refreshHotbar();
        }
    }

    @Override
    public int getAliveTeams() {
        return (int) teams.values().stream()
                .filter(Team::isAlive)
                .count();
    }

    public void refreshTeams() {
        for (Team team : teams.values()) {
            if (team.isInvisible()) {
                continue;
            }

            for (GameProfile member : team.getMembers()) {
                member.setTeam(null);
            }
        }
        teams.clear();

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
            teams.put(team.getId(), team);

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
                teams.put(team.getId(), team);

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
                for (GameProfile member : team.getMembers()) {
                    GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(member.getUniqueId());
                    gameProfile.setTeam(null);
                    gameProfile.setOriginalTeam(null);
                    gameProfile.refreshHotbar();
                }
                teams.remove(team.getId());
            }
        }
    }

    public List<Pattern> getPatterns(Team team) {
        return BANNER_PATTERNS.getOrDefault(team.getSymbol(), new ArrayList<>());
    }

    public void startTeamTask() {
        if (hasTeams()) {
            new TeamTask(this);
        }
    }
}
