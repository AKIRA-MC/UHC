package fr.akiramc.uhc.actionbar;

import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.RestrictionType;
import fr.akiramc.uhc.module.power.defaults.*;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class ActionBarTask extends BukkitRunnable {
    private final GameEngine gameEngine;
    private final ActionBarHandler actionBarHandler;

    public ActionBarTask(GameEngine gameEngine, ActionBarHandler actionBarHandler) {
        this.gameEngine = gameEngine;
        this.actionBarHandler = actionBarHandler;

        this.runTaskTimer(gameEngine, 0, 2);
    }

    @Override
    public void run() {
        for (UUID uuid : gameEngine.getGameHandler().getPlayers()) {
            if (Bukkit.getPlayer(uuid) != null) {
                Player player = Bukkit.getPlayer(uuid);
                this.checkActionBar(player);
            }
        }
    }

    private void checkActionBar(Player player) {
        this.handlePlayerActionBarPowers(player);

        String finalRender = actionBarHandler.getFinalRender(player);
        if (!finalRender.isEmpty()) {
            Title.sendActionBar(player, finalRender);
        }
    }

    private void handlePlayerActionBarPowers(Player player) {
        for (ActionBarValue actionBarValue : actionBarHandler.getActionBarValues(player)) {
            if (actionBarValue.getId().startsWith("power_cooldown_")) {
                actionBarHandler.removeActionBarValue(player, actionBarValue.getId());
            }
        }

        List<ActionBarValue> actionBarValues = this.getPowerActionBarValues(player);
        for (ActionBarValue actionBarValue : actionBarValues) {
            actionBarHandler.addActionBarValue(player, actionBarValue);
        }
    }

    private List<ActionBarValue> getPowerActionBarValues(Player player) {
        ItemStack item = player.getItemInHand();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        Role role = profile.getRole();

        if (role == null || role.getPowers().isEmpty() || item == null) {
            return Collections.emptyList();
        }

        List<ActionBarValue> actionBarValues = new ArrayList<>();
        for (Power power : role.getPowers()) {
            if (!(power instanceof ItemPower itemPower) || !itemPower.isShowCooldown()) {
                continue;
            }

            boolean doubloon = role.getPowers().stream()
                    .filter(targetPower -> !targetPower.equals(power))
                    .anyMatch(targetPower -> targetPower.getPowerName().equals(power.getPowerName()));

            if (itemPower.isSimilar(item)) {
                ActionBarValue actionBarValue = this.getActionBarValueFromPower(power, role, doubloon);
                if (actionBarValue != null) {
                    actionBarValues.add(actionBarValue);
                }
            }
        }

        return actionBarValues;
    }

    public ActionBarValue getActionBarValueFromPower(Power power, Role role, boolean doubloon) {
        String color = power.getColor().toString() + ChatColor.BOLD;
        String value;

        if (power.hasRestriction(RestrictionType.USES) && power.getUses() >= power.getMaxUses()) {
            value = "§cAucune utilisation";
        } else if (power.hasRestriction(RestrictionType.COOLDOWN) && power.getCooldown().getCooldown() > 0) {
            value = color + TimeUtil.compactedDuration(power.getCooldown().getCooldown() * 1000L);
        } else if (power.hasRestriction(RestrictionType.COOLDOWN) || power.hasRestriction(RestrictionType.USES)) {
            value = "§aUtilisable";
        } else {
            return null;
        }

        if (power.hasRestriction(RestrictionType.USES) && power.getUses() < power.getMaxUses()) {
            value += " §7(" + power.getColor() + power.getUses() + "§7/" + power.getColor() + power.getMaxUses() + "§7)";
        }

        return new ActionBarValue("power_cooldown_" + UUID.randomUUID(), doubloon ? getClickTypeFromPower(power, role) : power.getPowerName(), value);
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
            if (itemPower.isOnlySneaking()) {
                clickType += " §8(§eSneak§8)";
            }
        }

        return clickType;
    }
}