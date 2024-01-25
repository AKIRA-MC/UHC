package fr.akiramc.uhc.game.blacklist.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.menu.impl.blacklist.BlacklistMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.blacklist.ClientProfileBlacklist;
import fr.akiramc.shared.profile.modules.blacklist.ProfileBlacklist;
import fr.akiramc.shared.server.bukkit.impl.uhc.ClientUHCBlacklist;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
@MainCommand(displayName = "Liste noire", names = {"blacklist"}, description = "Permet de gérer la liste noire", helpCommand = "help")
public class BlacklistCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = "add", description = "Blacklist un joueur")
    public void add(Player sender,
                    @Param(name = "joueur", completePlayers = true) String target,
                    @Param(name = "raison", wildcard = true) String reason) {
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

        Profile profile = profileHandler.getProfile(sender.getUniqueId());
        long executedAt = System.currentTimeMillis();
        gameEngine.getGameHandler().getBlacklistHandler().addBlacklist(new ClientUHCBlacklist(targetProfile.getUniqueId(), reason, executedAt));
        profile.getBlacklists().addBlacklist(new ClientProfileBlacklist(targetProfile.getUniqueId(), reason, executedAt));
        profileHandler.saveProfile(profile);

        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(targetProfile.getUniqueId());
        if (gameProfile != null) {
            if (gameEngine.getGameHandler().getGameState() != GameState.PLAYING && !gameProfile.isAlive()) {
                Player targetPlayer = gameProfile.getPlayer();
                if (targetPlayer != null) {
                    targetPlayer.kickPlayer("Vous avez été blacklist de ce serveur.");
                }
            }
        }

        sender.sendMessage(CC.prefix("Vous avez ajouté §a" + targetProfile.getName() + " §fà votre liste noire."));
    }

    @SubCommand(names = "remove", description = "Un-blacklist un joueur")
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

        Profile profile = profileHandler.getProfile(sender.getUniqueId());
        ProfileBlacklist blacklist = profile.getBlacklists().getBlacklist(targetProfile.getUniqueId());

        if (blacklist == null) {
            sender.sendMessage(CC.error("Ce joueur n'est pas dans la liste noire."));
            return;
        }

        profile.getBlacklists().deleteBlacklist(blacklist);
        gameEngine.getGameHandler().getBlacklistHandler().removeBlacklist(blacklist.getUniqueId());
        profileHandler.saveProfile(profile);

        sender.sendMessage(CC.prefix("Vous avez retiré §c" + targetProfile.getName() + " §fde votre liste noire."));
    }

    @SubCommand(names = "list", description = "Liste des blacklistés")
    public void list(Player sender) {
        if (!GameAPI.getProfileHandler().getProfile(sender).isMainHost()) {
            sender.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        API.getExecutorService().execute(() -> {
            Profile profile = API.getProfileHandler().getProfile(sender.getUniqueId());
            Guild guild = profile.getGuild();
            if (guild == null && profile.getGuildId() != null) {
                guild = API.getGuildHandler().loadGuildSync(profile.getGuildId());
            }

            Guild finalGuild = guild;
            Bukkit.getScheduler().runTask(gameEngine, () -> BukkitAPI.getMenuHandler().openMenu(sender, new BlacklistMenu(finalGuild)));
        });
    }
}
