package fr.akiramc.uhc.game.cycle;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.CycleChangeEvent;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

@Getter
@Setter
public class EngineCycleHandler implements CycleHandler {
    private final GameEngine gameEngine;
    private final EngineGameHandler gameHandler;

    private CycleState cycleState;
    private CycleState toEdit;

    public EngineCycleHandler(GameEngine gameEngine, EngineGameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;
    }

    public void startCycleTask() {
        int cycleTimer = gameHandler.getGameConfiguration().getTimers().getCycleTimer();
        new BukkitRunnable() {
            @Override
            public void run() {
                if (toEdit != null && toEdit.equals(CycleState.DAY)) {
                    onNight();
                } else {
                    onDay();
                }
            }
        }.runTaskTimer(gameEngine, cycleTimer * 40L, cycleTimer * 40L);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (toEdit != null && toEdit.equals(CycleState.NIGHT)) {
                    onDay();
                } else {
                    onNight();
                }
            }
        }.runTaskTimer(gameEngine, cycleTimer * 20L, cycleTimer * 40L);
    }

    @Override
    public void onNight() {
        CycleChangeEvent event = new CycleChangeEvent(CycleState.DAY, CycleState.NIGHT);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }

        setCycleState(CycleState.NIGHT);
        Bukkit.broadcastMessage("§9§l┃ §9§lNuit §8» §fLa nuit tombe.");

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        module.onNight();

        for (Player player : Bukkit.getOnlinePlayers()) {
            GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
            Role role = profile.getRole();

            if (role != null) {
                role.onNight(profile.getPlayer());
            }
        }
        gameEngine.getWorldHandler().getGameWorld().setTime(14000);
    }

    @Override
    public void onDay() {
        CycleChangeEvent event = new CycleChangeEvent(CycleState.NIGHT, CycleState.DAY);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }

        setCycleState(CycleState.DAY);
        Bukkit.broadcastMessage("§e§l┃ §e§lJour §8» §fLe jour se lève.");

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        module.onDay();

        for (Player player : Bukkit.getOnlinePlayers()) {
            GameProfile profile = gameEngine.getProfileHandler().getProfile(player);

            if (profile.getRole() != null) {
                profile.getRole().onDay(profile.getPlayer());
            }
        }
        gameEngine.getWorldHandler().getGameWorld().setTime(0);
    }
}
