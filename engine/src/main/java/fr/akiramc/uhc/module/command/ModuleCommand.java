package fr.akiramc.uhc.module.command;

import com.google.common.collect.Lists;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.game.timer.Timers;
import fr.akiramc.uhc.game.timer.impl.RoleTimer;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.module.role.RoleMeta;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@MainCommand(displayName = "Module", names = "module", description = "Commandes du mode de jeu", helpCommand = "help")
public class ModuleCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = {"compo", "roles"}, description = "Affiche la composition de la partie")
    public void seeRoles(Player sender) {
        if (GameAPI.getGameHandler().getGameState() != GameState.PLAYING) {
            sender.sendMessage(CC.error("Vous ne pouvez pas faire cela en dehors d'une partie."));
            return;
        }

        boolean hasRoles = GameAPI.getProfileHandler().getProfiles().stream()
                .anyMatch(profile -> profile.getRole() != null);
        if (!hasRoles) {
            sender.sendMessage(CC.error("Les rôles n'ont pas encore été distribués."));
            return;
        }

        List<Camp> camps = GameAPI.getModuleHandler().getCurrentModule().getCamps();

        Map<Camp, List<GameProfile>> campProfiles = new HashMap<>();
        for (Camp value : camps) {
            campProfiles.put(value, Lists.newArrayList());
        }

        Module module = GameAPI.getModuleHandler().getCurrentModule();
        for (GameProfile profile : GameAPI.getProfileHandler().getProfiles()) {
            if (profile.getRole() != null && profile.getOriginalCamp() != null) {
                Camp camp = profile.getOriginalCamp().isDisplayAsSolo() ? module.getSoloCamp() : profile.getOriginalCamp();

                List<GameProfile> profiles = campProfiles.get(camp);
                profiles.add(profile);

                campProfiles.put(camp, profiles);
            }
        }

        sender.sendMessage(" §8§m+----------------------------------------+");
        sender.sendMessage(" §6§l┃§e §e§lComposition §fde la partie");
        sender.sendMessage(" ");
        List<GameProfile> alivePlayers = GameAPI.getGameHandler().getPlayers().stream()
                .map(GameAPI.getProfileHandler()::getProfile)
                .toList();

        for (Camp camp : camps) {
            List<GameProfile> profiles = campProfiles.get(camp);

            if (profiles == null || profiles.isEmpty()) {
                continue;
            }

            int aliveProfiles = (int) profiles.stream()
                    .filter(gameProfile -> GameAPI.getGameHandler().getPlayers().contains(gameProfile.getUniqueId()))
                    .count();

            sender.sendMessage(" ");
            sender.sendMessage("§7§l┃ " + camp.getColor() + "§l" + camp.getName() + " §8(" + camp.getColor() + aliveProfiles + "§8)");
            for (GameProfile profile : profiles) {
                boolean alive = alivePlayers.contains(profile);
                if (profile.getRole() == null) {
                    continue;
                }

                sender.sendMessage(" §8» " + (alive ? "§f" : "§7§m") + profile.getRole().getName());
            }
        }
        sender.sendMessage(" ");
        sender.sendMessage(" §8§m+----------------------------------------+");
    }

    @SubCommand(names = {"role", "me"}, description = "Afficher votre rôle")
    public void seeRole(Player sender) {
        GameProfile profile = GameAPI.getProfileHandler().getProfile(sender);
        if (profile.getRole() == null) {
            sender.sendMessage(CC.error("Il semblerait que vous n'avez pas de rôle"));
            return;
        }

        Role role = profile.getRole();
        GameAPI.getModuleHandler().sendRoleDescription(profile.getPlayer(), role);
        role.onDescription(sender);
    }

    @SubCommand(names = "meta", weight = RankWeight.ADMIN, description = "Récupérer l'annotation d'un rôle")
    public void changeMeta(Player sender, @Param(name = "role") String roleName, @Param(name = "player", baseValue = "self") Player target) {
        RoleTimer roleTimer = (RoleTimer) Timers.ROLES.getCustomTimer();

        QuickRoleInfo fromName = gameEngine.getGameHandler().getGameConfiguration().getEnabledRoles().stream()
                .filter(quickRoleInfo -> quickRoleInfo.getName().replace(" ", "").equalsIgnoreCase(roleName))
                .findFirst().orElse(null);
        if (fromName == null) {
            sender.sendMessage(CC.error("Ce rôle n'existe pas."));
            return;
        }

        roleTimer.getMetaRoles().put(target.getUniqueId(), fromName.getName());

        sender.sendMessage("Rôle annotation of " + target.getName() + " is :");
        RoleMeta roleMeta = fromName.getRoleClass().getAnnotation(RoleMeta.class);
        if (roleMeta == null) {
            sender.sendMessage("No annotation found");
            return;
        }
        sender.sendMessage("Name : " + roleMeta.name());
        sender.sendMessage("Camp : " + roleMeta.camp());

    }

    @Command(names = {"doc", "docs", "document"})
    @SubCommand(names = {"doc", "docs", "document"}, description = "Lien du doc")
    public void seeDoc(Player sender) {
        Module module = GameAPI.getModuleHandler().getCurrentModule();

        sender.sendMessage(CC.prefix("§e" + module.getDocumentURL() + " §8(§e« §7Clique§8)"));
    }

    @SubCommand(names = {"effet"}, description = "Afficher les effets de votre rôle")
    public void seeEffects(Player sender) {
        GameProfile profile = GameAPI.getProfileHandler().getProfile(sender);
        if (profile.getRole() == null) {
            sender.sendMessage(CC.error("Il semblerait que vous n'avez pas de rôle"));
            return;
        }

        double incrementation = sender.hasPotionEffect(PotionEffectType.INCREASE_DAMAGE) ? 15 : 0;
        incrementation += (profile.getRole().getStrengthAmplifier() - 1) * 100;

        double resistance = sender.hasPotionEffect(PotionEffectType.DAMAGE_RESISTANCE) ? 20 : 0;
        resistance += (1 - profile.getRole().getResistanceAmplifier()) * 100;

        float speed = sender.hasPotionEffect(PotionEffectType.SPEED) ? 20 : 0;
        speed += (profile.getRole().getSpeedAmplifier() - 1) * 100;

        DecimalFormat decimalFormat = new DecimalFormat("#.##");

        sender.sendMessage("");
        sender.sendMessage(" §e§lEffets §f▕ §e" + profile.getRole().getName());
        sender.sendMessage(" ");
        sender.sendMessage(" §8▪ §eForce §8- §f" + decimalFormat.format(incrementation) + "%");
        sender.sendMessage(" §8▪ §eRésistance §8- §f" + decimalFormat.format(resistance) + "%");
        sender.sendMessage(" §8▪ §eVitesse §8- §f" + decimalFormat.format(speed) + "%");
        sender.sendMessage(" ");
    }

    @SneakyThrows
    @SubCommand(names = "forcerole", disableHelp = true, description = "Forcer un rôle à un joueur", weight = RankWeight.RESP)
    public void forceRole(Player player, @Param(name = "joueur") Player target, @Param(name = "rôle") String roleName) {
        QuickRoleInfo quickRoleInfo = null;
        for (QuickRoleInfo quickRoleInfo1 : GameAPI.getModuleHandler().getCurrentModule().getRoles()) {
            if (quickRoleInfo1.getName().replace(" ", "").equalsIgnoreCase(roleName)) {
                quickRoleInfo = quickRoleInfo1;
                break;
            }
        }

        if (quickRoleInfo == null) {
            player.sendMessage(CC.error("Ce rôle n'existe pas."));
            return;
        }

        Role role = quickRoleInfo.getRoleClass().getDeclaredConstructor().newInstance();
        GameProfile profile = GameAPI.getProfileHandler().getProfile(target);

        Bukkit.getServer().getPluginManager().registerEvents(role, GameAPI.getPlugin());

        profile.setRole(role);
        profile.setCamp(quickRoleInfo.getCamp());
        profile.setOriginalCamp(quickRoleInfo.getCamp());

        role.onDistribute(profile, target);
        role.giveItemsToPlayer();

        role.onDay(target);
        target.setHealth(target.getMaxHealth());

        GameAPI.getModuleHandler().sendRoleDescription(target, role);
        role.onDescription(target);
    }
}
