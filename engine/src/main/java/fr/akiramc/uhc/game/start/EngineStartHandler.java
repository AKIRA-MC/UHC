package fr.akiramc.uhc.game.start;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.GameStartEvent;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.list.ConfigurationInventories;
import fr.akiramc.uhc.game.start.task.teleport.LoadPlayersTask;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.game.task.GameTask;
import fr.akiramc.uhc.game.task.TickTask;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.nametag.impl.BundledGameAdapter;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.task.DisconnectTask;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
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
            ProfileStaff staff = profile.getStaff();
            gameProfile.setSpectator(staff.isStaff());
            if (!staff.isStaff()) {
                gameHandler.getSpectators().add(waitingSpectator);
            }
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

        gameHandler.getPlayingPlayers().clear();
        gameHandler.getPlayingPlayers().addAll(gameHandler.getPlayers());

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

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        String prefix = module.getCommandPrefix();
        GameProfile gameProfile = gameHandler.getHostProfile();

        Bukkit.broadcastMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage(" §8» §6§lLa partie commence §7▪ §e§lBonne chance");
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("  §7■ §eHost: §3§l" + gameHandler.getHostProfile().getName());
        Bukkit.broadcastMessage("  §7■ §eJeu: §c§l" + module.getGameMode().getCustomName());
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("  §7[§6§l!§7] §f§lBesoin de plus d'informations ?");
        TextComponent textComponent = new TextComponent("  §8[§b§l▪ Commandes Utiles - Aide§8]");
        textComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{
                new TextComponent("§8┃ §7Commandes utiles & Aide:\n"),
                new TextComponent(" §8» §fRègles de la partie: §e/rules\n"),
                new TextComponent(" §8» §fComposition: §e/" + prefix + " compo\n"),
                new TextComponent(" §8» §fCouleurs: §e/" + prefix + " color\n"),
                new TextComponent(" §8» §fReset: §e/" + prefix + " reset\n"),
                new TextComponent(" §8» §fAide & Infos: §e/helpop §f& §e/aide"),
        }));
        Bukkit.spigot().broadcast(textComponent);
        Bukkit.broadcastMessage(" ");
        Bukkit.broadcastMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Title.sendTitle(onlinePlayer, 10, 40, 10, "§8» §6§LUHC §8«", "§eBonne chance !");
        }

        gameHandler.setStartTime(System.currentTimeMillis());
    }
}
