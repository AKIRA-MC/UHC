package fr.akiramc.uhc.command;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.uhc.GameAPI;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
@MainCommand(displayName = "Groupes", names = {"group", "groupe", "groupes", "groups"}, description = "Permet de gérer les groupes", helpCommand = "help")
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
        GameAPI.getGameHandler().getGameConfiguration().setGroups(nombre);
        this.alertGroup(sender);
    }

    @SubCommand(names = "alert", description = "Permet d'alerter les joueurs")
    public void alertGroup(Player sender) {
        if (!GameAPI.getProfileHandler().getProfile(sender).hasHostAccess()) {
            sender.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        Bukkit.getOnlinePlayers().forEach(player ->
                Title.sendTitle(player, 10, 50, 10, "§c" + CC.UNICODE_CAUTION + " Groupes de " + GameAPI.getGameHandler().getGameConfiguration().getGroups() + " " + CC.UNICODE_CAUTION, "§cVeuillez respecter les groupes")
        );
    }

    @SubCommand(names = "info", description = "Permet de voir la limite")
    public void infoGroup(Player sender) {
        if (!GameAPI.getProfileHandler().getProfile(sender).hasHostAccess()) {
            sender.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        sender.sendMessage(CC.prefix("§fLa limite des groupes est de §e" + GameAPI.getGameHandler().getGameConfiguration().getGroups() + "§f."));
    }
}
