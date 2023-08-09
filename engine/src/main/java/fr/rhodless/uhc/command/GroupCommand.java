package fr.rhodless.uhc.command;

import fr.rhodless.bukkit.command.annotations.MainCommand;
import fr.rhodless.bukkit.command.annotations.Param;
import fr.rhodless.bukkit.command.annotations.SubCommand;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.bukkit.util.nms.Title;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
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
