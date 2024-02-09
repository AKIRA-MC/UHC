package fr.akiramc.uhc.game.start;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.GameStartEvent;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.list.ConfigurationInventories;
import fr.akiramc.uhc.game.start.task.teleport.LoadPlayersTask;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.game.task.GameTask;
import fr.akiramc.uhc.game.task.TickTask;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.nametag.impl.BundledGameAdapter;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.task.DisconnectTask;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
@Setter
public class EngineStartHandler implements StartHandler {
    private final GameEngine gameEngine;
    private final EngineGameHandler gameHandler;

    private boolean starting;

    public EngineStartHandler(GameEngine gameEngine, EngineGameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;
    }

    @Override
    public void startProcess() {
        gameEngine.getWorldHandler().updateBorder();

        Bukkit.getOnlinePlayers().forEach(player -> gameEngine.getProfileHandler().getProfile(player).clearInventory());
        for (UUID waitingSpectator : gameHandler.getWaitingSpectators()) {
            GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(waitingSpectator);
            if (gameProfile.getPlayer() == null) {
                continue;
            }

            Profile profile = API.getProfileHandler().getProfile(gameProfile.getUniqueId());
            gameProfile.setSpectator(profile.getStaff().isStaff());
        }
        gameHandler.getWaitingSpectators().clear();

        new LoadPlayersTask(gameEngine);
        this.setStarting(true);
    }

    @Override
    public void startGame() {
        for (GameProfile profile : gameEngine.getProfileHandler().getProfiles()) {
            if (profile.getPlayer() != null && profile.getPlate() != null) {
                profile.getPlate().remove(profile.getPlayer());
                profile.setPlate(null);
            }
        }

        // Handles all the different start methods of the game
        Timers.handleStart(gameEngine, gameHandler);
        gameHandler.getEpisodeHandler().startEpisodeTask();
        gameHandler.getCycleHandler().startCycleTask();
        gameHandler.getGroupHandler().startGroupTask();
        gameEngine.getActionBarHandler().startActionBarTask();

        gameEngine.getModuleHandler().getCurrentModule().onStart();
        gameHandler.getGameEngine().getGameSidebarHandler().registerGameSidebar();

        // Call the event
        Bukkit.getPluginManager().callEvent(new GameStartEvent());
        BukkitAPI.getNametagHandler().registerAdapter(new BundledGameAdapter(gameEngine));

        // other stuff
        new GameTask(gameEngine, gameHandler);
        new TickTask(gameEngine, gameHandler);

        this.setStarting(false);
        gameHandler.setGameState(GameState.PLAYING);

        // give the starter inventory to everyone
        for (UUID uuid : gameHandler.getPlayers()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                continue;
            }

            GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
            profile.clearInventory();
            ConfigurationInventories inventories = gameHandler.getGameConfiguration().getInventories();
            player.getInventory().setContents(inventories.getStartInventory());
            player.getInventory().setArmorContents(inventories.getStartArmor());
        }
        gameHandler.getScenarioHandler().handleStart();

        // start the disconnect timer (10 minutes by default)
        new DisconnectTask(gameHandler.getGameEngine());

        Bukkit.broadcastMessage("§8§m+------------------------------------------------+");
        Bukkit.broadcastMessage(CC.prefix("§e§lCommandes §futiles de la §e§lpartie§f :"));
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(" §8» §fAjouter une couleur : §6/§ejjk add §7<joueur> <camp/role>");
        Bukkit.broadcastMessage(" §8» §fMenu des couleurs : §6/§ejjk color §7[joueur]");
        Bukkit.broadcastMessage(" §8» §fEnlever une couleur : §6/§ejjk reset §7<joueur>");
        Bukkit.broadcastMessage(" §8» §fPoser une question : §6/§ehelpop §7<message>");
        Bukkit.broadcastMessage(" §8» §fVoir les règles : §6/§erules");
        Bukkit.broadcastMessage("§8§m+------------------------------------------------+");

        Bukkit.broadcastMessage(CC.prefix("§fLa partie §acommence§f. Bonne chance à tous !"));

        gameHandler.setStartTime(System.currentTimeMillis());
    }
}
