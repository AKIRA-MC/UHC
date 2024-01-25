package fr.akiramc.uhc.utils;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RoleUtils {
    public static List<GameProfile> getPlayersAliveInCamp(Camp camp) {
        List<GameProfile> list = new ArrayList<>();
        for (UUID player : GameAPI.getGameHandler().getPlayers()) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(player);
            if (gameProfile != null) {
                if (gameProfile.getCamp() != null && gameProfile.getCamp().equals(camp)) {
                    if (gameProfile.isAlive()) {
                        list.add(gameProfile);
                    }
                }
            }
        }

        return list;
    }

    public static List<GameProfile> getPlayersInCamp(Camp camp) {
        List<GameProfile> list = new ArrayList<>();
        for (UUID player : GameAPI.getGameHandler().getPlayers()) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(player);
            if (gameProfile != null) {
                if (gameProfile.getCamp() != null && gameProfile.getCamp().equals(camp)) {
                    list.add(gameProfile);
                }
            }
        }

        return list;
    }

    public static void knowsRole(Player player, QuickRoleInfo info) {
        Role role = GameAPI.getProfileHandler().getProfile(player).getRole();
        if (role == null) {
            return;
        }

        role.knowsRole(info);
    }

    public static boolean hasRole(UUID uniqueId, QuickRoleInfo info) {
        for (GameProfile gameProfile : findPlayers(info)) {
            if (gameProfile.getUniqueId().equals(uniqueId)) {
                return true;
            }
        }

        return false;
    }

    public static boolean hasRole(GameProfile gameProfile, QuickRoleInfo info) {
        return hasRole(gameProfile.getUniqueId(), info);
    }

    public static boolean hasRole(Player player, QuickRoleInfo info) {
        return hasRole(player.getUniqueId(), info);
    }

    public static List<GameProfile> findPlayers(QuickRoleInfo info) {
        List<GameProfile> list = new ArrayList<>();
        for (UUID uuid : GameAPI.getGameHandler().getPlayers()) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(uuid);
            if (gameProfile == null) {
                continue;
            }

            if (info.getRoleClass() == null) {
                continue;
            }

            if (gameProfile.getRole() != null && gameProfile.getRole().getClass().getSimpleName().equals(info.getRoleClass().getSimpleName())) {
                list.add(gameProfile);
            }

        }
        return list;
    }

    public static GameProfile findPlayer(QuickRoleInfo info) {
        if (info.getRoleClass() == null) {
            return null;
        }

        for (UUID uuid : GameAPI.getGameHandler().getPlayers()) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(uuid);
            if (gameProfile != null) {
                if (gameProfile.getRole() != null && gameProfile.getRole().getClass().getSimpleName().equals(
                        info.getRoleClass().getSimpleName())) {
                    return gameProfile;
                }
            }
        }
        return null;
    }
}
