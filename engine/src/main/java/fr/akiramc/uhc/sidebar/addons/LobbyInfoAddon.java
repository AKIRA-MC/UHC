package fr.akiramc.uhc.sidebar.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.RegularSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SimpleSidebarEntry;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.game.configuration.GameConfiguration;
import fr.akiramc.uhc.game.configuration.list.ConfigurationTeams;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class LobbyInfoAddon extends SidebarAddon {
    private final GameEngine gameEngine;

    public LobbyInfoAddon(GameEngine gameEngine) {
        super(gameEngine, "LobbyInfo");
        this.gameEngine = gameEngine;
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> list) {
        return Arrays.asList(
                new SimpleSidebarEntry(sidebar, "Durée") {
                    @Override
                    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
                        return "§6┃ §f§lInformations";
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Host") {
                    @Override
                    public String getValue() {
                        GameHandler gameHandler = gameEngine.getGameHandler();

                        if (gameHandler.getHost() == null) {
                            return ChatColor.RED + "Aucun";
                        }

                        GameProfile host = gameEngine.getProfileHandler().getProfile(gameHandler.getHost());
                        if (host == null) {
                            return ChatColor.RED + "Aucun";
                        }

                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        return module.getSecondaryColor() + host.getName();
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Joueurs") {
                    @Override
                    public String getValueFor(Player player) {
                        GameHandler gameHandler = gameEngine.getGameHandler();

                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        return module.getSecondaryColor().toString() + gameHandler.getPlayers().size() + ChatColor.DARK_GRAY +
                                "/" + module.getSecondaryColor() + gameHandler.getGameConfiguration().getSlots();
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Équipe") {
                    @Override
                    public String getValueFor(Player player) {
                        GameHandler gameHandler = gameEngine.getGameHandler();
                        GameConfiguration configuration = gameHandler.getGameConfiguration();
                        ConfigurationTeams teams = configuration.getTeams();

                        if (teams.getTeamSize() <= 1) {
                            return null;
                        }

                        return ChatColor.RED + "To" + teams.getTeamSize();
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Jeu") {
                    @Override
                    public String getValueFor(Player player) {
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        return module.getSecondaryColor() + gameEngine.getModuleHandler().getCurrentModule().getName();
                    }
                }
        );
    }
}
