package fr.akiramc.uhc.game.group;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.game.EngineGameHandler;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;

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
    public void alertGroup() {
        Bukkit.getOnlinePlayers().forEach(player ->
                Title.sendTitle(player, 10, 50, 10, "§c" + CC.UNICODE_CAUTION + " Groupes de " + GameAPI.getGameHandler().getGroupHandler().getGroups() + " " + CC.UNICODE_CAUTION, "§cVeuillez respecter les groupes")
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


}
