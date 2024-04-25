package fr.akiramc.uhc.sidebar.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class PlayerStatsAddon extends SidebarAddon {
    private final GameEngine gameEngine;

    public PlayerStatsAddon(GameEngine gameEngine) {
        super(gameEngine, "PlayerStats");
        this.gameEngine = gameEngine;
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> list) {
        return Arrays.asList(
                new KeyValueSidebarEntry(sidebar, "Durée") {
                    @Override
                    public String getValue() {
                        return ChatColor.GOLD + TimeUtil.niceTimeOM(gameEngine.getGameHandler().getDuration());
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Kills") {
                    @Override
                    public String getValueFor(Player player) {
                        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
                        if (profile.getKills() == 0) {
                            return null;
                        }

                        return ChatColor.YELLOW.toString() + profile.getKills() + " " + ChatColor.DARK_GRAY + "(" + ChatColor.YELLOW +
                                profile.getAssists() + ChatColor.DARK_GRAY + ")" + ChatColor.YELLOW;
                    }
                }
        );
    }
}
