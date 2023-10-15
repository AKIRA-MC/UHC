package fr.akiramc.uhc.game.group;

import fr.akiramc.uhc.game.EngineGameHandler;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.*;
import java.util.function.Predicate;

@Getter
@Setter
@RequiredArgsConstructor
public class EngineGroupHandler implements GroupHandler {

    private final EngineGameHandler engineGameHandler;
    private int groups = 5;
    private int groupDistance = 30;

    private final List<EngineGroupParameter> parameters = new ArrayList<>();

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


}
