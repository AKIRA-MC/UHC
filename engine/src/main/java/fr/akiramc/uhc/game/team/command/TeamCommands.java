package fr.akiramc.uhc.game.team.command;

import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.configuration.list.ConfigurationTeams;
import fr.akiramc.uhc.game.scenario.list.MysteryTeamsScenario;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.game.team.Team;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.UUID;

@RequiredArgsConstructor
public class TeamCommands {
    private final GameEngine gameEngine;

    @Command(names = {"teamcoords", "tc", "teamcoordinates"})
    public void teamCoord(Player player) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);

        GameHandler gameHandler = gameEngine.getGameHandler();
        if (!gameHandler.getTeamHandler().hasTeams()) {
            player.sendMessage(CC.prefix("§cLes équipes ne sont pas activées.", CC.UHC_PREFIX));
            return;
        }

        Team team = gameProfile.getTeam();
        if (team == null) {
            player.sendMessage(CC.prefix("§cVous n'êtes pas dans une équipe.", CC.UHC_PREFIX));
            return;
        }

        MysteryTeamsScenario mysteryTeamsScenario = gameEngine.getGameHandler().getScenarioHandler().getEnabledScenario(MysteryTeamsScenario.class);
        if (mysteryTeamsScenario != null) {
            return;
        }

        if (gameEngine.getGameHandler().getGameState() != GameState.PLAYING) {
            player.sendMessage(CC.prefix("§cVous ne pouvez pas utiliser cette commande en dehors de la partie.", CC.UHC_PREFIX));
            return;
        }
        Location location = player.getLocation();
        String message = CC.prefix("§6Coordonnées§f de " + team.getPrefix() + player.getName() + " §8» §a" + location.getBlockX() + "§8, §a" + location.getBlockY()
                + "§8, §a" + location.getBlockZ(), CC.UHC_PREFIX);

        for (GameProfile member : team.getMembers()) {
            Player target = gameEngine.getServer().getPlayer(member.getUniqueId());
            if (target == null) {
                continue;
            }

            int distance = (int) player.getLocation().distance(target.getLocation());
            if (distance >= Integer.MAX_VALUE / 3) {
                distance = -1;
            }


            String distanceStr = distance == -1 ? "§c? blocs" : "§b" + distance + " blocs";
            target.sendMessage(message + " §8(" + distanceStr + "§8)");
        }
    }

    @Command(names = {"teaminv", "ti", "teaminventory"})
    public void teamInventory(Player player) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);

        GameHandler gameHandler = gameEngine.getGameHandler();
        if (!gameHandler.getTeamHandler().hasTeams()) {
            player.sendMessage(CC.prefix("§cLes équipes ne sont pas activées.", CC.UHC_PREFIX));
            return;
        }

        MysteryTeamsScenario mysteryTeamsScenario = gameEngine.getGameHandler().getScenarioHandler().getEnabledScenario(MysteryTeamsScenario.class);
        if (mysteryTeamsScenario != null) {
            return;
        }

        ConfigurationTeams configurationTeams = gameHandler.getGameConfiguration().getTeams();
        Team team = gameProfile.getTeam();
        if (team == null) {
            player.sendMessage(CC.prefix("§cVous n'êtes pas dans une équipe.", CC.UHC_PREFIX));
            return;
        }

        if (!configurationTeams.isInventory()) {
            player.sendMessage(CC.prefix("§cL'inventaire d'équipe est désactivé.", CC.UHC_PREFIX));
            return;
        }

        if (gameEngine.getGameHandler().getGameState() != GameState.PLAYING) {
            player.sendMessage(CC.prefix("§cVous ne pouvez pas utiliser cette commande en dehors de la partie.", CC.UHC_PREFIX));
            return;
        }

        player.openInventory(team.getInventory());
    }
}
