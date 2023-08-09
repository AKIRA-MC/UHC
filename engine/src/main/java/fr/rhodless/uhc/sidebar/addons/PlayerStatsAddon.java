package fr.rhodless.uhc.sidebar.addons;

import fr.rhodless.bukkit.scoreboard.sidebar.Sidebar;
import fr.rhodless.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.rhodless.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.rhodless.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.rhodless.shared.util.TimeUtil;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.timer.Timers;
import fr.rhodless.uhc.profile.info.GameProfile;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;


public class PlayerStatsAddon extends SidebarAddon {
    public PlayerStatsAddon(JavaPlugin plugin) {
        super(plugin, "PlayerStats");
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> list) {
        return Arrays.asList(
                new KeyValueSidebarEntry(sidebar, "Kills") {
                    @Override
                    public String getValueFor(Player player) {
                        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);

                        return ChatColor.DARK_GREEN.toString() + profile.getKills() + " " + ChatColor.DARK_GRAY + "(" + ChatColor.DARK_GREEN +
                                profile.getAssists() + ChatColor.DARK_GRAY + ")" + ChatColor.DARK_GREEN;
                    }
                },
                new KeyValueSidebarEntry(sidebar, "PvP") {
                    @Override
                    public String getValueFor(Player player) {
                        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
                        Timers pvpTimer = Timers.PVP;

                        if (profile.getRole() == null) {
                            return !pvpTimer.isLoading() ? ChatColor.GREEN + "Activé" : ChatColor.AQUA + TimeUtil.niceTime(pvpTimer.getCustomTimer().getTimer());
                        } else {
                            return null;
                        }
                    }
                });
    }
}
