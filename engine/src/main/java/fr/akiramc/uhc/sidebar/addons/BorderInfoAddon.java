package fr.akiramc.uhc.sidebar.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.List;

public class BorderInfoAddon extends SidebarAddon {
    private static final DecimalFormat BORDER_SIZE_FORMAT = new DecimalFormat("##.#");

    private final GameEngine gameEngine;

    public BorderInfoAddon(GameEngine gameEngine) {
        super(gameEngine, "BorderInfo");
        this.gameEngine = gameEngine;
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> list) {
        return Arrays.asList(
                new KeyValueSidebarEntry(sidebar, "Bordure") {
                    @Override
                    public String getValue() {
                        String border = BORDER_SIZE_FORMAT.format(gameEngine.getWorldHandler().getGameWorld().getWorldBorder().getSize() / 2);
                        if (!border.contains(".")) {
                            border += ".0";
                        }
                        return ChatColor.GREEN + "±" + border;
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Centre") {
                    @Override
                    public String getValueFor(Player player) {
                        return ChatColor.RED + gameEngine.getProfileHandler().getProfile(player).getArrowString(
                                new Location(gameEngine.getWorldHandler().getGameWorld(), 0, 100, 0));
                    }
                }
        );
    }
}
