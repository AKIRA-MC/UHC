package fr.akiramc.uhc.module.command;

import com.google.common.collect.Lists;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.state.GameState;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.menu.pack.PackMenu;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.color.menu.ColorChangeMenu;
import fr.akiramc.uhc.profile.info.color.menu.ColorMenu;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.github.paperspigot.PaperSpigotConfig;

import java.text.DecimalFormat;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@MainCommand(displayName = "Module", names = "module", description = "Commandes du mode de jeu", helpCommand = "help")
public class ModuleCommand {
    private final GameEngine gameEngine;

    @SubCommand(names = {"compo", "roles"}, description = "Affiche la composition de la partie", priority = 2)
    public void seeRoles(Player sender) {
        if (gameEngine.getGameHandler().getGameState() != GameState.PLAYING) {
            sender.sendMessage(CC.error("Vous ne pouvez pas faire cela en dehors d'une partie."));
            return;
        }

        boolean hasRoles = gameEngine.getProfileHandler().getProfiles().stream()
                .anyMatch(profile -> profile.getRole() != null);
        if (!hasRoles) {
            sender.sendMessage(CC.error("Les rôles n'ont pas encore été distribués."));
            return;
        }

        List<Camp> camps = gameEngine.getModuleHandler().getCurrentModule().getCamps();

        Map<Camp, List<EngineGameProfile>> campProfiles = new HashMap<>();
        for (Camp value : camps) {
            campProfiles.put(value, Lists.newArrayList());
        }

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        for (EngineGameProfile profile : gameEngine.getProfileHandler().getProfiles()) {
            if (profile.getRole() != null && profile.getOriginalCamp() != null) {
                Camp camp = profile.getOriginalCamp().isDisplayAsSolo() ? module.getSoloCamp() : profile.getOriginalCamp();

                List<EngineGameProfile> profiles = campProfiles.get(camp);
                profiles.add(profile);

                campProfiles.put(camp, profiles);
            }
        }

        sender.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
        sender.sendMessage(" ");
        sender.sendMessage(" §8» §6§lComposition de la partie");
        sender.sendMessage(" ");
        List<EngineGameProfile> alivePlayers = gameEngine.getGameHandler().getPlayers().stream()
                .map(gameEngine.getProfileHandler()::getProfile)
                .toList();

        for (Camp camp : camps) {
            List<EngineGameProfile> profiles = campProfiles.get(camp);

            if (profiles == null || profiles.isEmpty()) {
                continue;
            }

            int aliveProfiles = (int) profiles.stream()
                    .filter(gameProfile -> gameEngine.getGameHandler().getPlayers().contains(gameProfile.getUniqueId()) || gameProfile.isObfuscatedDeath())
                    .count();

            sender.sendMessage(" ");
            sender.sendMessage(" §8▪ " + camp.getColor() + "§l" + camp.getName() + " §8(" + camp.getColor() + aliveProfiles + "§7/" +
                    camp.getColor() + profiles.size() + "§8)");

            profiles.sort((profile1, profile2) -> {
                if (profile1.getRole() == null || profile2.getRole() == null) {
                    return 0;
                }
                return profile1.getRole().getName().compareTo(profile2.getRole().getName());
            });

            for (EngineGameProfile profile : profiles) {
                boolean alive = alivePlayers.contains(profile);
                if (profile.getRole() == null) {
                    continue;
                }

                if (!alive && profile.isObfuscatedDeath()) {
                    alive = true;
                }

                if (alive) {
                    sender.sendMessage("  §8» §f" + profile.getRole().getName());
                }
            }
        }
        sender.sendMessage(" ");
        sender.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
    }

    @SubCommand(names = {"role", "me"}, description = "Afficher votre rôle", priority = 1)
    public void seeRole(Player sender) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(sender);
        if (profile.getRole() == null) {
            sender.sendMessage(CC.error("Vous n'avez pas de rôle"));
            return;
        }

