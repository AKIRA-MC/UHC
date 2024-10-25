package fr.akiramc.uhc.game.whitelist.auto.info;

import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.whitelist.EngineWhitelistAutoInfo;
import fr.akiramc.uhc.game.whitelist.auto.hostmc.HostMCGame;
import lombok.Getter;
import okhttp3.Request;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@Getter
public class HostMCInfo {
    private static final String ENDPOINT = "https://api.host-mc.fr/v1/games/%s/autowhitelist";

    private String authorization;

    private final GameEngine gameEngine;
    private final EngineWhitelistAutoInfo whitelistInfo;

    public HostMCInfo(GameEngine gameEngine, EngineWhitelistAutoInfo whitelistInfo) {
        this.gameEngine = gameEngine;
        this.whitelistInfo = whitelistInfo;

        this.authorization = gameEngine.getPlugin().getConfig().getString("host-mc-authorization");
    }

    public String getName() {
        return "Host-MC";
    }

    public Class<?> getGameClass() {
        return HostMCGame.class;
    }

    public Request getRequest() {
        EngineGameHandler gameHandler = gameEngine.getGameHandler();

        List<String> players = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (profile != null && !profile.getStaff().isStaff()) {
                players.add(player.getName());
            }
        }

        String format = ENDPOINT.formatted(whitelistInfo.getCode());
        String newEndpoint = players.isEmpty() ? format : format + "?players=" + String.join(",", players);

        return new Request.Builder()
                .header("Authorization", authorization)
                .url(newEndpoint)
                .build();
    }
}
