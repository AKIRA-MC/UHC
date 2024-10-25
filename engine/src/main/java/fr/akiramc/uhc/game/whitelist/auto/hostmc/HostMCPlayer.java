package fr.akiramc.uhc.game.whitelist.auto.hostmc;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class HostMCPlayer {
    @SerializedName("username")
    private String name;
    private long discordId;
    private String uuid;
    private boolean moderator;

    public UUID getUniqueId() {
        String formattedUUID = uuid.substring(0, 8) + "-" + uuid.substring(8, 12) + "-" +
                uuid.substring(12, 16) + "-" + uuid.substring(16, 20) + "-" + uuid.substring(20);
        return UUID.fromString(formattedUUID);
    }
}
