package fr.akiramc.uhc.minigame;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.minigame.command.DuelCommand;

public class MatchHandler {
    private final GameEngine gameEngine;

    public MatchHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommands(new DuelCommand(gameEngine));
    }
}
