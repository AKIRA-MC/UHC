package fr.rhodless.uhc.actionbar;

import com.google.common.collect.Sets;
import fr.rhodless.bukkit.util.nms.Title;
import fr.rhodless.shared.util.TimeUtil;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.GameHandler;
import fr.rhodless.uhc.module.power.Power;
import fr.rhodless.uhc.module.power.RestrictionType;
import fr.rhodless.uhc.module.power.defaults.*;
import fr.rhodless.uhc.module.role.Role;
import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.utils.GlobalUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Set;
import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class ActionBarTask extends BukkitRunnable {
    private final GameHandler gameHandler;

    public ActionBarTask(GameHandler gameHandler) {
        this.gameHandler = gameHandler;

        this.runTaskTimerAsynchronously(GameAPI.getPlugin(), 0, 2);
    }

    @Override
    public void run() {
        for (UUID uuid : gameHandler.getPlayers()) {
            if (Bukkit.getPlayer(uuid) != null) {
                Player player = Bukkit.getPlayer(uuid);
                this.checkActionBar(player);
            }
        }
    }

    private void checkActionBar(Player player) {
        this.handlePlayerActionBarPowers(player);

        ActionBarHandler actionBarHandler = GameAPI.getActionBarHandler();
        String finalRender = actionBarHandler.getFinalRender(player);
        if (!finalRender.isEmpty()) {
            Title.sendActionBar(player, actionBarHandler.getFinalRender(player));
        }
    }

    private void handlePlayerActionBarPowers(Player player) {
        ActionBarHandler actionBarHandler = GameAPI.getActionBarHandler();
        actionBarHandler.getActionBarValues(player).stream()
                .filter(value -> value.getId().startsWith("power_cooldown_"))
                .forEach(actionBarValue -> actionBarHandler.removeActionBarValue(player, actionBarValue.getId()));

        Set<ActionBarValue> actionBarValues = this.getPowerActionBarValues(player);
        for (ActionBarValue actionBarValue : actionBarValues) {
            actionBarHandler.addActionBarValue(player, actionBarValue);
        }
    }

    private Set<ActionBarValue> getPowerActionBarValues(Player player) {
        ItemStack item = player.getItemInHand();
        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        Role role = profile.getRole();

        if (role == null || role.getPowers().isEmpty() || item == null) {
            return Sets.newConcurrentHashSet();
        }

        Set<ActionBarValue> actionBarValues = Sets.newConcurrentHashSet();
        for (Power power : role.getPowers()) {
            if (!(power instanceof ItemPower itemPower)) {
                continue;
            }

            if (itemPower.isSimilar(item)) {
                ActionBarValue actionBarValue = this.getActionBarValueFromPower(power, role);
                if (actionBarValue != null) {
                    actionBarValues.add(actionBarValue);
                }
            }
        }

        return actionBarValues;
    }


    public ActionBarValue getActionBarValueFromPower(Power power, Role role) {
        String name = this.getClickTypeFromPower(power, role);
        String value;

        if (power.hasRestriction(RestrictionType.USES) && power.getUses() >= power.getMaxUses()) {
            value = "§cAucune utilisation";
        } else if (power.hasRestriction(RestrictionType.COOLDOWN) && power.getCooldown().getSeconds() > 0) {
            String progress = GlobalUtils.getProgressBar(power.getCooldownAmount() - power.getCooldown().getSeconds(), power.getCooldownAmount(), 15, '|', ChatColor.GREEN, ChatColor.GOLD, ChatColor.GRAY);
            String timer = TimeUtil.getReallyNiceTime2(power.getCooldown().getSeconds() * 1000L);
            value = "§8[" + progress + "§8] §f" + timer;
        } else {
            return null;
        }

        if (power.hasRestriction(RestrictionType.USES) && power.getUses() < power.getMaxUses()) {
            value += " §8(§e" + power.getUses() + "§8/§e" + power.getMaxUses() + "§8)";
        }

        return new ActionBarValue("power_cooldown_" + UUID.randomUUID(), name, value);
    }

    public String getClickTypeFromPower(Power power, Role role) {
        String clickType;
        if (power instanceof LeftClickPower || power instanceof LeftClickPlayerPower || power instanceof PlayerDamagePower) {
            clickType = "Clic-gauche";
        } else if (power instanceof RightClickPower || power instanceof RightClickPlayerPower) {
            clickType = "Clic-droit";
        } else {
            clickType = "Clic";
        }

        if (power instanceof ItemPower itemPower) {

            if (itemPower.onlyWorksWhileSneaking()) {
                clickType += " §8(§eSneak§8)";
            }
        }

        for (Power rolePower : role.getPowers()) {
            if (rolePower.getPowerName().equals(power.getPowerName())) {
                return "§e" + clickType;
            }
        }

        return "";
    }
}