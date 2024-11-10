package fr.akiramc.uhc.game.command;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.whitelist.EngineWhitelistAutoInfo;
import fr.akiramc.uhc.game.whitelist.EngineWhitelistHandler;
import fr.akiramc.uhc.game.whitelist.WhitelistHandler;
import fr.akiramc.uhc.game.whitelist.WhitelistPlayer;
import fr.akiramc.uhc.game.whitelist.auto.info.HostMCInfo;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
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
            player.sendMessage(CC.prefix("§cTu dois être l'hôte pour utiliser cette commande.", CC.UHC_PREFIX));
            return;
        }

        WhitelistHandler whitelistHandler = gameEngine.getGameHandler().getWhitelistHandler();
        player.sendMessage(CC.prefix("§fAjout de joueurs à la §6whitelist§f:", CC.UHC_PREFIX));
        for (String s : target.split(" ")) {
            if (whitelistHandler.isWhitelisted(s)) {
                player.sendMessage(" §7- §7(§6=§7) §e" + s);
                continue;
            }

            whitelistHandler.addWhitelisted(s, WhitelistPlayer.WhitelistState.MANUAL);
            player.sendMessage(" §7- §7(§a+§7) §e" + s);
        }
    }

    @SubCommand(names = "remove", description = "Retirer un joueur", priority = 2)
    public void removeFromWhitelist(Player player, @Param(name = "joueur") String target) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être l'hôte pour utiliser cette commande.", CC.UHC_PREFIX));
            return;
        }

        EngineWhitelistHandler whitelistHandler = gameEngine.getGameHandler().getWhitelistHandler();

        EngineWhitelistAutoInfo currentInfo = whitelistHandler.getWhitelistAutoInfo();
        boolean isWhitelisted = currentInfo.isEnable() ? whitelistHandler.isWhitelisted(target, WhitelistPlayer.WhitelistState.AUTOMATIC) : whitelistHandler.isWhitelisted(target);

        if (!isWhitelisted) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + target + " §cn'est pas whitelisté" + (currentInfo.isEnable() ? " par un joueur" : "") + ".", CC.UHC_PREFIX));
            return;
        }

        whitelistHandler.removeWhitelisted(target);
        player.sendMessage(CC.prefix("§fLe joueur §c" + target + " §fa été retiré de la whitelist.", CC.UHC_PREFIX));
    }

    @SubCommand(names = "list", description = "Liste des joueurs whitelistés", priority = 4)
    public void whitelistStatus(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être l'hôte pour utiliser cette commande.", CC.UHC_PREFIX));
            return;
        }

        WhitelistHandler whitelistHandler = gameEngine.getGameHandler().getWhitelistHandler();
        Collection<WhitelistPlayer> whitelistedPlayers = whitelistHandler.getWhitelistedPlayers();
        API.getExecutorService().execute(() -> {
            List<String> realNames = new ArrayList<>();

            whitelistedPlayers.forEach(whitelistPlayer -> {
                UUID uuid = API.getProfileHandler().getUniqueId(whitelistPlayer.getName());
                if (uuid != null) {
                    realNames.add(API.getProfileHandler().getUsername(uuid));
                } else {
                    realNames.add(whitelistPlayer.getName());
                }
            });
            realNames.sort(String::compareToIgnoreCase);

            GameHandler gameHandler = gameEngine.getGameHandler();
            player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
            player.sendMessage();
            player.sendMessage(" §8» §6§LInformations sur la whitelist");
            player.sendMessage(" ");
            player.sendMessage("  §7■ §eInfo: §a" + gameHandler.getPlayers().size() + "§7/§c" + gameHandler.getGameConfiguration().getSlots());
            if (realNames.isEmpty()) {
                player.sendMessage("  §7■ §6Joueurs: §cAucun joueur whitelisté.");
            } else {
                StringBuilder builder = new StringBuilder();
                for (String realName : realNames) {
                    if (!builder.isEmpty()) {
                        builder.append("§8, ");
                    }

                    boolean online = Bukkit.getPlayer(realName) != null;
                    ChatColor color = online ? ChatColor.GREEN : ChatColor.RED;
                    builder.append(color).append(realName);
                }
                player.sendMessage("  §7■ §6Joueurs: " + builder);
            }
            player.sendMessage();
            player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
        });
    }

    @SubCommand(names = "clear", description = "Vider la whitelist", priority = 5)
    public void clearWhitelist(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu dois être l'hôte pour utiliser cette commande.", CC.UHC_PREFIX));
            return;
        }

        WhitelistHandler whitelistHandler = gameEngine.getGameHandler().getWhitelistHandler();
        whitelistHandler.clearWhitelist();
        player.sendMessage(CC.prefix("§fLa whitelist a été §cvidée§f avec §asuccès§f.", CC.UHC_PREFIX));
    }

    @SubCommand(names = "off", description = "Whitelist off", priority = 6)
    public void disableWhitelist(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu n'as pas accès à cette commande.", CC.UHC_PREFIX));
            return;
        }

        if (gameEngine.getGameHandler().isPrivateServer()) {
            player.sendMessage(CC.prefix("§cTu ne peux pas désactiver la whitelist sur un serveur privé.", CC.UHC_PREFIX));
            return;
        }

        WhitelistHandler whitelistHandler = gameEngine.getGameHandler().getWhitelistHandler();
        if (!whitelistHandler.isWhitelist()) {
            player.sendMessage(CC.prefix("§cLa whitelist est déjà désactivée.", CC.UHC_PREFIX));
            return;
        }

        whitelistHandler.setWhitelist(false);
        player.sendMessage(CC.prefix("§fLa §awhitelist §fa été §cdésactivée§f.", CC.UHC_PREFIX));
    }

    @SubCommand(names = "on", description = "Whitelist on", priority = 7)
    public void enabledWhitelist(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu n'as pas accès à cette commande.", CC.UHC_PREFIX));
            return;
        }

        WhitelistHandler whitelistHandler = gameEngine.getGameHandler().getWhitelistHandler();
        if (whitelistHandler.isWhitelist()) {
            player.sendMessage(CC.prefix("§cLa whitelist est déjà activée.", CC.UHC_PREFIX));
            return;
        }

        whitelistHandler.setWhitelist(false);
        player.sendMessage(CC.prefix("§fLa §awhitelist §fa été §aactivée.", CC.UHC_PREFIX));
    }

    @SubCommand(names = "setup", description = "Whitelist Automatique", priority = 8)
    public void setupWhitelist(Player player, @Param(name = "code", baseValue = "off") String code) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (!profile.hasHostAccess()) {
            player.sendMessage(CC.prefix("§cTu n'as pas accès à cette commande.", CC.UHC_PREFIX));
            return;
        }

        if (!gameEngine.getGameHandler().isPrivateServer()) {
            player.sendMessage(CC.prefix("§cTu ne peux pas utiliser la whitelist automatique sur un serveur public.", CC.UHC_PREFIX));
            return;
        }


        EngineWhitelistHandler whitelistHandler = gameEngine.getGameHandler().getWhitelistHandler();
        EngineWhitelistAutoInfo currentInfo = whitelistHandler.getWhitelistAutoInfo();

        boolean disable = code.equalsIgnoreCase("off");

        if (!currentInfo.isEnable() && disable) {
            player.sendMessage(CC.prefix("§cLa whitelist automatique est déjà désactivée.", CC.UHC_PREFIX));
            return;
        }

        if (disable) {
            currentInfo.disableWhitelist();
            player.sendMessage(CC.prefix("§fTu as §cdésactivé§f la §bwhitelist§f automatique.", CC.UHC_PREFIX));
            return;
        }

        currentInfo.enableWhitelist(code.toLowerCase());
        HostMCInfo whitelistInfo = currentInfo.getWhitelistInfo();
        player.sendMessage(CC.prefix("§fTa §bwhitelist§f est maintenant §aautomatique§f avec l'infrastructure de §6" + whitelistInfo.getName() + "§f.", CC.UHC_PREFIX));
    }
}

