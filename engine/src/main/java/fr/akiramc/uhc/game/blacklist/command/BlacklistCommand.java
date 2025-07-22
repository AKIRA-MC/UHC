package fr.akiramc.uhc.game.blacklist.command;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.bukkit.impl.mode.uhc.UHCBlacklist;
import fr.akiramc.shared.server.bukkit.impl.uhc.ClientUHCBlacklist;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.blacklist.BlacklistHandler;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(displayName = "Liste noire", names = {"blacklist"}, helpCommand = "help")
public class BlacklistCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = "add", description = "Bannir un joueur")
    public void add(Player sender,
                    @Param(name = "joueur", completePlayers = true) String target,
                    @Param(name = "raison", wildcard = true) String reason) {
        if (!gameEngine.getProfileHandler().getProfile(sender).isMainHost()) {
            sender.sendMessage(CC.prefix("§cTu dois être l'hôte principal pour utiliser cette commande.", CC.UHC_PREFIX));
            return;
        }


        ProfileHandler profileHandler = API.getProfileHandler();
        UUID id = profileHandler.getUniqueId(target);

        Profile profile = profileHandler.getProfile(sender.getUniqueId());
        int maxBlacklists = profile.getRanks().hasPermission(RankWeight.CUSTOM) ? 1000 : profile.getRanks().hasPermission(RankWeight.VIP_PLUS) ? 10 : 3;
        BlacklistHandler blacklistHandler = gameEngine.getGameHandler().getBlacklistHandler();
        if (blacklistHandler.getBlacklist().size() >= maxBlacklists) {
            sender.sendMessage();
            sender.sendMessage("  §c§lBlacklists §f▎ Tu as atteint la limite de §b§l" + maxBlacklists + " blacklists§f.");
            sender.sendMessage("  §f[§e⭐§f] §eAméliore ton grade pour augmenter la limite");
            sender.sendMessage();
            return;
        }

        if (id == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + target + "§c n'existe pas.", CC.UHC_PREFIX));
            return;
        }

        Profile targetProfile = profileHandler.loadProfile(id);
        UUID targetUniqueId = targetProfile.getUniqueId();

        if (blacklistHandler.getBlacklist(targetUniqueId) != null) {
            sender.sendMessage(CC.prefix("§cTu as déjà ajouté §4" + targetProfile.getDisplayName() + "§c à ta liste noire.", CC.UHC_PREFIX));
            return;
        }

        long executedAt = System.currentTimeMillis();
        blacklistHandler.addBlacklist(new ClientUHCBlacklist(targetUniqueId, reason, executedAt));

        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(targetUniqueId);
        GameState gameState = gameEngine.getGameHandler().getGameState();
        if (gameProfile != null && gameState != GameState.PLAYING && !gameProfile.isAlive()) {
            Player targetPlayer = gameProfile.getPlayer();
            if (targetPlayer != null) {
                String kickReason = String.join("\n", List.of(
                        "§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+",
                        " ",
                        " §8» §c§lAccès au serveur restreint !",
                        " ",
                        "  §7■ §eInfo: §7Tu es §cblacklist§7 de cet host.",
                        "  §7■ §6Raison: §e" + reason,
                        " ",
                        "§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"
                ).toArray(new String[0]));
                targetPlayer.kickPlayer(kickReason);
            }
        }

        sender.sendMessage(CC.prefix("Tu as ajouté §c" + targetProfile.getDisplayName() + " §fà ta liste noire.", CC.UHC_PREFIX));
    }

    @SubCommand(names = "remove", description = "Débannir un joueur")
    public void remove(Player sender, @Param(name = "joueur") String target) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(sender);
        if (!gameProfile.isMainHost()) {
            sender.sendMessage(CC.prefix("§cTu dois être l'hôte principal pour utiliser cette commande.", CC.UHC_PREFIX));
            return;
        }

        ProfileHandler profileHandler = API.getProfileHandler();
        UUID id = profileHandler.getUniqueId(target);

        if (id == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + target + "§c n'existe pas.", CC.UHC_PREFIX));
            return;
        }

        Profile targetProfile = profileHandler.loadProfile(id);
        BlacklistHandler blacklistHandler = gameEngine.getGameHandler().getBlacklistHandler();

        UUID targetUniqueId = targetProfile.getUniqueId();
        if (blacklistHandler.getBlacklist(targetUniqueId) == null) {
            sender.sendMessage(CC.prefix("§cTu n'as pas ajouté §4" + targetProfile.getDisplayName() + "§c à ta liste noire.", CC.UHC_PREFIX));
            return;
        }

        blacklistHandler.removeBlacklist(targetUniqueId);
        sender.sendMessage(CC.prefix("Tu as retiré §a" + targetProfile.getDisplayName() + " §fde ta liste noire.", CC.UHC_PREFIX));
    }

    @SubCommand(names = "list", description = "Liste des bannis", async = true)
    public void list(Player sender, @Param(name = "page", baseValue = "1") int page) {
        if (!gameEngine.getProfileHandler().getProfile(sender).hasHostAccess()) {
            sender.sendMessage(CC.prefix("§cTu dois être l'hôte principal pour utiliser cette commande.", CC.UHC_PREFIX));
            return;
        }

        BlacklistHandler blacklistHandler = gameEngine.getGameHandler().getBlacklistHandler();
        Map<UUID, UHCBlacklist> blacklists = blacklistHandler.getBlacklist();

        if (blacklists.isEmpty()) {
            sender.sendMessage(CC.prefix("§cAucun joueur n'est blacklist.", CC.UHC_PREFIX));
            return;
        }

        List<UUID> orderedBlacklists = blacklists.keySet().stream()
                .sorted((uuid1, uuid2) -> Long.compare(
                        blacklists.get(uuid2).getExecutedAt(),
                        blacklists.get(uuid1).getExecutedAt()
                )).toList();

        int pages = (int) Math.ceil(blacklists.size() / 8.0);
        if (page > pages || page < 1) {
            page = pages;
        }

        List<UUID> blacklistsForPage = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            int toLookIndex = (page - 1) * 8 + i;
            if (toLookIndex >= orderedBlacklists.size()) {
                break;
            }

            blacklistsForPage.add(orderedBlacklists.get(toLookIndex));
        }

        sender.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
        sender.sendMessage();
        sender.sendMessage(" §8» §c§lListe noire");
        sender.sendMessage();

        ProfileHandler profileHandler = API.getProfileHandler();
        for (UUID uuid : blacklistsForPage) {
            UHCBlacklist blacklist = blacklists.get(uuid);
            String playerName = profileHandler.getUsername(uuid);
            if (playerName == null) {
                playerName = "Joueur inconnu";
            }

            sender.sendMessage("  §7■ §c" + playerName + " §7- §e" + blacklist.getReason());
        }

        sender.sendMessage();
        if (pages > 1) {
            sender.sendMessage("  §fPage: §c" + page + "§4/§c" + pages + " §7(§c" + blacklists.size() + " blacklists§7)");
            sender.sendMessage("  §fUtilise §4/§cblacklist §7list §c[page] §fpour naviguer.");
        }
        sender.sendMessage();
        sender.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
    }
}
