package fr.akiramc.uhc.game.timer.impl;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.configuration.list.ConfigurationTeams;
import fr.akiramc.uhc.game.team.Team;
import fr.akiramc.uhc.game.timer.CustomTimer;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.GameProfileHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

@Getter
public class RoleTimer extends CustomTimer {
    public RoleTimer(GameEngine gameEngine, GameHandler gameHandler) {
        super(gameEngine, gameHandler, gameHandler.getGameConfiguration().getTimers().getRolesTimer());
    }

    @Override
    public void onSecond(int timeLeft) {
        Module module = gameEngine.getModuleHandler().getCurrentModule();
        if (!module.hasRoles()) {
            return;
        }

        if (timeLeft >= 1 && timeLeft <= 5) {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                onlinePlayer.playSound(onlinePlayer.getLocation(), Sound.ORB_PICKUP, 1, 1);
                onlinePlayer.sendMessage(CC.prefix("Annonce des §6rôles§f dans §b" + timeLeft + " secondes§f...", CC.GAME_PREFIX));
            }
        }
    }

    @Override
    public void onEnable() {
        Module module = gameEngine.getModuleHandler().getCurrentModule();
        GameProfileHandler profileHandler = gameEngine.getProfileHandler();
        if (!module.hasRoles()) {
            return;
        }

        module.onRoles();
        gameHandler.setChat(false);
        gameHandler.getGameConfiguration().getTeams().setTeamView(ConfigurationTeams.TeamView.NONE);
        List<QuickRoleInfo> roles = new ArrayList<>(gameHandler.getGameConfiguration().getEnabledRoles());
        Collections.shuffle(roles);
        Collections.shuffle(gameHandler.getPlayers());

        List<UUID> affectedPlayers = new ArrayList<>();

        for (UUID uuid : gameHandler.getPlayers()) {
            if (roles.isEmpty()) {
                break;
            }

            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                continue;
            }
            GameProfile profile = profileHandler.getProfile(player);
            if (profile.getForcedRole() == null) {
                continue;
            }

            QuickRoleInfo forceRole = profile.getForcedRole();
            profile.setForcedRole(null);
            if (!roles.contains(forceRole) || profile.getRole() != null) {
                continue;
            }

            roles.remove(forceRole);
            attributeRole(profile, forceRole);
            affectedPlayers.add(uuid);
        }

        if (module.isRoleDistributionPerTeam()) {
            distributeRolesByTeam(roles, affectedPlayers, profileHandler);
        } else {
            distributeRolesByPlayer(roles, affectedPlayers, profileHandler);
        }

        List<UUID> toKill = new ArrayList<>();
        for (UUID uuid : gameHandler.getPlayers()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                toKill.add(uuid);
            }
        }

        Bukkit.getOnlinePlayers().forEach(player -> player.playSound(player.getLocation(), Sound.ENDERDRAGON_GROWL, 1, 1));

        for (UUID uuid : affectedPlayers) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                continue;
            }

            GameProfile profile = profileHandler.getProfile(player);
            Role role = profile.getRole();
            if (role != null) {
                role.onDistribute(profile, player);
                role.giveItemsToPlayer();
                player.setHealth(player.getMaxHealth());

                gameEngine.getModuleHandler().sendRoleDescription(player, role);
                role.onDescription(player);
            }
        }

        for (UUID uuid : toKill) {
            profileHandler.getProfile(uuid).handleDeath(null, true);
            gameEngine.getGameHandler().getPlayingPlayers().remove(uuid);
        }
    }

    private void distributeRolesByTeam(List<QuickRoleInfo> roles, List<UUID> affectedPlayers, GameProfileHandler profileHandler) {
        List<QuickRoleInfo> completeRolesList = new ArrayList<>(roles);

        Map<Team, List<GameProfile>> playersByTeam = new HashMap<>();

        for (UUID uuid : gameHandler.getPlayers()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                continue;
            }

            GameProfile profile = profileHandler.getProfile(player);
            if (profile.getRole() != null) {
                continue;
            }

            Team team = profile.getTeam();
            if (team != null) {
                playersByTeam.computeIfAbsent(team, k -> new ArrayList<>()).add(profile);
            }
        }

        List<Team> teams = new ArrayList<>(playersByTeam.keySet());
        Collections.shuffle(teams);

        for (Team team : teams) {
            List<GameProfile> teamMembers = playersByTeam.get(team);
            if (teamMembers.isEmpty()) {
                continue;
            }

            List<QuickRoleInfo> teamRoles = new ArrayList<>(completeRolesList);
            Collections.shuffle(teamRoles);
            Collections.shuffle(teamMembers);

            for (GameProfile profile : teamMembers) {
                if (teamRoles.isEmpty()) {
                    break;
                }

                QuickRoleInfo roleInfo = teamRoles.removeFirst();
                attributeRole(profile, roleInfo);
                affectedPlayers.add(profile.getUniqueId());
            }
        }
    }

    private void distributeRolesByPlayer(List<QuickRoleInfo> roles, List<UUID> affectedPlayers, GameProfileHandler profileHandler) {
        for (UUID uuid : gameHandler.getPlayers()) {
            if (roles.isEmpty()) {
                break;
            }

            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                continue;
            }

            GameProfile profile = profileHandler.getProfile(player);
            if (profile.getRole() != null) {
                continue;
            }

            QuickRoleInfo roleInfo = roles.removeFirst();
            attributeRole(profile, roleInfo);
            affectedPlayers.add(uuid);
        }
    }

    private void attributeRole(GameProfile profile, QuickRoleInfo roleInfo) {
        Module module = gameEngine.getModuleHandler().getCurrentModule();
        try {
            Role role = roleInfo.getRoleClass().getDeclaredConstructor(module.getPlugin().getClass(), GameProfile.class).newInstance(module.getPlugin(), profile);
            this.handleDistribution(profile, role);
        } catch (Exception e) {
            System.out.println("Une erreur est survenue lors de la distribution des rôles... (" + roleInfo.getName() + ")");
        }
    }

    private void handleDistribution(GameProfile profile, Role role) {
        Bukkit.getServer().getPluginManager().registerEvents(role, gameEngine);

        Camp camp = role.getCamp();
        Team team = camp.getTeam();

        if (team != null && profile.getTeam() == null) {
            profile.setTeam(team);
            profile.setOriginalTeam(team);
        }

        profile.setRole(role);
    }
}