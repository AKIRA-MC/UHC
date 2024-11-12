package fr.akiramc.uhc.game.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.bukkit.util.block.BlockLocation;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.menu.staff.TopLuckMenu;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.ProfileAlert;
import fr.akiramc.uhc.profile.menu.PlayerAlertsMenu;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;

@RequiredArgsConstructor
public class StaffCommand {
    private final GameEngine gameEngine;

    @Command(names = "topluck", weight = RankWeight.MOD_TEST)
    public void topLuck(Player sender) {
        BukkitAPI.getMenuHandler().openMenu(sender, new TopLuckMenu(gameEngine));
    }

    @Command(names = "diamonds", weight = RankWeight.MOD_TEST)
    public void diamonds(Player player) {
        Location location = player.getLocation().clone();

        Cuboid cuboid = new Cuboid(location.clone().add(-1, 0, -1), location.clone().add(0, 1, 0));
        for (BlockLocation blockLocation : cuboid.getBlockList()) {
            Block block = blockLocation.getBlock();
            block.setType(Material.DIAMOND_ORE);
            block.setMetadata("fake_ore", new FixedMetadataValue(gameEngine, true));
        }

        player.sendMessage(CC.prefix("Vous avez généré des §bdiamants §fautour de vous.", CC.UHC_PREFIX));
    }

    @Command(names = "killoffline", weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void killOffline(Player sender, @Param(name = "player") String playerName) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(playerName);

        if (gameProfile == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + playerName + "§c n'existe pas.", CC.UHC_PREFIX));
            return;
        }

        if (!gameProfile.isAlive()) {
            sender.sendMessage(CC.prefix("§cCe joueur est déjà mort.", CC.UHC_PREFIX));
            return;
        }

        if (gameProfile.getPlayer() != null) {
            sender.sendMessage(CC.prefix("§cLe joueur doit être hors-ligne pour être tué.", CC.UHC_PREFIX));
            return;
        }

        gameProfile.setOfflineRemainingTime(1);
        sender.sendMessage(CC.prefix("Le joueur §6" + gameProfile.getName() + " §fva être §ctué§f dans quelques secondes.", CC.UHC_PREFIX));
    }

    @Command(names = "kill", weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void kill(Player sender, @Param(name = "player") Player target) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(target);

        if (gameProfile == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + target.getName() + "§c n'existe pas.", CC.UHC_PREFIX));
            return;
        }

        if (!gameProfile.isAlive()) {
            sender.sendMessage(CC.prefix("§cCe joueur est déjà mort.", CC.UHC_PREFIX));
            return;
        }

        target.setHealth(0);
        sender.sendMessage(CC.prefix("Le joueur §c" + gameProfile.getName() + " §fa été tué.", CC.UHC_PREFIX));
    }

    @Command(names = "logs", weight = RankWeight.MOD_TEST)
    public void log(Player sender, @Param(name = "player") String playerName) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(playerName);

        if (gameProfile == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + playerName + "§c n'existe pas.", CC.UHC_PREFIX));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new PlayerAlertsMenu(gameProfile));
    }

    @Command(names = "uhcalert", weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void uhcAlert(Player sender) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(sender);
        ProfileAlert profileAlert = gameProfile.getAlert();

        profileAlert.setAlerted(!profileAlert.isAlerted());
        sender.sendMessage(CC.prefix("Les alertes sont maintenant " + (profileAlert.isAlerted() ? "§aactivées" : "§cdésactivées") + "§f.", CC.STAFF_PREFIX));
    }

    @Command(names = "cancelshutdown", weight = RankWeight.RESP)
    public void cancelShutdown(CommandSender sender) {
        EngineGameHandler gameHandler = gameEngine.getGameHandler();
        gameHandler.setCancelledShutdown(!gameHandler.isCancelledShutdown());

        sender.sendMessage(CC.prefix("L'arrêt §aautomatique§f du §bserveur§f est " + (gameHandler.isCancelledShutdown() ? "§cannulé" : "§aactivé") + "§f.", CC.STAFF_PREFIX));
    }

}
