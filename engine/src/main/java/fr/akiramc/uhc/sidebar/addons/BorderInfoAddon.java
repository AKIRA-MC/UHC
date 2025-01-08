package fr.akiramc.uhc.sidebar.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.RegularSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SimpleSidebarEntry;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.Module;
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
                new SimpleSidebarEntry(sidebar, "Bordure") {
                    @Override
                    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
                        ChatColor color = gameEngine.getModuleHandler().getCurrentModule().getScoreboardDarkColor();
                        return color + "┃ §f§lBordure";
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Taille") {
                    @Override
                    public String getValue() {
                        String border = BORDER_SIZE_FORMAT.format(gameEngine.getWorldHandler().getGameWorld().getWorldBorder().getSize() / 2);
                        if (!border.contains(".")) {
                            border += ".0";
                        }
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        return module.getScoreboardLightColor() + ChatColor.BOLD.toString() + "± " + module.getScoreboardLightColor() + border;
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Centre") {
                    @Override
                    public String getValueFor(Player player) {
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        return module.getScoreboardLightColor() + gameEngine.getProfileHandler().getProfile(player).getArrowString(
                                new Location(gameEngine.getWorldHandler().getGameWorld(), 0, 100, 0));
                    }
                }
        );
    }
}
