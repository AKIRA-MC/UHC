package fr.akiramc.uhc.utils;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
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
            if (gameProfile != null && gameProfile.getCamp() != null && gameProfile.getCamp().equals(camp) && gameProfile.isAlive()) {
                list.add(gameProfile);
            }
        }

        return list;
    }

    public static List<GameProfile> getPlayersInCamp(Camp camp) {
        List<GameProfile> list = new ArrayList<>();
        for (UUID player : GameAPI.getGameHandler().getPlayers()) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(player);
            if (gameProfile != null && gameProfile.getCamp() != null && gameProfile.getCamp().equals(camp)) {
                list.add(gameProfile);
            }
        }

        return list;
    }

    public static boolean hasRole(GameProfile gameProfile, QuickRoleInfo info) {
        return gameProfile.getRole() != null && gameProfile.getRole().getRoleInfo().equals(info);
    }

    public static boolean hasRole(Player player, QuickRoleInfo info) {
        GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(player);
        return hasRole(gameProfile, info);
    }

    public static List<GameProfile> findPlayers(QuickRoleInfo info) {
        List<GameProfile> list = new ArrayList<>();
        for (UUID uuid : GameAPI.getGameHandler().getPlayers()) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(uuid);
            if (gameProfile != null && gameProfile.getRole() != null && gameProfile.getRole().getRoleInfo().equals(info)) {
                list.add(gameProfile);
            }
        }

        return list;
    }

    public static GameProfile findPlayer(QuickRoleInfo info) {
        for (UUID uuid : GameAPI.getGameHandler().getPlayers()) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(uuid);
            if (gameProfile != null && gameProfile.getRole() != null && gameProfile.getRole().getRoleInfo().equals(info)) {
                return gameProfile;
            }
        }
        return null;
    }
}
