package fr.akiramc.uhc.game.group.command;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.group.Group;
import fr.akiramc.uhc.game.group.GroupHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.util.Random;
import fr.akiramc.uhc.utils.GlobalUtils;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.Collection;
import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(displayName = "Groupes", names = {"group", "groupe", "groupes", "groups"},
        description = "Permet de gérer les groupes", helpCommand = "help")
public class GroupCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = "set", description = "Permet de définir la limite")
    public void setGroup(Player sender, @Param(name = "nombre") int nombre) {
        if (!GameAPI.getProfileHandler().getProfile(sender).hasHostAccess()) {
            sender.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        int min = 2;
        int max = 10;

        if (nombre < min || nombre > max) {
            sender.sendMessage(CC.error("Vous devez définir un nombre entre " + min + " et " + max + "."));
            return;
        }

        sender.sendMessage(CC.prefix("§fVous avez défini la limite des groupes à §d" + nombre + "§f."));
        GameAPI.getGameHandler().getGroupHandler().setGroupSize(nombre);
        GameAPI.getGameHandler().getGroupHandler().alertGroup();
    }

    @SubCommand(names = "alert", description = "Permet d'alerter les joueurs")
    public void alertGroup(Player sender) {
        if (!GameAPI.getProfileHandler().getProfile(sender).hasHostAccess()) {
            sender.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        GameAPI.getGameHandler().getGroupHandler().alertGroup();
    }

    @SubCommand(names = "info", description = "Permet de voir la limite")
    public void infoGroup(Player sender) {
        if (!GameAPI.getProfileHandler().getProfile(sender).hasHostAccess()) {
            sender.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        sender.sendMessage(CC.prefix("§fLa limite des groupes est de §e" + GameAPI.getGameHandler().getGroupHandler().getGroupSize() + "§f."));
    }

    @SubCommand(names = "disperse", description = "Permet de disperser le groupe")
    public void disperseGroup(Player sender, @Param(name = "joueur") Player target) {
        if (!GameAPI.getProfileHandler().getProfile(sender).hasHostAccess()) {
            sender.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        GameHandler gameHandler = gameEngine.getGameHandler();
        GroupHandler groupHandler = gameHandler.getGroupHandler();
        int groupSize = groupHandler.getGroupSize();

        Group group = groupHandler.getGroup(target);

        if(group == null){
            sender.sendMessage(CC.error("Ce joueur n'est pas dans un groupe."));
            return;
        }

        Collection<UUID> players = group.getPlayers();
        int groupSizeOfPlayers = players.size();

        if (groupSize >= groupSizeOfPlayers) {
            sender.sendMessage(CC.error("Il semblerait que vous ne pouvez pas disperser ce group."));
            return;
        }

        for (UUID uuid : players) {
            Player player = Bukkit.getPlayer(uuid);

            if (player == null) {
                continue;
            }

            randomTeleportation(player);
            player.sendMessage(CC.prefix("Vous avez été §adispersé§f sur un emplacement §daléatoire§f sur la carte."));
        }

        sender.sendMessage(CC.prefix("Vous avez dispersé §a" + target.getName() + "§f et son §dgroupe§f sur la carte."));
    }

    @SubCommand(names = "distance", description = "Permet de changer la distance de détection")
    public void distanceGroup(Player sender, @Param(name = "nombre") int number) {
        if (!GameAPI.getProfileHandler().getProfile(sender).hasHostAccess()) {
            sender.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        GameHandler gameHandler = gameEngine.getGameHandler();
        GroupHandler groupHandler = gameHandler.getGroupHandler();

        int min = 15;
        int max = 30;

        if (number < min || number > max) {
            sender.sendMessage(CC.error("Vous devez définir un nombre entre " + min + " et " + max + "."));
            return;
        }

        groupHandler.setGroupDistance(number);
        sender.sendMessage(CC.prefix("§fVous avez défini la distance de détection à §d" + number + "§f."));
    }

    private void randomTeleportation(Player player) {
        World uhcWorld = GameAPI.getWorldHandler().getGameWorld();
        int worldBorderSize = (int) (uhcWorld.getWorldBorder().getSize() / 4);

        int randX = (int) (Random.random() * worldBorderSize);
        int randZ = (int) (Random.random() * worldBorderSize);

        Block block = uhcWorld.getBlockAt(randX, 50, randZ);
        int y = GlobalUtils.getHighestBlockYAt(block) + 1;

        Location randomLocation = new Location(uhcWorld, randX, y, randZ);
        player.teleport(randomLocation);
        GameAPI.getProfileHandler().getProfile(player).addDamageInvulnerability(EntityDamageEvent.DamageCause.FALL, 5);
    }
}
