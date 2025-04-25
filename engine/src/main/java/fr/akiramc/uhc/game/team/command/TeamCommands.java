package fr.akiramc.uhc.game.team.command;

import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.list.ConfigurationTeams;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.game.team.Team;
import fr.akiramc.uhc.game.team.TeamMember;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class TeamCommands {
    private final GameEngine gameEngine;

    @Command(names = {"teamcoords", "tc", "teamcoordinates"})
    public void teamCoord(Player player) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
        if (gameProfile.getTeam() == null) {
            player.sendMessage(CC.prefix("§cVous n'êtes pas dans une équipe.", CC.UHC_PREFIX));
            return;
        }

        if (gameEngine.getGameHandler().getGameState() != GameState.PLAYING) {
            player.sendMessage(CC.prefix("§cVous ne pouvez pas utiliser cette commande en dehors de la partie.", CC.UHC_PREFIX));
            return;
        }

        Team team = gameProfile.getTeam();
        Location location = player.getLocation();
        String message = CC.prefix("§6Coordonnées§f de " + team.getPrefix() + player.getName() + " §8» §a" + location.getBlockX() + "§8, §a" + location.getBlockY()
                + "§8, §a" + location.getBlockZ(), CC.UHC_PREFIX);
        for (TeamMember member : team.getMembers()) {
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
        ConfigurationTeams configurationTeams = gameEngine.getGameHandler().getGameConfiguration().getTeams();
        if (gameProfile.getTeam() == null) {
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

        Team team = gameProfile.getTeam();
        player.openInventory(team.getInventory());
    }
}
