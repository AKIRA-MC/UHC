package fr.akiramc.uhc.game.start.task.teleport;

import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.scenario.list.MysteryTeamsScenario;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.plate.EngineProfilePlate;
import fr.akiramc.uhc.game.team.Team;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LoadPlayersTask extends BukkitRunnable {
    private final GameEngine gameEngine;

    private final boolean instantStart;
    private final int initialSize;
    private final List<UUID> remaining;
    private int done = 0;

    public LoadPlayersTask(GameEngine gameEngine, boolean instantStart) {
        this.runTaskTimer(gameEngine, 0, 1);

        this.gameEngine = gameEngine;
        this.instantStart = instantStart;

        MysteryTeamsScenario mysteryTeamsScenario = gameEngine.getGameHandler().getScenarioHandler().getEnabledScenario(MysteryTeamsScenario.class);

        if (gameEngine.getGameHandler().getTeamHandler().hasTeams() && mysteryTeamsScenario == null) {
            this.initialSize = (int) gameEngine.getGameHandler().getTeamHandler().getTeams()
                    .stream().filter(Team::isAlive).count();
        } else {
            this.initialSize = gameEngine.getGameHandler().getPlayers().size();
        }
        this.remaining = new ArrayList<>(gameEngine.getGameHandler().getPlayers());
    }

    @Override
    public void run() {
        if (this.remaining.isEmpty()) {
            Bukkit.getScheduler().runTaskLater(gameEngine, () -> new TeleportPlayersTask(gameEngine, instantStart), instantStart ? 1 : 40);
            this.cancel();
            return;
        }
        UUID uuid = this.remaining.removeFirst();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(uuid);
        if (profile == null) {
            return;
        }

        int radius = gameEngine.getGameHandler().getGameConfiguration().getBorder().getInitialBorder() - 75;
        double n = 6.283185307179586 - 6.283185307179586 / initialSize * this.done;
        double x = radius * Math.cos(n);
        double z = radius * Math.sin(n);
        Location location = new Location(gameEngine.getWorldHandler().getGameWorld(), x, 175, z);

        Team team = profile.getTeam();
        MysteryTeamsScenario mysteryTeamsScenario = gameEngine.getGameHandler().getScenarioHandler().getEnabledScenario(MysteryTeamsScenario.class);
        if (team == null || team.getPlate() == null || mysteryTeamsScenario != null) {
            EngineProfilePlate plate = new EngineProfilePlate(location);
            profile.setPlate(plate);
            plate.create();

            if (team != null) {
                team.setPlate(plate);
            }

            this.done++;
        } else {
            profile.setPlate(team.getPlate());
        }

        Title.sendActionBar("§8» §6§lPréparation§f en cours §7(§e" + done + "§7/§e" + initialSize + "§7) §8«");
    }
}
