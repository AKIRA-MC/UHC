package fr.akiramc.uhc.help;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.help.command.AskHelpCommand;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EngineHelpHandler implements HelpHandler {
    private final GameEngine gameEngine;

    public Map<String, Help> helps = new HashMap<>();

    public EngineHelpHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new AskHelpCommand(gameEngine));
    }

    @Override
    public Collection<Help> getHelps() {
        return helps.values();
    }

    @Override
    public Help getHelp(String reportId) {
        return helps.get(reportId);
    }

    @Override
    public String addHelp(Help help) {
        String reportId = UUID.randomUUID().toString().substring(0, 6);

        helps.put(reportId, help);

        return reportId;
    }

    @Override
    public boolean canReport(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        for (Help help : this.getHelps()) {
            if (!help.getProfile().equals(profile)) {
                continue;
            }

            long time = help.getTime();
            if (System.currentTimeMillis() - time < 30000L) {
                return false;
            }
        }

        return true;
    }
}
