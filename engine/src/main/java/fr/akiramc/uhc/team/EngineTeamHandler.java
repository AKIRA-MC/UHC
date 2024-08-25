package fr.akiramc.uhc.team;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.EngineGameConfiguration;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.configuration.list.EngineConfigurationTeams;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.utils.ColorUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;

import java.util.*;

@Getter
@Setter
@RequiredArgsConstructor
public class EngineTeamHandler implements TeamHandler {
    private static final Map<Integer, String> SYMBOLS = new HashMap<>() {{
        put(0, "");
        put(1, "✪");
        put(2, "✿");
        put(3, "❆");
        put(4, "❤");
        put(5, "♾");
    }};

    private final GameEngine gameEngine;
    private final EngineGameHandler gameHandler;
    private final Map<UUID, EngineTeam> teams = new HashMap<>();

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
            teams.remove(team.getUniqueId());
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
        for (int i = 0; i < teamCount; i++) {
            ChatColor color = ChatColor.values()[(i + symbol) % 15];
            String name = ColorUtils.getNameByColor(color);
            EngineTeam team = new EngineTeam(teams.size(), name, color, ColorUtils.getDyeByColor(color), SYMBOLS.get((i + symbol) / 15), false);
            teams.put(team.getUniqueId(), team);

            if (i % 15 == 0) {
                symbol++;
            }
        }
    }
}
