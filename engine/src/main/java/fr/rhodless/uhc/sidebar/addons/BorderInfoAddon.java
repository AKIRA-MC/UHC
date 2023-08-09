package fr.rhodless.uhc.sidebar.addons;

import fr.rhodless.bukkit.scoreboard.sidebar.Sidebar;
import fr.rhodless.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.rhodless.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.rhodless.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.rhodless.uhc.GameAPI;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.List;


public class BorderInfoAddon extends SidebarAddon {
    private static final DecimalFormat BORDER_SIZE_FORMAT = new DecimalFormat("##.#");

    public BorderInfoAddon(JavaPlugin plugin) {
        super(plugin, "BorderInfo");
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> list) {
        return Arrays.asList(
                new KeyValueSidebarEntry(sidebar, "Bordure") {
                    @Override
                    public String getValue() {
                        String border = BORDER_SIZE_FORMAT.format(GameAPI.getWorldHandler().getGameWorld().getWorldBorder().getSize() / 2);
                        if (!border.contains(".")) {
                            border += ".0";
                        }
                        return ChatColor.LIGHT_PURPLE + "±" + border;
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Centre") {
                    @Override
                    public String getValueFor(Player player) {
                        return ChatColor.RED + GameAPI.getProfileHandler().getProfile(player).getArrowAndDistanceToLocation(
                                new Location(GameAPI.getWorldHandler().getGameWorld(), 0, 100, 0));
                    }
                }
        );
    }
}
