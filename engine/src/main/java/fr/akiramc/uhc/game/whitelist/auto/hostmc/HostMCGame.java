package fr.akiramc.uhc.game.whitelist.auto.hostmc;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.*;


@Getter
@NoArgsConstructor
@AllArgsConstructor
public class HostMCGame {
    @SerializedName("game_id")
    private String gameId;
    private List<HostMCPlayer> players = new ArrayList<>();

    public HostMCPlayer getPlayer(UUID uniqueId) {
        return players.stream()
                .filter(player -> player.getUniqueId().equals(uniqueId))
                .findFirst()
                .orElse(null);
    }
}
