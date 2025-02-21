package fr.akiramc.uhc.team;

import org.bukkit.scheduler.BukkitRunnable;

public class TeamTask extends BukkitRunnable {
    private final EngineTeamHandler teamHandler;

    public TeamTask(EngineTeamHandler teamHandler) {
        this.teamHandler = teamHandler;

        this.runTaskTimer(teamHandler.getGameEngine(), 0, 5);
    }

    @Override
    public void run() {
        for (Team team : teamHandler.getTeams()) {
            if (!team.isInvisible()) {
                team.refreshViews();
            }
        }
    }
}
