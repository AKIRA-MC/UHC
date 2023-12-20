package fr.akiramc.uhc.game.group;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.game.EngineGameHandler;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.function.Predicate;

@Getter
@Setter
@RequiredArgsConstructor
public class EngineGroupHandler implements GroupHandler {

    private final EngineGameHandler engineGameHandler;
    private final List<EngineGroup> groups = new ArrayList<>();
    private final List<EngineGroupParameter> parameters = new ArrayList<>();
    private int groupSize = 5;
    private int groupDistance = 30;

    @Override
    public void startGroupRunnable() {
        new BukkitRunnable() {

            @Override
            public void run() {

            }
        }.runTaskTimer(engineGameHandler.getGameEngine(), 20L, 20L);
    }

    @Override
    public void alertGroup() {
        Bukkit.getOnlinePlayers().forEach(player ->
                Title.sendTitle(player, 10, 50, 10, "§c" + CC.UNICODE_CAUTION + " Groupes de " +
                        GameAPI.getGameHandler().getGroupHandler().getGroupSize() + " " + CC.UNICODE_CAUTION, "§cVeuillez respecter les groupes")
        );
    }

    @Override
    public boolean isAutomaticGroup() {
        return engineGameHandler.getGameConfiguration().isAutomaticGroup();
    }

    @Override
    public void setAutomaticGroup(boolean automaticGroup) {
        engineGameHandler.getGameConfiguration().setAutomaticGroup(automaticGroup);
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

    @Override
    public Collection<Group> getGroups() {
        return Collections.unmodifiableCollection(groups);
    }

    @Override
    public Group getGroup(Player player) {
        return getGroup(player.getUniqueId());
    }

    @Override
    public Group getGroup(UUID uniqueId) {
        for (EngineGroup group : groups) {
            if (group.getPlayers().contains(uniqueId)) {
                return group;
            }
        }
        return null;
    }
}
