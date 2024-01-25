package fr.akiramc.uhc.sidebar.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.timer.Timers;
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
                new KeyValueSidebarEntry(sidebar, "Kills") {
                    @Override
                    public String getValueFor(Player player) {
                        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);

                        return ChatColor.DARK_GREEN.toString() + profile.getKills() + " " + ChatColor.GRAY + "(" + ChatColor.DARK_GREEN +
                                profile.getAssists() + ChatColor.GRAY + ")" + ChatColor.DARK_GREEN;
                    }
                },
                new KeyValueSidebarEntry(sidebar, "PvP") {
                    @Override
                    public String getValueFor(Player player) {
                        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
                        Timers pvpTimer = Timers.PVP;

                        if (profile.getRole() == null) {
                            return !pvpTimer.isLoading() ? ChatColor.GREEN + "Activé" : ChatColor.DARK_AQUA +
                                    TimeUtil.niceTime(pvpTimer.getCustomTimer().getTimer());
                        } else {
                            return null;
                        }
                    }
                });
    }
}
