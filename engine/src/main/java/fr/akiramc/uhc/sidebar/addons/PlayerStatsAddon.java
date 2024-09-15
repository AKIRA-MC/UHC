package fr.akiramc.uhc.sidebar.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SimpleSidebarEntry;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.module.Module;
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
                new SimpleSidebarEntry(sidebar, "Durée") {
                    @Override
                    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
                        return "§6┃ §f§lDurée §f(§6" + TimeUtil.niceTimeOM(gameEngine.getGameHandler().getDuration()) + "§f)";
                    }
                },
                new KeyValueSidebarEntry(sidebar, "PvP") {
                    @Override
                    public String getValueFor(Player player) {
                        int pvpTimer = Timers.PVP.getCustomTimer().getTimer();
                        if (pvpTimer <= 0) {
                            return null;
                        }

                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        return module.getSecondaryColor().toString() + TimeUtil.niceTimeOM(pvpTimer);
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Bordure") {
                    @Override
                    public String getValueFor(Player player) {
                        int borderTimer = Timers.BORDER.getCustomTimer().getTimer();
                        if (borderTimer <= 0) {
                            return null;
                        }

                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        return module.getSecondaryColor().toString() + TimeUtil.niceTimeOM(borderTimer);
                    }
                }
        );
    }
}
