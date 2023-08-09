package fr.rhodless.uhc.command;

import fr.rhodless.bukkit.command.annotations.Command;
import fr.rhodless.bukkit.command.annotations.MainCommand;
import fr.rhodless.bukkit.command.annotations.Param;
import fr.rhodless.bukkit.command.annotations.SubCommand;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.shared.rank.RankWeight;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.module.Module;
import fr.rhodless.uhc.module.role.QuickRoleInfo;
import fr.rhodless.uhc.module.role.Role;
import fr.rhodless.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;

import java.text.DecimalFormat;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@RequiredArgsConstructor
@MainCommand(displayName = "Module", names = "module", description = "Commandes du mode de jeu", helpCommand = "help")
public class ModuleCommand {
    private final GameEngine gameEngine;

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
    @SubCommand(names = "forcerole", disableHelp = true, description = "Forcer un rôle à un joueur", weight = RankWeight.ADMIN)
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

        role.onDistribute(profile, target);
        role.giveItemsToPlayer();

        role.onDay(target);
        target.setHealth(target.getMaxHealth());

        GameAPI.getModuleHandler().sendRoleDescription(target, role);
        role.onDescription(target);
    }
}
