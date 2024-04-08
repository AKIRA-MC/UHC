package fr.akiramc.uhc.game.group;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;
import java.util.function.Predicate;

public interface GroupHandler {
    void startGroupTask();

    void alertGroup();

    boolean isAutomaticGroup();

    void setAutomaticGroup(boolean automaticGroup);

    int getGroupDistance();

    void setGroupDistance(int groupDistance);

    int getGroupSize();

    void setGroupSize(int groups);

    Collection<GroupParameter> getGroupParameters();

    void registerParameter(GroupParameter parameter);

    void registerParameter(int groups, Predicate<?> predicate);

    Collection<Group> getGroups();

    Group getGroup(Player player);

    Group getGroup(UUID uniqueId);

    void alertSpectators();
}
