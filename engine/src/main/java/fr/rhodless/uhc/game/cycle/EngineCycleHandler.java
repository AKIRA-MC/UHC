package fr.rhodless.uhc.game.cycle;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.module.Module;
import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.game.EngineGameHandler;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
@Setter
@RequiredArgsConstructor
public class EngineCycleHandler implements CycleHandler {
    private final EngineGameHandler gameHandler;

    private CycleState cycleState;
    private CycleState toEdit;

    @Override
    public void startCycleRunnable() {
        int cycleTimer = gameHandler.getGameConfiguration().getTimers().getCycleTimer();
        new BukkitRunnable() {
            @Override
            public void run() {
                if (toEdit != null && toEdit.equals(CycleState.DAY)) onNight();
                else onDay();
            }
        }.runTaskTimer(GameAPI.getPlugin(), cycleTimer * 40L, cycleTimer * 40L);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (toEdit != null && toEdit.equals(CycleState.NIGHT)) onDay();
                else onNight();
            }
        }.runTaskTimer(GameAPI.getPlugin(), cycleTimer * 20L, cycleTimer * 40L);
    }

    @Override
    public void onNight() {
        setCycleState(CycleState.NIGHT);
        Bukkit.broadcastMessage("§9§l┃ §9§lNuit §8» §fLa nuit tombe.");

        Module module = GameAPI.getModuleHandler().getCurrentModule();
        module.onNight();

        for (Player player : Bukkit.getOnlinePlayers()) {
            GameProfile profile = GameAPI.getProfileHandler().getProfile(player);

            if (profile.getRole() != null) {
                profile.getRole().onNight(profile.getPlayer());
            }
        }
        GameAPI.getWorldHandler().getGameWorld().setTime(14000);
    }

    @Override
    public void onDay() {
        setCycleState(CycleState.DAY);
        Bukkit.broadcastMessage("§e§l┃ §e§lJour §8» §fLe jour se lève.");

        Module module = GameAPI.getModuleHandler().getCurrentModule();
        module.onDay();

        for (Player player : Bukkit.getOnlinePlayers()) {
            GameProfile profile = GameAPI.getProfileHandler().getProfile(player);

            if (profile.getRole() != null) {
                profile.getRole().onDay(profile.getPlayer());
            }
        }
        GameAPI.getWorldHandler().getGameWorld().setTime(0);
    }

    public void changeNextCycle(CycleState cycleState) {
        this.toEdit = cycleState;
    }
}
