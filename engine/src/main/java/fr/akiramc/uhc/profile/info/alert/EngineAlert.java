package fr.akiramc.uhc.profile.info.alert;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

@Getter
@RequiredArgsConstructor
public abstract class EngineAlert implements Alert {
    protected final GameEngine gameEngine;

    private final String name;
    private final ItemStack icon;
    private final long time;

    protected Map<String, String> variables = new HashMap<>();

    public void alert(GameProfile gameProfile) {
        String baseMessage = getMessage(gameProfile);
        if (baseMessage == null) {
            return;
        }

        String message = CC.prefix(baseMessage);

        TextComponent component = new TextComponent(message);
        component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tp " + gameProfile.getName()));

        boolean privateServer = gameEngine.getGameHandler().isPrivateServer();

        for (Player player : Bukkit.getOnlinePlayers()) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            ProfileStaff profileStaff = profile.getStaff();
            GameProfile alertedProfile = gameEngine.getProfileHandler().getProfile(player.getUniqueId());

            if (alertedProfile.isAlive()) {
                continue;
            }

            if ((alertedProfile.hasHostAccess() || profileStaff.isStaff()) && privateServer && alertedProfile.getAlert().isAlerted()) {
                player.spigot().sendMessage(component);
                continue;
            }

            if (profileStaff.isStaff() && alertedProfile.getAlert().isAlerted()) {
                player.spigot().sendMessage(component);
            }
        }
    }

    @Override
    public boolean isActive() {
        return false;
    }

    @Override
    public void onEnable() {

    }

    public abstract String getMessage(GameProfile gameProfile);
}
