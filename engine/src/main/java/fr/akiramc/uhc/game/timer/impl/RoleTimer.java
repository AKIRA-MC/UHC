package fr.akiramc.uhc.game.timer.impl;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.module.Module;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.game.timer.CustomTimer;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class RoleTimer extends CustomTimer {
    public RoleTimer() {
        super(GameAPI.getGameHandler().getGameConfiguration().getTimers().getRolesTimer());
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
        for (UUID uuid : gameHandler.getPlayers()) {
            if (roles.size() == 0) {
                break;
            }
            Player player = Bukkit.getPlayer(uuid);

            if (player == null) {
                GameAPI.getProfileHandler().getProfile(uuid).handleDeath(null, true);
                continue;
            }

            Role role = roles.remove(0).getRoleClass().getDeclaredConstructor().newInstance();
            GameProfile profile = GameAPI.getProfileHandler().getProfile(player);

            try {
                Bukkit.getServer().getPluginManager().registerEvents(role, GameAPI.getPlugin());

                profile.setRole(role);
                profile.setCamp(role.getCamp());
                profile.setOriginalCamp(role.getCamp());

                role.onDistribute(profile, player);
                role.giveItemsToPlayer();

                role.onDay(player);
                player.setHealth(player.getMaxHealth());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // send role description
        Bukkit.getScheduler().runTaskLater(GameAPI.getPlugin(), () -> {
            for (UUID uuid : gameHandler.getPlayers()) {
                Player player = Bukkit.getPlayer(uuid);
                if (player == null) {
                    return;
                }

                GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
                Role role = profile.getRole();
                if (role != null) {
                    GameAPI.getModuleHandler().sendRoleDescription(player, role);
                    role.onDescription(player);
                }
            }
        }, 10);
    }

    @Override
    public void onSecond(int timeLeft) {
        if (timeLeft == 60 || timeLeft == 120) {
            Bukkit.broadcastMessage(CC.prefix("Annonce des §crôles §fdans §c" + (timeLeft / 60) + " §fminute(s)."));
        }
    }
}
