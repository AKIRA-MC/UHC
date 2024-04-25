package fr.akiramc.uhc.sidebar.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.Module;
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
                new KeyValueSidebarEntry(sidebar, "Épisode") {
                    @Override
                    public String getValue() {
                        return ChatColor.GREEN + String.valueOf(gameEngine.getGameHandler().getEpisodeHandler().getEpisode());
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Joueurs") {
                    @Override
                    public String getValueFor(Player player) {
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        int normalAmount = gameEngine.getGameHandler().getPlayers().size();

                        int overridePlayerCount = module.getOverridePlayerCount(player);
                        return ChatColor.GOLD.toString() + (overridePlayerCount == -1 ? normalAmount : overridePlayerCount);
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Groupes") {
                    @Override
                    public String getValue() {
                        return ChatColor.YELLOW.toString() + gameEngine.getGameHandler().getGroupHandler().getGroupSize();
                    }
                }
        );
    }
}
