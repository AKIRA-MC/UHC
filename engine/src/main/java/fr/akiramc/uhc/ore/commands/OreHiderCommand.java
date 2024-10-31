package fr.akiramc.uhc.ore.commands;

import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.ore.OreHiderHandler;
import fr.akiramc.uhc.ore.OreHiderPlayer;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(displayName = "OreHider", names = {"orehider"}, helpCommand = "help", weight = RankWeight.ADMIN)
public class OreHiderCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = "add", description = "Ajout d'un joueur", weight = RankWeight.ADMIN)
    public void onAdd(Player player, @Param(name = "player") String targetName) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(targetName);

        if (gameProfile == null) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + targetName + "§c n'est pas connecté.", CC.GAME_PREFIX));
            return;
        }

        OreHiderHandler oreHiderHandler = gameEngine.getOreHiderHandler();

        if (oreHiderHandler.isPlayerHidden(gameProfile)) {
            player.sendMessage(CC.prefix("§cLes blocs du joueur §4" + targetName + " §csont déjà cachés.", CC.GAME_PREFIX));
            return;
        }

        oreHiderHandler.hidePlayer(gameProfile);
        player.sendMessage(CC.prefix("§fLes §bblocs§f du joueur §a" + targetName + " §fsont §bmaintenant §ccachés§f.", CC.GAME_PREFIX));
    }

    @SubCommand(names = "remove", description = "Suppression d'un joueur", weight = RankWeight.ADMIN)
    public void onRemove(Player player, @Param(name = "player") String targetName) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(targetName);

        if (gameProfile == null) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + targetName + "§c n'est pas connecté.", CC.GAME_PREFIX));
            return;
        }

        OreHiderHandler oreHiderHandler = gameEngine.getOreHiderHandler();

        if (!oreHiderHandler.isPlayerHidden(gameProfile)) {
            player.sendMessage(CC.prefix("§cLes blocs du joueur §4" + targetName + " §cne sont pas cachés.", CC.GAME_PREFIX));
            return;
        }

        oreHiderHandler.showPlayer(gameProfile);
        player.sendMessage(CC.prefix("§fLes §bblocs§f du joueur §a" + targetName + " §fsont §bmaintenant §avisibles§f.", CC.GAME_PREFIX));
    }

    @SubCommand(names = "list", description = "Liste des joueurs cachés", weight = RankWeight.ADMIN)
    public void onList(Player player) {
        OreHiderHandler oreHiderHandler = gameEngine.getOreHiderHandler();

        if (oreHiderHandler.getPlayers().isEmpty()) {
            player.sendMessage(CC.prefix("§cAucun joueur n'est caché.", CC.GAME_PREFIX));
            return;
        }

        player.sendMessage(CC.prefix("§aListe des joueurs cachés :", CC.GAME_PREFIX));
        oreHiderHandler.getPlayers().forEach((uuid, oreHiderPlayer) -> player.sendMessage(CC.prefix("§2" + oreHiderPlayer.getGameProfile().getName(), CC.GAME_PREFIX)));

        List<OreHiderPlayer> realNames = new ArrayList<>(oreHiderHandler.getPlayers().values());
        realNames.sort((o1, o2) -> o1.getGameProfile().getName().compareToIgnoreCase(o2.getGameProfile().getName()));

        player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
        player.sendMessage();
        player.sendMessage(" §8» §6§LInformations sur les joueurs cachés");
        player.sendMessage(" ");
        player.sendMessage("  §7■ §eInfo: §a" + oreHiderHandler.getPlayers().size() + "§7/§c" + gameEngine.getProfileHandler().getProfiles().size());
        if (realNames.isEmpty()) {
            player.sendMessage("  §7■ §6Joueurs: §cAucun joueur caché");
            return;
        }

        StringBuilder builder = new StringBuilder();
        for (OreHiderPlayer oreHiderPlayer : realNames) {
            if (!builder.isEmpty()) {
                builder.append("§8, ");
            }

            ChatColor color = oreHiderPlayer.getGameProfile().isAlive() ? ChatColor.GREEN : ChatColor.RED;
            builder.append(color).append(oreHiderPlayer.getGameProfile().getName());
        }
        player.sendMessage("  §7■ §6Joueurs: " + builder);
        player.sendMessage();
        player.sendMessage("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+");
    }

    // create commande to activate or desactivate the ore hider for a player and globaly
    @SubCommand(names = "global", description = "Activer ou désactiver le cache des blocs", weight = RankWeight.ADMIN)
    public void onGlobal(Player player) {
        OreHiderHandler oreHiderHandler = gameEngine.getOreHiderHandler();

        oreHiderHandler.setEnabled(!oreHiderHandler.isEnabled());
        player.sendMessage(CC.prefix("§fLe cache des §bblocs§f est maintenant " + (oreHiderHandler.isEnabled() ? "§aactivé" : "§cdésactivé") + "§f.", CC.GAME_PREFIX));
    }
}
