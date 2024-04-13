package fr.akiramc.uhc.game.group;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.group.command.GroupCommand;
import fr.akiramc.uhc.profile.info.GameProfile;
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
            private int i = 0;

            @Override
            public void run() {
                groupsList.clear();
                List<UUID> players = new ArrayList<>(gameHandler.getPlayers());

                for (UUID uuid : players) {
                    Player player = Bukkit.getPlayer(uuid);

                    if (player == null || getGroup(uuid) != null)
                        continue;

                    EngineGroup group = new EngineGroup();
                    group.getPlayersList().add(uuid);

                    for (UUID uuid2 : players) {
                        Player player2 = Bukkit.getPlayer(uuid2);
                        if (group.getPlayersList().contains(uuid2) || player2 == null)
                            continue;

                        if (player.getUniqueId().equals(player2.getUniqueId()) || !player.getWorld().getName().equals(player2.getWorld().getName()))
                            continue;

                        if (player.getLocation().distance(player2.getLocation()) <= groupDistance) {
                            group.getPlayersList().add(uuid2);
                        }
                    }
                    groupsList.add(group);
                }

                if (++i % 1200 == 0) {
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
        for (Player player : Bukkit.getOnlinePlayers()) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!profile.getStaff().isStaff()) {
                continue;
            }

            for (Group group : groupsList) {
                if (groupSize >= group.getPlayers().size()) {
                    continue;
                }

                List<String> players = new ArrayList<>();
                for (UUID uuid2 : group.getPlayers()) {
                    GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(uuid2);
                    players.add(gameProfile.getName());
                }

                player.sendMessage(CC.prefix("§6" + group.getPlayers().size() + "§f joueurs dans le groupe §8(§a" +
                        String.join("§7,§a ", players) + "§8)"));
            }
        }
    }
}
