package fr.akiramc.uhc.game.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.bukkit.util.block.BlockLocation;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.configuration.menu.staff.LogMenu;
import fr.akiramc.uhc.game.configuration.menu.staff.TopLuckMenu;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffectType;

import java.text.DecimalFormat;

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
            block.setMetadata("fake_ore", new FixedMetadataValue(gameEngine, player.getUniqueId().toString()));
        }

        player.sendMessage(CC.prefix("Vous avez généré des §adiamants §fautour de vous."));
    }

    @Command(names = "specmode", weight = RankWeight.MOD_TEST)
    public void specmode(Player player, @Param(name = "joueur") Player target) {
        if (target == null) {
            player.sendMessage(CC.error("Ce joueur n'existe pas !"));
            return;
        }

        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);
        Role role = targetProfile.getRole();

        if (role == null) {
            player.sendMessage(CC.error("Ce joueur ne possède pas de rôle !"));
            return;
        }

        double incrementation = target.hasPotionEffect(PotionEffectType.INCREASE_DAMAGE) ? 15 : 0;
        incrementation += (role.getStrengthAmplifier() - 1) * 100;

        double resistance = target.hasPotionEffect(PotionEffectType.DAMAGE_RESISTANCE) ? 20 : 0;
        resistance += (1 - role.getResistanceAmplifier()) * 100;

        float speed = target.hasPotionEffect(PotionEffectType.SPEED) ? 20 : 0;
        speed += (role.getSpeedAmplifier() - 1) * 100;

        DecimalFormat decimalFormat = new DecimalFormat("#.##");

        player.sendMessage("");
        player.sendMessage(" §e§lEffet Checker §f▕ §e" + target.getName());
        player.sendMessage(" ");
        player.sendMessage(" §8▪ §eForce §8- §f" + decimalFormat.format(incrementation) + "%");
        player.sendMessage(" §8▪ §eRésistance §8- §f" + decimalFormat.format(resistance) + "%");
        player.sendMessage(" §8▪ §eVitesse §8- §f" + decimalFormat.format(speed) + "%");
        player.sendMessage(" ");
    }

    @Command(names = "killoffline", weight = RankWeight.MOD_TEST)
    public void killOffline(Player sender, @Param(name = "player") String playerName) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(playerName);

        if (gameProfile == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        if (!gameProfile.isAlive()) {
            sender.sendMessage(CC.error("Ce joueur est déjà mort."));
            return;
        }

        gameProfile.setOfflineRemainingTime(1);
        sender.sendMessage(CC.prefix("Le joueur §c" + gameProfile.getName() + " §fva être tué dans quelques secondes."));
    }

    @Command(names = "kill", weight = RankWeight.MOD_TEST)
    public void kill(Player sender, @Param(name = "player") Player target) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(target);

        if (gameProfile == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        if (!gameProfile.isAlive()) {
            sender.sendMessage(CC.error("Ce joueur est déjà mort."));
            return;
        }

        target.setHealth(0);
        sender.sendMessage(CC.prefix("Le joueur §c" + gameProfile.getName() + " §fa été tué."));
    }

    @Command(names = "logs", weight = RankWeight.MOD_TEST)
    public void logs(Player sender, @Param(name = "player") String playerName) {

        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(playerName);

        if (gameProfile == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(sender, new LogMenu(gameEngine, gameProfile));
    }
}
