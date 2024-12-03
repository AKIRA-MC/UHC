package fr.akiramc.uhc.module;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.shared.API;
import fr.akiramc.shared.match.Match;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchUHC;
import fr.akiramc.shared.mode.impl.UHCMode;
import fr.akiramc.shared.mode.price.ModePrice;
import fr.akiramc.shared.profile.Profile;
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
    private final String modeId;
    private final ModePrice modePrice;

    private final MatchData<? extends Match> matchData;

    public Module() {
        this.modeId = API.getServerHandler().getServerOption("mode-id");
        UHCMode mode = API.getModeHandler().getMode(modeId);
        this.modePrice = mode.getPrice();
        this.matchData = mode.getStatistics().getMatchClass() == null || !mode.getStatistics().isEnable() ? null : API.getMatchHandler().createMatch(mode.getStatistics().getMatchClass());
    }

    public String getDisplayName(){
        return API.getModeHandler().getMode(modeId).getDisplayName();
    }

    public abstract boolean hasRoles();

    public abstract String getCommandPrefix();

    public abstract List<Camp> getCamps();

    public abstract List<QuickRoleInfo> getRoles();

    public abstract ChatColor getMainColor();

    public abstract ChatColor getSecondaryColor();

    public abstract <T extends JavaPlugin> T getPlugin();

    public String getColoredName() {
        return getMainColor() + getDisplayName();
    }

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
        return API.getModeHandler().getMode(modeId).getDisplayName();
    }

    public String getDocumentURL() {
        return API.getModeHandler().getMode(modeId).getDocumentation();
    }

    public String getVersion() {
        return API.getModeHandler().getMode(modeId).getVersion();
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

    public final MatchData<? extends Match> getMatchData() {
        return matchData;
    }

    public ModePrice getModePrice() {
        return modePrice;
    }

    public void onSave(GameProfile gameProfile, Profile profile) {
    }

    public String getModeId() {
        return modeId;
    }
}
