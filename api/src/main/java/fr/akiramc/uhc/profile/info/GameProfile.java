package fr.akiramc.uhc.profile.info;

import com.mojang.authlib.properties.Property;
import fr.akiramc.shared.statistics.StatisticData;
import fr.akiramc.shared.statistics.defaults.RoleStatisticData;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.color.ProfileColor;
import fr.akiramc.uhc.profile.info.death.ProfileDeath;
import fr.akiramc.uhc.profile.info.fight.ProfileFight;
import fr.akiramc.uhc.profile.info.plate.ProfilePlate;
import net.minecraft.server.v1_8_R3.EntityPlayer;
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

    void teleportToLobby();

    void clearInventory();

    void refreshHotbar();

    void refreshHotbar(boolean staff, GameMode gameMode);

    void setSpectator();

    void setSpectator(boolean staff);

    Player getPlayer();

    boolean isMainHost();

    boolean hasHostAccess();

    void handleDeath(Player killer, boolean disconnect);

    void sendFakeSpectatorProfileFor(Player player);

    void deleteFakeSpectatorProfileFor(Player player);

    void showRealProfileFor(Player target);

    void handleDeath(Player killer, boolean disconnect, int announceAfter);

    void handleDeath(Player killer);

    void sendDeathMessage(Player reader, boolean disconnect, int announceAfter);

    void sendDeathMessage(boolean disconnect, int announceAfter);

    Camp getCamp();

    void setCamp(@Nullable Camp camp);

    Camp getOriginalCamp();

    void setOriginalCamp(Camp camp);

    boolean isSoloButInCamp();

    void setSoloButInCamp(boolean soloButInCamp);

    <T extends Role> T getRole();

    void setRole(@Nullable Role role);

    boolean isAlive();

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

    ProfileFight getFight();

    ProfileColor getColor();

    <T> T getData();

    void setData(Object data);

    boolean isNPC();

    QuickRoleInfo getForcedRole();

    void setForcedRole(QuickRoleInfo roleInfo);

    boolean isObfuscatedDeath();

    void setObfuscatedDeath(boolean obfuscatedDeath);
}
