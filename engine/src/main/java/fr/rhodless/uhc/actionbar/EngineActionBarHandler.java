package fr.rhodless.uhc.actionbar;

import com.google.common.collect.Sets;
import fr.rhodless.uhc.GameEngine;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class EngineActionBarHandler implements ActionBarHandler {
    private final GameEngine gameEngine;

    private final Map<UUID, Set<ActionBarValue>> actionBarValues = new ConcurrentHashMap<>();

    public EngineActionBarHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
    }

    @Override
    public void addActionBarValue(Player player, ActionBarValue actionBarValue) {
        if (actionBarValues.containsKey(player.getUniqueId())) {
            Set<ActionBarValue> values = this.actionBarValues.get(player.getUniqueId());

            values.removeIf(actionBarValue1 -> actionBarValue1.getId().equals(actionBarValue.getId()));
            values.add(actionBarValue);

            actionBarValues.put(player.getUniqueId(), values);
        } else {
            actionBarValues.put(player.getUniqueId(), Sets.newConcurrentHashSet());
            actionBarValues.get(player.getUniqueId()).add(actionBarValue);
        }
    }

    @Override
    public Set<ActionBarValue> getActionBarValues(Player player) {
        if (!actionBarValues.containsKey(player.getUniqueId())) return Sets.newConcurrentHashSet();

        return actionBarValues.get(player.getUniqueId());
    }

    @Override
    public void removeActionBarValue(Player player, String id) {
        if (actionBarValues.containsKey(player.getUniqueId())) {
            actionBarValues.get(player.getUniqueId()).removeIf(actionBarValue -> actionBarValue.getId().equals(id));
        }
    }

    @Override
    public String getFinalRender(Player player) {
        if (!actionBarValues.containsKey(player.getUniqueId())) return "";

        StringBuilder stringBuilder = new StringBuilder();
        List<ActionBarValue> actionBarSorted = new ArrayList<>(this.actionBarValues.get(player.getUniqueId()));
        actionBarSorted.sort(Comparator.comparing(ActionBarValue::getName));

        for (ActionBarValue actionBarValue : actionBarSorted) {
            if (!actionBarValue.isPermanent() && System.currentTimeMillis() - actionBarValue.getTime() > 10 * 1000) {
                removeActionBarValue(player, actionBarValue.getId());
                continue;
            }

            if (!stringBuilder.toString().equals("")) {
                stringBuilder.append(" §8▎ ");
            }
            stringBuilder.append("§6");
            if (!actionBarValue.getName().equals("")) {
                stringBuilder.append(actionBarValue.getName()).append("§8: ");
            }
            stringBuilder.append("§f");
            stringBuilder.append(actionBarValue.getValue());
        }

        return stringBuilder.toString();
    }
}
