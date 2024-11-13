package fr.akiramc.uhc.module;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.shared.API;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchUHC;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCGameMode;
import fr.akiramc.shared.statistics.model.StatisticModel;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class Module {
    private final String name;
    private final String documentURL;
    private final String version;

    private final MatchData<? extends MatchUHC> matchData;

    public Module(String name, String documentURL, String version, Class<? extends MatchUHC> matchClass) {
        this.name = name;
        this.documentURL = documentURL;
        this.version = version;

        this.matchData = matchClass == null ? null : API.getMatchHandler().createMatch(matchClass);
    }

    public Module(String name, String documentURL, String version) {
        this(name, documentURL, version, null);
    }


    public abstract UHCGameMode getGameMode();

    public abstract String getDisplayName();

    public abstract boolean hasRoles();

    public abstract String getCommandPrefix();

    public abstract List<Camp> getCamps();

    public abstract List<QuickRoleInfo> getRoles();

    public abstract ChatColor getMainColor();

    public abstract ChatColor getSecondaryColor();

    public abstract <T extends JavaPlugin> T getPlugin();

    public abstract String getColoredName();

    public abstract Camp getSoloCamp();

    public abstract ItemStack getItemStack();

    public abstract Pair<GameProfile, Integer> getTopKiller();

    public abstract Pair<GameProfile, Integer> getTopDamager();

    public void onStart() {
    }

    public void onEnd(long gameDuration) {
    }

    public void onEpisode(int episode) {
    }

    public void onDay() {
    }

    public void onNight() {
    }

    public void onRoles() {
    }

    public boolean isAnnounceDeath() {
        return true;
    }

    public boolean isWaitBeforeDeath() {
        return true;
    }

    public boolean isDropStuff() {
        return true;
    }

    public boolean hasTeam() {
        return false;
    }

    public boolean mustSaveMatch(long gameDuration) {
        return false;
    }

    public String getName() {
        return name;
    }

    public String getDocumentURL() {
        return documentURL;
    }

    public String getVersion() {
        return version;
    }

    public SidebarAddon getModuleAddon() {
        return null;
    }

    public int getOverridePlayerCount(Player player) {
        return -1;
    }

    public Map<String, String> getAdditionalInformation(GameProfile gameProfile) {
        return new HashMap<>();
    }

    public Map<Integer, Button> getCustomButtons(Menu menu) {
        return new HashMap<>();
    }

    public Menu getGroupsMenu(Menu menu) {
        return null;
    }

    public final MatchData<? extends MatchUHC> getMatchData() {
        return matchData;
    }

    public void incrementStatistics(GameProfile gameProfile, StatisticModel statisticModel) {
    }

    public void onSave(GameProfile gameProfile, Profile profile) {
    }
}
