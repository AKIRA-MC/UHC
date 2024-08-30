package fr.akiramc.uhc.game.group;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.group.command.GroupCommand;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.ProfileAlert;
import fr.akiramc.uhc.profile.info.alert.impl.GroupSizeAlert;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.function.Predicate;

@Getter
@Setter
public class EngineGroupHandler implements GroupHandler {
    private final GameEngine gameEngine;
    private final EngineGameHandler gameHandler;

    private final List<EngineGroup> groupsList = new ArrayList<>();
    private final List<EngineGroupParameter> parameters = new ArrayList<>();

    private int groupSize = 5;
    private int groupDistance = 30;

    public EngineGroupHandler(GameEngine gameEngine, EngineGameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommandWithSubCommands(new GroupCommand(gameEngine));
        commandHandler.registerCommands(new GroupCommand(gameEngine));
    }

    @Override
    public void startGroupTask() {
        new BukkitRunnable() {
            private int tickCount = 0;

            @Override
            public void run() {
                groupsList.clear();
                List<UUID> players = new ArrayList<>(gameHandler.getPlayers());

                for (UUID uuid : players) {
                    Player player = Bukkit.getPlayer(uuid);
                    if (player == null || getGroup(uuid) != null) {
                        continue;
                    }

                    GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
                    if (gameProfile.getRecentlyDamagedPlayers().isEmpty()) {
                        continue;
                    }

                    EngineGroup group = new EngineGroup();
                    group.getPlayersList().add(uuid);
                    String playerWorldName = player.getWorld().getName();

                    players.stream()
                            .filter(uuid2 -> !uuid.equals(uuid2))
                            .filter(uuid2 -> {
                                Player player2 = Bukkit.getPlayer(uuid2);
                                if (player2 == null || group.getPlayersList().contains(uuid2) || getGroup(uuid2) != null) {
                                    return false;
                                }

                                GameProfile gameProfile2 = gameEngine.getProfileHandler().getProfile(player2);
                                return playerWorldName.equals(player2.getWorld().getName()) &&
                                        gameProfile2.getRecentlyDamagedPlayers().isEmpty() &&
                                        player.getLocation().distance(player2.getLocation()) <= groupDistance;
                            })
                            .forEach(group.getPlayersList()::add);

                    groupsList.add(group);
                }

                if (++tickCount % 1200 == 0) {
                    tickCount = 0;
                    alertSpectators();
                }
            }
        }.runTaskTimer(gameEngine, 0, 1);
    }

    @Override
    public void alertGroup() {
        Bukkit.getOnlinePlayers().forEach(player -> Title.sendTitle(player, 10, 50, 10, "§c" + CC.UNICODE_CAUTION + " Groupes de " +
                gameEngine.getGameHandler().getGroupHandler().getGroupSize() + " " + CC.UNICODE_CAUTION, "§cVeuillez respecter les groupes")
        );
    }

    @Override
    public boolean isAutomaticGroup() {
        return gameHandler.getGameConfiguration().isAutomaticGroup();
    }

    @Override
    public void setAutomaticGroup(boolean automaticGroup) {
        gameHandler.getGameConfiguration().setAutomaticGroup(automaticGroup);
    }

    @Override
    public Collection<GroupParameter> getGroupParameters() {
        return Collections.unmodifiableCollection(parameters);
    }

    @Override
    public void registerParameter(GroupParameter parameter) {
        this.parameters.add((EngineGroupParameter) parameter);
    }

    @Override
    public void registerParameter(int groups, Predicate<?> predicate) {
        this.parameters.add(new EngineGroupParameter(groups, predicate));
    }

    public Collection<Group> getGroups() {
        return Collections.unmodifiableCollection(groupsList);
    }

    @Override
    public Group getGroup(Player player) {
        return getGroup(player.getUniqueId());
    }

    @Override
    public Group getGroup(UUID uniqueId) {
        for (EngineGroup group : groupsList) {
            if (group.getPlayers().contains(uniqueId)) {
                return group;
            }
        }
        return null;
    }

    @Override
    public void alertSpectators() {
        for (EngineGroup group : groupsList) {
            if (groupSize >= group.getPlayersList().size()) {
                continue;
            }

            for (int i = 0; i < group.getPlayersList().size(); i++) {
                UUID uniqueId = group.getPlayersList().get(i);

                GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(uniqueId);
                ProfileAlert alert = gameProfile.getAlert();

                alert.handleAlert(GroupSizeAlert.class, i != 0, group);
            }
        }
    }
}
