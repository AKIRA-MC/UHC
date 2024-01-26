package fr.akiramc.uhc.game.timer.impl;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.game.timer.CustomTimer;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.*;

@Getter
public class RoleTimer extends CustomTimer {
    private final Map<UUID, String> metaRoles = new HashMap<>();

    public RoleTimer(GameEngine gameEngine, GameHandler gameHandler) {
        super(gameEngine, gameHandler, gameHandler.getGameConfiguration().getTimers().getRolesTimer());
    }

    @Override
    @SneakyThrows
    public void onEnable() {
        GameHandler gameHandler = GameAPI.getGameHandler();
        Module module = GameAPI.getModuleHandler().getCurrentModule();
        if (!module.hasRoles()) {
            return;
        }

        module.onRoles();
        gameHandler.setChat(false);
        Bukkit.broadcastMessage(CC.prefix("§fLe chat a été §cdésactivé §fpar la §eConsole§f."));
        List<QuickRoleInfo> roles = new ArrayList<>(gameHandler.getGameConfiguration().getEnabledRoles());
        Collections.shuffle(roles);

        Bukkit.broadcastMessage(CC.prefix("§fAttribution des §erôles §fen cours..."));

        List<UUID> alreadyDistributed = new ArrayList<>();
        for (Map.Entry<UUID, String> uuidStringEntry : metaRoles.entrySet()) {
            UUID uuid = uuidStringEntry.getKey();
            String roleName = uuidStringEntry.getValue();

            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                continue;
            }
            GameProfile profile = GameAPI.getProfileHandler().getProfile(player);

            QuickRoleInfo role = roles.stream().filter(quickRoleInfo -> quickRoleInfo.getName().replace(" ", "").equalsIgnoreCase(roleName))
                    .findFirst().orElse(null);
            if (role == null) {
                continue;
            }

            alreadyDistributed.add(uuid);
            Role roleClass = role.getRoleClass().getDeclaredConstructor(module.getPlugin().getClass(), GameProfile.class)
                    .newInstance(module.getPlugin(), profile);
            roles.remove(role);

            this.handleDistribution(profile, roleClass);
        }

        List<UUID> toKill = new ArrayList<>();
        for (UUID uuid : gameHandler.getPlayers()) {
            if (roles.isEmpty()) {
                break;
            }

            if (alreadyDistributed.contains(uuid)) {
                continue;
            }

            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                toKill.add(uuid);
                continue;
            }
            GameProfile profile = GameAPI.getProfileHandler().getProfile(player);

            Role role = roles.remove(0).getRoleClass().getDeclaredConstructor(module.getPlugin().getClass(), GameProfile.class)
                    .newInstance(module.getPlugin(), profile);

            this.handleDistribution(profile, role);
        }

        Bukkit.getOnlinePlayers().forEach(player -> player.playSound(player.getLocation(), Sound.ENDERDRAGON_GROWL, 1, 1));

        for (UUID uuid : gameHandler.getPlayers()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                continue;
            }

            GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
            Role role = profile.getRole();
            if (role != null) {
                role.onDistribute(profile, player);
                role.giveItemsToPlayer();
                role.onDay(player);
                player.setHealth(player.getMaxHealth());

                GameAPI.getModuleHandler().sendRoleDescription(player, role);
                role.onDescription(player);
            }
        }

        for (UUID uuid : toKill) {
            GameAPI.getProfileHandler().getProfile(uuid).handleDeath(null, true);
        }
    }

    private void handleDistribution(GameProfile profile, Role role) {
        try {
            Bukkit.getServer().getPluginManager().registerEvents(role, GameAPI.getPlugin());

            profile.setRole(role);
            profile.setCamp(role.getCamp());
            profile.setOriginalCamp(role.getCamp());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onSecond(int timeLeft) {
        if (timeLeft == 60 || timeLeft == 120) {
            Bukkit.broadcastMessage(CC.prefix("Annonce des §crôles §fdans §c" + (timeLeft / 60) + " §fminute(s)."));
        }
    }
}
