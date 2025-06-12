package fr.akiramc.uhc.module;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.shared.API;
import fr.akiramc.shared.match.Match;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.mode.impl.uhc.UHCMode;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.event.ModuleEvent;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.game.team.Team;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public abstract class Module {
    private final String modeId;

    private final MatchData<? extends Match> matchData;

    public Module() {
        this.modeId = API.getServerHandler().getServerOption("mode-id");
        UHCMode mode = API.getModeHandler().getMode(modeId);
        this.matchData = mode.getStatistics().getMatchClass() == null ? null : API.getMatchHandler().createMatch(mode);
    }

    public String getDisplayName() {
        return API.getModeHandler().getMode(modeId).getDisplayName();
    }

    public abstract String getCommandPrefix();

    public abstract List<Camp> getCamps();

    public abstract List<QuickRoleInfo> getRoles();

    public abstract ChatColor getMainColor();

    public abstract ChatColor getSecondaryColor();

    public ChatColor getScoreboardDarkColor() {
        return getMainColor();
    }

    public ChatColor getScoreboardLightColor() {
        return getSecondaryColor();
    }

    public abstract <T extends JavaPlugin> T getPlugin();

    public abstract Camp getSoloCamp();

    public abstract ItemStack getItemStack();

    public Pair<GameProfile, Integer> getTopKiller() {
        List<GameProfile> gameProfiles = new ArrayList<>(GameAPI.getProfileHandler().getProfiles());
        gameProfiles.sort(Comparator.comparingInt(GameProfile::getKills));
        Collections.reverse(gameProfiles);

        GameProfile topKiller = gameProfiles.stream().findFirst().orElse(null);
        return topKiller == null ? null : Pair.of(topKiller, topKiller.getKills());
    }

    public Pair<GameProfile, Integer> getTopDamager() {
        List<GameProfile> gameProfiles = new ArrayList<>(GameAPI.getProfileHandler().getProfiles());
        gameProfiles.sort(Comparator.comparingDouble(GameProfile::getDamageDealt));
        Collections.reverse(gameProfiles);

        GameProfile topDamager = gameProfiles.stream().findFirst().orElse(null);
        return topDamager == null ? null : Pair.of(topDamager, (int) topDamager.getDamageDealt());
    }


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

    public boolean isForcedTeam() {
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

    public SidebarAddon getPreModuleAddon() {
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

    public void onSave(GameProfile gameProfile, Profile profile) {
    }

    public String getModeId() {
        return modeId;
    }

    public boolean isCancelVictory(Object winner) {
        return false;
    }

    public boolean isShowTimers() {
        return true;
    }

    public boolean isClassicLayout() {
        return false;
    }

    public boolean isShowKills() {
        return true;
    }

    public Menu getModuleMenu(Player player, Menu oldMenu) {
        return null;
    }

    public boolean isHideKiller() {
        return false;
    }

    public boolean isShowHealth() {
        return false;
    }

    public boolean shouldStart(Player player) {
        return false;
    }

    public boolean hasRoles() {
        return getRoles() != null && !getRoles().isEmpty();
    }

    public boolean isRoleDistributionPerTeam() {
        return false;
    }
}
