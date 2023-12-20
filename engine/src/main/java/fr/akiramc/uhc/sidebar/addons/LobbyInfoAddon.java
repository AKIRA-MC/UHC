package fr.akiramc.uhc.sidebar.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;

public class LobbyInfoAddon extends SidebarAddon {
    public LobbyInfoAddon(JavaPlugin plugin) {
        super(plugin, "LobbyInfo");
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> list) {
        return Arrays.asList(
                new KeyValueSidebarEntry(sidebar, "Host") {
                    @Override
                    public String getValue() {
                        GameHandler gameHandler = GameAPI.getGameHandler();

                        if (gameHandler.getHost() == null)
                            return ChatColor.RED + "Aucun";
                        GameProfile host = GameAPI.getProfileHandler().getProfile(gameHandler.getHost());
                        if (host == null)
                            return ChatColor.RED + "Aucun";

                        return ChatColor.GOLD + host.getName();
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Joueurs") {
                    @Override
                    public String getValueFor(Player player) {
                        GameHandler gameHandler = GameAPI.getGameHandler();

                        return ChatColor.YELLOW.toString() + gameHandler.getPlayers().size() + ChatColor.DARK_GRAY +
                                "/" + ChatColor.YELLOW + gameHandler.getGameConfiguration().getSlots();
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Jeu") {
                    @Override
                    public String getValueFor(Player player) {
                        return ChatColor.GREEN + GameAPI.getModuleHandler().getCurrentModule().getName();
                    }
                }
        );
    }
}
