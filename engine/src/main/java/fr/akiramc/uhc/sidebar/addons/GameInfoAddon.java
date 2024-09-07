package fr.akiramc.uhc.sidebar.addons;

import fr.akiramc.bukkit.scoreboard.sidebar.Sidebar;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.KeyValueSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.RegularSidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SidebarEntry;
import fr.akiramc.bukkit.scoreboard.sidebar.entries.SimpleSidebarEntry;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class GameInfoAddon extends SidebarAddon {
    private final GameEngine gameEngine;

    public GameInfoAddon(GameEngine gameEngine) {
        super(gameEngine, "GameInfo");
        this.gameEngine = gameEngine;
    }

    @Override
    public Iterable<? extends SidebarEntry> registerEntries(Sidebar sidebar, List<SidebarEntry> list) {
        return Arrays.asList(
                new SimpleSidebarEntry(sidebar, "Informations") {
                    @Override
                    public String getLine(Player player, List<String> slots, int position, int remainingSize) {
                        return "§6┃ §f§lInformations    ";
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Groupes") {
                    @Override
                    public String getValue() {
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        return module.getSecondaryColor().toString() + gameEngine.getGameHandler().getGroupHandler().getGroupSize();
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Joueurs") {
                    @Override
                    public String getValueFor(Player player) {
                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        int normalAmount = gameEngine.getGameHandler().getPlayers().size();

                        int overridePlayerCount = module.getOverridePlayerCount(player);
                        return module.getSecondaryColor().toString() + (overridePlayerCount == -1 ? normalAmount : overridePlayerCount);
                    }
                },
                new KeyValueSidebarEntry(sidebar, "Kills") {
                    @Override
                    public String getValueFor(Player player) {
                        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
                        if (profile.getKills() == 0) {
                            return null;
                        }

                        Module module = gameEngine.getModuleHandler().getCurrentModule();
                        return module.getSecondaryColor().toString() + profile.getKills();
                    }
                }
        );
    }
}