        Role role = profile.getRole();
        gameEngine.getModuleHandler().sendRoleDescription(profile.getPlayer(), role);
        role.onDescription(sender);
    }

    @Command(names = "debugstun", weight = RankWeight.ADMIN)
    public void debugStun(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        profile.setStun(3 * 20, true);
    }

    @Command(names = {"doc", "docs", "document"})
    @SubCommand(names = {"doc", "docs", "document"}, description = "Lien du doc", priority = 3)
    public void seeDoc(Player sender) {
        Module module = gameEngine.getModuleHandler().getCurrentModule();

        sender.sendMessage(CC.prefix("§e" + module.getDocumentURL() + " §8(§e« §7Clique§8)"));
    }

    @SubCommand(names = {"effect", "effects", "effet", "effets"}, description = "Afficher les effets de votre rôle", priority = 4)
    public void seeEffects(Player player) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        if (profile.getRole() == null) {
            player.sendMessage(CC.error("Vous n'avez pas de rôle"));
            return;
        }

        Role role = profile.getRole();
        Collection<PotionEffect> activePotionEffects = player.getActivePotionEffects();
        PotionEffect speedEffect = activePotionEffects.stream().filter(potionEffect -> potionEffect.getType().equals(PotionEffectType.SPEED))
                .findFirst().orElse(null);
        int speedPercent = (int) Math.ceil(((role.getSpeedAmplifier() - 1) * 100.0) + (speedEffect == null ? 0 : (speedEffect.getAmplifier() + 1) * 20));

        PotionEffect strengthEffect = activePotionEffects.stream().filter(potionEffect -> potionEffect.getType().equals(PotionEffectType.INCREASE_DAMAGE))
                .findFirst().orElse(null);
        int strengthEffectModifier = (int) (PaperSpigotConfig.strengthEffectModifier * 100.0);
        int strengthPercent = (int) Math.ceil(((role.getStrengthAmplifier() - 1) * 100.0) + (strengthEffect == null ? 0 :
                (strengthEffect.getAmplifier() + 1) * strengthEffectModifier));

        PotionEffect resistanceEffect = activePotionEffects.stream()
                .filter(potionEffect -> potionEffect.getType().equals(PotionEffectType.DAMAGE_RESISTANCE))
                .findFirst().orElse(null);
        int resistancePercent = (int) Math.ceil(((1.0 - role.getResistanceAmplifier()) * 100.0) + (resistanceEffect == null ? 0 :
                (resistanceEffect.getAmplifier() + 1) * 20));
        DecimalFormat decimalFormat = new DecimalFormat("#.##");

        player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
        player.sendMessage(" ");
        player.sendMessage(" §8» §6§lVos Effets §7▪ " + profile.getCamp().getColor() + "§l" + profile.getRole().getName());
        player.sendMessage(" ");
        player.sendMessage("  §7■ §fForce: §c" + decimalFormat.format(strengthPercent) + "% §c§l⚔");
        player.sendMessage("  §7■ §fRésistance:§a " + decimalFormat.format(resistancePercent) + "% §a§l☘");
        player.sendMessage("  §7■ §fVitesse:§b " + decimalFormat.format(speedPercent) + "% §b§l✪");
        player.sendMessage(" ");
        player.sendMessage("§f§m+-------§e§m-------§6§m--------------§e§m-------§f§m-------+");
    }

    @Command(names = {"resetcd", "resetcooldown", "resetcds", "resetcooldowns"}, weight = RankWeight.ADMIN, privateUnlock = true)
    @SubCommand(names = "resetcd", description = "Reset les cooldowns", weight = RankWeight.ADMIN)
    public void resetCooldowns(Player player, @Param(name = "joueur", baseValue = "self") Player target) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(target);
        Role role = profile.getRole();
        if (role == null) {
            player.sendMessage(CC.error("Ce joueur n'a pas de rôle."));
            return;
        }

        for (Power power : role.getPowers()) {
            power.getCooldown().setCooldown(0);
        }
        player.sendMessage(CC.prefix("Vous avez reset les cooldowns de " + target.getName() + "."));
    }

    @SneakyThrows
    @Command(names = {"forcerole", "forcer", "forcerôle"}, weight = RankWeight.RESP, privateUnlock = true)
    @SubCommand(names = "forcerole", disableHelp = true, description = "Forcer un rôle à un joueur", weight = RankWeight.RESP)
    public void forceRole(Player player, @Param(name = "joueur") Player target, @Param(name = "rôle") String roleName) {
        QuickRoleInfo quickRoleInfo = null;
        for (QuickRoleInfo quickRoleInfo1 : gameEngine.getModuleHandler().getCurrentModule().getRoles()) {
            if (quickRoleInfo1.getName().replace(" ", "").equalsIgnoreCase(roleName)) {
                quickRoleInfo = quickRoleInfo1;
                break;
            }
        }

        if (quickRoleInfo == null) {
            player.sendMessage(CC.error("Ce rôle n'existe pas."));
            return;
        }

        Module module = gameEngine.getModuleHandler().getCurrentModule();
        GameProfile profile = gameEngine.getProfileHandler().getProfile(target);
        if (profile.getRole() != null) {
            Role role = profile.getRole();
            HandlerList.unregisterAll(role);
            for (Power power : role.getPowers()) {
                HandlerList.unregisterAll(power);
            }
        }
        profile.setRole(null);
        player.getActivePotionEffects().forEach(potionEffect -> player.removePotionEffect(potionEffect.getType()));

        Role role = quickRoleInfo.getRoleClass().getDeclaredConstructor(module.getPlugin().getClass(), GameProfile.class)
                .newInstance(module.getPlugin(), profile);
        Bukkit.getServer().getPluginManager().registerEvents(role, gameEngine);

        profile.setRole(role);
        profile.setCamp(quickRoleInfo.getCamp());
        profile.setOriginalCamp(quickRoleInfo.getCamp());

        role.onDistribute(profile, target);
        role.giveItemsToPlayer();

        role.onDay(target);
        target.setHealth(target.getMaxHealth());

        gameEngine.getModuleHandler().sendRoleDescription(target, role);
        role.onDescription(target);
    }

    @SubCommand(names = "add", description = "Ajouter une couleur", priority = 6)
    public void addRole(Player player, @Param(name = "joueur") Player target, @Param(name = "camp") Camp camp) {
        GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
        GameProfile targetProfile = gameEngine.getProfileHandler().getProfile(target);

        profile.getColor().setColor(targetProfile, camp);
        player.sendMessage(CC.prefix("Vous avez ajouté le joueur " + camp.getColor() + target.getName() + " §fà votre liste personnelle."));
    }

    @SubCommand(names = {"color"}, description = "Ajouter une couleur", priority = 5)
    public void addColor(Player player, @Param(name = "joueur", baseValue = "self") Player target) {
        if (target.equals(player)) {
            BukkitAPI.getMenuHandler().openMenu(player, new ColorMenu(gameEngine));
            return;
        }

        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(target);
        BukkitAPI.getMenuHandler().openMenu(player, new ColorChangeMenu(gameEngine, gameProfile, null));
    }

    @SubCommand(names = "pack", description = "Appliquer le pack de texture", priority = 7)
    public void applyPack(Player player) {
        if (gameEngine.getModuleHandler().getPack() == null) {
            player.sendMessage(CC.error("Il semblerait que le pack de ressource n'est pas été configuré."));
            return;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new PackMenu(gameEngine));
    }
}
