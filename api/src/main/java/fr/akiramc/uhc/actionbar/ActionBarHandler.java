package fr.akiramc.uhc.actionbar;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Set;

public interface ActionBarHandler {
    void addActionBarValue(Player player, ActionBarValue actionBarValue);

    void removeActionBarValue(Player player, String id);

    Collection<ActionBarValue> getActionBarValues(Player player);

    String getFinalRender(Player player);

    void startActionBarTask();
}
