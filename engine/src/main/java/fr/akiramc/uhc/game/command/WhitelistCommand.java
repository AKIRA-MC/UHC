package fr.akiramc.uhc.game.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(displayName = "Whitelist", names = {"whitelist", "wl"}, helpCommand = "help", description = "Commandes de whitelist")
public class WhitelistCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = "add", description = "Ajouter un joueur", priority = 1)
    public void addToWhitelist(Player player, @Param(name = "joueurs...", completePlayers = true, wildcard = true) String target) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        for (String s : target.split(" ")) {
            if (gameEngine.getGameHandler().isWhitelisted(s)) {
                player.sendMessage(CC.error("Le joueur §4" + s + " §cest déjà whitelisté."));
                continue;
            }

            gameEngine.getGameHandler().getWhitelistedPlayers().add(s);
            player.sendMessage(CC.prefix("§fVous avez ajouté §a" + s + " §fà la whitelist."));
        }
    }

    @SubCommand(names = "remove", description = "Retirer un joueur", priority = 2)
    public void removeFromWhitelist(Player player, @Param(name = "joueur") String target) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        if (!gameEngine.getGameHandler().isWhitelisted(target)) {
            player.sendMessage(CC.error("Ce joueur n'est pas whitelisté."));
            return;
        }

        gameEngine.getGameHandler().getWhitelistedPlayers().removeIf(s -> s.equalsIgnoreCase(target));
        player.sendMessage(CC.prefix("§fVous avez retiré §a" + target + " §fde la whitelist."));
    }

    @SubCommand(names = "list", description = "Liste des joueurs whitelistés", priority = 4)
    public void whitelistStatus(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        List<String> whitelistedPlayers = gameEngine.getGameHandler().getWhitelistedPlayers();
        API.getExecutorService().execute(() -> {
            List<String> realNames = new ArrayList<>();

            whitelistedPlayers.forEach(s -> {
                UUID uuid = API.getProfileHandler().getUniqueId(s);
                if (uuid != null) {
                    realNames.add(API.getProfileHandler().getUsername(uuid));
                } else {
                    realNames.add(s);
                }
            });
            realNames.sort(String::compareToIgnoreCase);

            player.sendMessage("§8§m+---------------------------+");
            player.sendMessage(CC.prefix("§6§lWHITELIST §8(§a" + realNames.size() + "§7/§c" +
                    gameEngine.getGameHandler().getGameConfiguration().getSlots() + "§8)"));
            player.sendMessage(" ");

            if (realNames.isEmpty()) {
                player.sendMessage(" §8» §cAucun joueur whitelisté.");
                player.sendMessage("§8§m+---------------------------+");
                return;
            }
            StringBuilder builder = new StringBuilder();
            for (String realName : realNames) {
                if (!builder.isEmpty()) {
                    builder.append("§8, ");
                }

                boolean online = Bukkit.getPlayer(realName) != null;
                ChatColor color = online ? ChatColor.GREEN : ChatColor.RED;
                builder.append(color).append(realName);
            }
            player.sendMessage(" §8» " + builder);
            player.sendMessage("§8§m+---------------------------+");
        });
    }

    @SubCommand(names = "clear", description = "Vider la whitelist", priority = 5)
    public void clearWhitelist(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        gameEngine.getGameHandler().getWhitelistedPlayers().clear();
        player.sendMessage(CC.prefix("§fLa whitelist a été vidée avec §asuccès§f."));
    }

    @SubCommand(names = "off", description = "Whitelist off", priority = 6)
    public void disableWhitelist(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        if (gameEngine.getGameHandler().isPrivateServer()) {
            player.sendMessage(CC.error("Vous ne pouvez pas désactiver la whitelist sur un serveur privé."));
            return;
        }

        if (!gameEngine.getGameHandler().isWhitelist()) {
            player.sendMessage(CC.error("La whitelist est déjà désactivée."));
            return;
        }

        gameEngine.getGameHandler().setWhitelist(false);
        player.sendMessage(CC.prefix("§fLa §awhitelist §fa été §cdésactivée§f."));
    }

    @SubCommand(names = "on", description = "Whitelist on", priority = 7)
    public void enabledWhitelist(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
            return;
        }

        if (gameEngine.getGameHandler().isWhitelist()) {
            player.sendMessage(CC.error("La whitelist est déjà activée."));
            return;
        }

        gameEngine.getGameHandler().setWhitelist(false);
        player.sendMessage(CC.prefix("§fLa §awhitelist §fa été §aactivée."));
    }
}

