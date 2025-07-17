package fr.akiramc.uhc.sidebar;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarPriority;
import fr.akiramc.bukkit.scoreboard.sidebar.addons.SeparatorSidebarAddon;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.sidebar.addons.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;

public class GameSidebarHandler {
    private final GameEngine gameEngine;

    public GameSidebarHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        Bukkit.getScheduler().runTaskLater(gameEngine, this::registerLobbySidebar, 20L);
    }

    private void registerLobbySidebar() {
        World lobbyWorld = gameEngine.getGameHandler().getLobbyWorld();
        Sidebar lobbySidebar = BukkitAPI.getScoreboardHandler().getSidebar(lobbyWorld);
        lobbySidebar.registerAddon(new LobbyInfoAddon(gameEngine), SidebarPriority.FIRST);
        this.updateTitle();

        for (World world : Bukkit.getWorlds()) {
            BukkitAPI.getScoreboardHandler().setSidebarMirror(gameEngine.getWorldHandler().getGameWorld(), world);
        }
    }

    public void registerGameSidebar() {
        Sidebar uhcSidebar = BukkitAPI.getScoreboardHandler().getSidebar(gameEngine.getWorldHandler().getGameWorld());
        uhcSidebar.unregisterAddon(gameEngine);
        this.updateTitle();

        uhcSidebar.registerAddon(new GameInfoAddon(gameEngine), SidebarPriority.FIRST);
        SidebarAddon preModuleAddon = gameEngine.getModuleHandler().getCurrentModule().getPreModuleAddon();
        if (preModuleAddon != null) {
            uhcSidebar.registerAddon(preModuleAddon, SidebarPriority.FIRST);
        }
        uhcSidebar.registerAddon(new SeparatorSidebarAddon(gameEngine), SidebarPriority.TOP);

        uhcSidebar.registerAddon(new TimersInfoAddon(gameEngine), SidebarPriority.NORMAL);
        uhcSidebar.registerAddon(new ClassicLayoutAddon(gameEngine), SidebarPriority.NORMAL);
        SidebarAddon moduleAddon = gameEngine.getModuleHandler().getCurrentModule().getModuleAddon();
        if (moduleAddon != null) {
            uhcSidebar.registerAddon(moduleAddon, SidebarPriority.NORMAL);
        }

        uhcSidebar.registerAddon(new BorderInfoAddon(gameEngine), SidebarPriority.LAST);

        for (World world : Bukkit.getWorlds()) {
            BukkitAPI.getScoreboardHandler().setSidebarMirror(gameEngine.getWorldHandler().getGameWorld(), world);
        }
    }

    public void updateTitle() {
        Sidebar lobbySidebar = BukkitAPI.getScoreboardHandler().getSidebar(gameEngine.getGameHandler().getLobbyWorld());
        Module module = gameEngine.getModuleHandler().getCurrentModule();
        if (module.hasRoles()) {
            lobbySidebar.updateTitle(module.getMainColor() + ChatColor.BOLD.toString() + module.getDisplayName());
        } else {
            lobbySidebar.updateTitle("§6§l☰ " + module.getMainColor() + ChatColor.BOLD + gameEngine.getGameHandler().getGameConfiguration().getName() + " §6§l☰");
        }
    }
}
