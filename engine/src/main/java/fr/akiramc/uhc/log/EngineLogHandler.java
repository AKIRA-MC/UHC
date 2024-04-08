package fr.akiramc.uhc.log;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.log.listener.LogListener;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

import javax.annotation.Nullable;
import java.util.*;

public class EngineLogHandler implements LogHandler {
    private final GameEngine gameEngine;

    private final Map<UUID, EngineLogProfile> logProfilesMap = new HashMap<>();

    public EngineLogHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        PluginManager pluginManager = gameEngine.getServer().getPluginManager();
        pluginManager.registerEvents(new LogListener(gameEngine, gameEngine.getGameHandler(), this), gameEngine);
    }

    @Override
    public Collection<LogProfile> getLogProfiles() {
        return Collections.unmodifiableCollection(logProfilesMap.values());
    }

    @Nullable
    @Override
    public LogProfile getLogProfile(UUID uniqueId) {
        return logProfilesMap.get(uniqueId);
    }

    @Override
    public LogProfile getLogProfile(Player player) {
        return logProfilesMap.computeIfAbsent(player.getUniqueId(), uuid -> new EngineLogProfile(player));
    }

    @Override
    public void announceLog(Player author, AbstractLog log) {

        if (!log.isAnnounce()) {
            return;
        }

        ProfileHandler profileHandler = API.getProfileHandler();

        for (Player player : Bukkit.getOnlinePlayers()) {
            Profile profile = profileHandler.getProfile(player.getUniqueId());

            if (profile == null) {
                continue;
            }

            ProfileStaff staff = profile.getStaff();

            if (!staff.isStaff()) {
                continue;
            }

            TextComponent message = new TextComponent(CC.prefix(log.getAnnounceMessage()));
            message.addExtra(" ");
            message.addExtra("§8[§eTP§8]");
            message.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tp " + author.getName()));
            player.spigot().sendMessage(message);
        }
    }
}
