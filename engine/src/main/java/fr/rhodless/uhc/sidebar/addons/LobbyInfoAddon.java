package fr.rhodless.uhc.sidebar.addons;

import fr.rhodless.bukkit.scoreboard.sidebar.Sidebar;
import fr.rhodless.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.rhodless.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.rhodless.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.GameHandler;
import fr.rhodless.uhc.profile.info.GameProfile;
import org.bukkit.ChatColor;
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

                        if (gameHandler.getHost() == null) return ChatColor.RED + "Aucun";
                        GameProfile host = GameAPI.getProfileHandler().getProfile(gameHandler.getHost());
                        if (host == null) return ChatColor.RED + "Aucun";

                        return ChatColor.GOLD + host.getName();
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Joueurs") {
                    @Override
                    public String getValue() {
                        return ChatColor.YELLOW.toString() + GameAPI.getGameHandler().getPlayers().size() + ChatColor.DARK_GRAY +
                                "/" + ChatColor.YELLOW + GameAPI.getGameHandler().getGameConfiguration().getSlots();
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Jeu", ChatColor.GREEN + GameAPI.getModuleHandler().getCurrentModule().getName())
        );
    }
}
