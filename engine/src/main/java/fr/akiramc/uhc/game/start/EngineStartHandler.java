package fr.akiramc.uhc.game.start;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.impl.uhc.UHCMode;
import fr.akiramc.shared.mode.price.ModePrice;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;
import fr.akiramc.uhc.GameAPI;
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
import fr.akiramc.uhc.module.event.ModuleEvent;
import fr.akiramc.uhc.nametag.impl.BundledGameAdapter;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.task.DisconnectTask;
import fr.akiramc.uhc.game.team.Team;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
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
    public void startProcess(boolean instantStart) {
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


        for (UUID player : GameAPI.getGameHandler().getPlayers()) {
            GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
            Team team = profile.getTeam();
            if (gameEngine.getGameHandler().getTeamHandler().hasTeams() && team == null) {
                Team newTeam = gameEngine.getGameHandler().getTeamHandler().getTeams().stream()
                        .filter(team1 -> {
                            int aliveMembers = (int) team1.getMembers().stream()
                                    .filter(GameProfile::isAlive)
                                    .count();
                            return aliveMembers < gameEngine.getGameHandler().getGameConfiguration().getTeams().getTeamSize();
                        })
                        .max((team1, team2) -> (int) (team1.getMembers().stream()
                                .filter(GameProfile::isAlive).count()
                                - team2.getMembers().stream()
                                .filter(GameProfile::isAlive).count()))
                        .orElse(null);
                if (newTeam != null) {
                    profile.setTeam(newTeam);
                    profile.setOriginalTeam(newTeam);
                }
            }
        }

        new LoadPlayersTask(gameEngine, instantStart);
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

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        gameHandler.getPlayingPlayers().clear();
        gameHandler.getPlayingPlayers().addAll(gameHandler.getPlayers());

        gameHandler.getEpisodeHandler().startEpisodeTask();
        if (module.hasRoles()) {
            gameHandler.getCycleHandler().startCycleTask();
            gameHandler.getGroupHandler().startGroupTask();
        }
        gameEngine.getActionBarHandler().startActionBarTask();
        gameHandler.getTeamHandler().startTeamTask();

        gameEngine.getModuleHandler().getCurrentModule().onStart();
        gameHandler.getGameEngine().getGameSidebarHandler().registerGameSidebar();

        List<ModuleEvent> moduleEvents = gameEngine.getModuleHandler().getEvents();
        for (ModuleEvent moduleEvent : moduleEvents) {
            int percentage = moduleEvent.getPercentage();
            double randomValue = Math.random() * 100;
            if (moduleEvent.isActive() && randomValue <= percentage) {
                moduleEvent.setWasEnabled(true);
                moduleEvent.onEnable(moduleEvent);
            }
        }

        // Call the event
        Bukkit.getPluginManager().callEvent(new GameStartEvent());
        BukkitAPI.getNametagHandler().registerAdapter(new BundledGameAdapter(gameEngine));

        API.getProfileHandler().loadProfile(gameHandler.getHost(), profile -> {
            if (profile == null) {
                return;
            }

            UHCMode mode = API.getModeHandler().getMode(module.getModeId());
            ModePrice modePrice = mode.getPrice();
            if (modePrice.isEnable()) {
                modePrice.getType().removeCredit(profile, mode);
            }
        });

        // other stuff
        new GameTask(gameEngine, gameHandler);
        new TickTask(gameEngine, gameHandler);

        this.setStarting(false);
        gameHandler.setGameState(GameState.PLAYING);
        gameHandler.setTotalPlayers(gameHandler.getPlayers().size());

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

        new DisconnectTask(gameHandler.getGameEngine());

        TextComponent rulesComponent = new TextComponent(CC.prefix("§eRègles et détails de la partie. §6[§e§lClique§e - ➲§6]", CC.UHC_PREFIX));
        rulesComponent.setHoverEvent(CC.hover("§eCliquez pour voir les règles et détails de la partie."));
        rulesComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/rules"));
        Bukkit.spigot().broadcast(rulesComponent);

        TextComponent scenarioComponent = new TextComponent(CC.prefix("§eDocument du mode de jeu. §3[§b§lClique§b - ➲§3]", CC.UHC_PREFIX));
        scenarioComponent.setHoverEvent(CC.hover("§eCliquez pour voir le document du mode de jeu."));
        scenarioComponent.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, module.getDocumentURL()));
        Bukkit.spigot().broadcast(scenarioComponent);

        Bukkit.broadcastMessage(CC.prefix("§fVous êtes §ainvincible §fpendant §e30 secondes.", CC.UHC_PREFIX));

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            Title.sendTitle(onlinePlayer, 10, 40, 10, "§8» §6§LUHC §8«", "§eBonne chance !");
        }

        gameHandler.setStartTime(System.currentTimeMillis());
    }
}
