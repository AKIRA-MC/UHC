package fr.akiramc.uhc.profile.info;

import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;
import fr.akiramc.shared.statistics.StatisticData;
import fr.akiramc.shared.statistics.defaults.RoleStatisticData;
import fr.akiramc.uhc.game.team.Team;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.alert.ProfileAlert;
import fr.akiramc.uhc.profile.info.color.ProfileColor;
import fr.akiramc.uhc.profile.info.death.ProfileDeath;
import fr.akiramc.uhc.profile.info.plate.ProfilePlate;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.UUID;

public interface GameProfile {
    UUID getUniqueId();

    UUID getDisplayUniqueId();

    String getName();

    int getOfflineRemainingTime();

    void setOfflineRemainingTime(int offlineRemainingTime);

    ProfilePlate getPlate();

    void setPlate(@Nullable ProfilePlate plate);

    int getTotalExperience();

    void setTotalExperience(int totalExperience);

    int getLevel();

    void setLevel(int level);

    float getExperience();

    void setExperience(float experience);

    Location getDeathLocation();

    void setDeathLocation(Location deathLocation);

    ItemStack[] getDeathInventory();

    void setDeathInventory(ItemStack[] deathInventory);

    ItemStack[] getDeathArmor();

    void setDeathArmor(ItemStack[] deathAmor);

    ProfileDeath getDeathProcess();

    void setDeathProcess(ProfileDeath deathProcess);

    int getKills();

    void setKills(int kills);

    int getMinedDiamonds();

    void setMinedDiamonds(int minedDiamonds);

    int getMinedGold();

    void setMinedGold(int minedGold);

    int getMinedIron();

    void setMinedIron(int minedIron);

    int getGoldenApplesEaten();

    void setGoldenApplesEaten(int goldenApplesEaten);

    int getArrowsShot();

    void setArrowsShot(int arrowsShot);

    int getArrowsHit();

    void setArrowsHit(int arrowsHit);

    double getDamageTaken();

    void setDamageTaken(double damageTaken);

    double getDamageDealt();

    void setDamageDealt(double damageDealt);

    void teleportToLobby();

    void clearInventory();

    void refreshHotbar();

    void refreshHotbar(boolean staff, GameMode gameMode);

    void setSpectator();

    void setSpectator(boolean staff);

    Player getPlayer();

    boolean isMainHost();

    boolean hasHostAccess();

    void handleRandomTeleport();

    void handleScatter();

    void handleDeath(Player killer, boolean disconnect);

    void handleDeath(Player killer);

    Camp getCamp();

    Camp getOriginalCamp();

    Team getOriginalTeam();

    void setOriginalTeam(Team originalTeam);

    Team getTeam();

    void setTeam(Team team);

    <T extends Role> T getRole();

    void setRole(@Nullable Role role);

    void sendDeathMessage(boolean disconnect);

    boolean isAlive();

    boolean hasPlayed();

    void removeHealth(float health);

    void removeHealth(float health, EntityDamageEvent.DamageCause cause);

    double getHealth();

    void addHealth(float health);

    void addHealth(float health, boolean bypassEvent);

    float getAbsorptionHearts();

    void setAbsorptionHearts(float health);

    void addAbsorptionHearts(float health);

    void addDamageInvulnerability(EntityDamageEvent.DamageCause cause, long ticks);

    void addDamageInvulnerability(EntityDamageEvent.DamageCause cause, int seconds);

    boolean isIgnoreResistance();

    void setIgnoreResistance(boolean ignoreResistance);

    void removeDamageAbility(int seconds);

    boolean isPowerDisabled();

    void setPowerDisabled(boolean powersDisabled);

    void setExperienceCooldown(float cooldown);

    boolean isStunned();

    void setStun(long ticks, boolean stun);

    void removeMaxHealth(float health);

    void addMaxHealth(float health);

    void setFireTicks(int ticks, boolean overrideWater);

    void shuffleHotbar();

    void incrementMatchStatistics();

    void incrementRoleStatistics(RoleStatisticData data);

    void incrementDefaultStatistics(StatisticData data);

    int getAssists();

    void setAssists(int assists);

    String getArrowString(Location location);

    String getArrowString(Location location, boolean sameYAsPlayer, boolean showDistance);

    Collection<UUID> getRecentlyDamagedPlayers();

    void addRecentlyDamagedPlayer(UUID uuid);

    void removeRecentlyDamagedPlayer(UUID uuid);

    void setHideNametags(GameProfile target, boolean hideNametags);

    boolean isNametagsHidden(GameProfile target);

    Collection<GameProfile> getHiddenNametags();

    ProfileColor getColor();

    ProfileAlert getAlert();

    ProfileFight getFight();

    @Nullable
    MatchUHCProfile getMatchProfile();

    <T> T getData();

    void setData(Object data);

    boolean isNPC();

    QuickRoleInfo getForcedRole();

    void setForcedRole(QuickRoleInfo roleInfo);

    boolean isObfuscatedDeath();

    void setObfuscatedDeath(boolean obfuscatedDeath);

    int getPackPanelState();

    void setPackPanelState(int packPanelState);
}
