package fr.rhodless.uhc.help;

import fr.rhodless.uhc.profile.info.GameProfile;
import fr.rhodless.uhc.GameEngine;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EngineHelpHandler implements HelpHandler {
    private final GameEngine plugin;

    public Map<String, Help> helps = new HashMap<>();

    public EngineHelpHandler(GameEngine plugin) {
        this.plugin = plugin;
    }

    @Override
    public Collection<Help> getHelps() {
        return helps.values();
    }

    @Override
    public Help getHelp(String reportId) {
        return helps.get(reportId);
    }

    @Override
    public String addHelp(Help help) {
        String reportId = UUID.randomUUID().toString().substring(0, 6);

        helps.put(reportId, help);

        return reportId;
    }

    @Override
    public boolean canReport(Player player) {
        GameProfile profile = plugin.getProfileHandler().getProfile(player);
        for (Help help : this.getHelps()) {
            if (!help.getProfile().equals(profile)) {
                continue;
            }

            long time = help.getTime();
            if (System.currentTimeMillis() - time < 30000L) {
                return false;
            }
        }

        return true;
    }
}
