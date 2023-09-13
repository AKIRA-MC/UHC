package fr.akiramc.uhc.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.menu.impl.blacklist.BlacklistMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.blacklist.ClientProfileBlacklist;
import fr.akiramc.shared.profile.modules.blacklist.ProfileBlacklist;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
@MainCommand(displayName = "Liste noire", names = {"blacklist"}, description = "Permet de gérer la liste noire", helpCommand = "help")
public class BlacklistCommand {

    private final GameEngine gameEngine;

    @SubCommand(names = "add", description = "Permet d'ajouter un joueur à la liste noire")
    public void add(Player sender, @Param(name = "joueur", shouldTabCompletePlayers = true) String target, @Param(name = "raison", wildcard = true) String reason) {
        if (!GameAPI.getProfileHandler().getProfile(sender).isMainHost()) {
            sender.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }


        ProfileHandler profileHandler = API.getProfileHandler();
        Profile targetProfile = profileHandler.loadProfile(target);

        if (targetProfile == null) {
            sender.sendMessage(CC.error("Impossible de charger le profil de ce joueur."));
            return;
        }

        Profile profile = profileHandler.getProfile(target);
        ProfileBlacklist blacklist = new ClientProfileBlacklist(targetProfile.getUniqueId(), reason, System.currentTimeMillis());
        profile.getBlacklists().addBlacklist(blacklist);
        profileHandler.saveProfile(profile);
    }

    @SubCommand(names = "remove", description = "Permet de retirer un joueur de la liste noire")
    public void remove(Player sender, @Param(name = "joueur") String target) {
        if (!GameAPI.getProfileHandler().getProfile(sender).isMainHost()) {
            sender.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        ProfileHandler profileHandler = API.getProfileHandler();
        Profile targetProfile = profileHandler.loadProfile(target);

        if (targetProfile == null) {
            sender.sendMessage(CC.error("Impossible de charger le profil de ce joueur."));
            return;
        }

        Profile profile = profileHandler.getProfile(target);
        ProfileBlacklist blacklist = profile.getBlacklists().getBlacklist(targetProfile.getUniqueId());

        if (blacklist == null) {
            sender.sendMessage(CC.error("Ce joueur n'est pas dans la liste noire."));
            return;
        }

        profile.getBlacklists().deleteBlacklist(blacklist);
        profileHandler.saveProfile(profile);
    }

    @SubCommand(names = "list", description = "Permet de lister les joueurs dans la liste noire")
    public void list(Player sender) {
        if (!GameAPI.getProfileHandler().getProfile(sender).isMainHost()) {
            sender.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new BlacklistMenu());
    }

}
