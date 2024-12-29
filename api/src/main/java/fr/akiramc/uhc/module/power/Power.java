package fr.akiramc.uhc.module.power;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.events.game.list.player.list.GamePowerPreUsePlayerEvent;
import fr.akiramc.uhc.events.game.list.player.list.GamePowerUsePlayerEvent;
import fr.akiramc.uhc.module.power.defaults.BlockPlacePower;
import fr.akiramc.uhc.module.power.defaults.CommandPower;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public abstract class Power implements Listener {
    public static final int NONE = -1;

    protected GameProfile profile;

    protected final List<RestrictionType> restrictions = new ArrayList<>();
    protected final Cooldown cooldown;

    protected final List<Power> linkedPowers = new ArrayList<>();

    protected int cooldownAmount;
    protected int maxUses;
    protected int uses = 0;

    protected boolean cloned = false;
    private boolean roleDescriptionDisplay = false;

    private long lastUse = -1;

    public Power(GameProfile profile, int cooldown, int maxUses) {
        this.profile = profile;
        this.cooldownAmount = cooldown;
        this.maxUses = maxUses;

        if (cooldownAmount != -1) {
            this.restrictions.add(RestrictionType.COOLDOWN);
        }

        if (this.maxUses != -1) {
            this.restrictions.add(RestrictionType.USES);
        }

        this.cooldown = new Cooldown(profile, this.getPowerName(), null);

        Bukkit.getPluginManager().registerEvents(this, GameAPI.getPlugin());
    }

    public void setProfile(GameProfile profile) {
        this.profile = profile;
    }

    public abstract String getPowerName();

    public abstract ChatColor getColor();

    public abstract boolean onEnable(Player player);

    public String getDefaultPowerName() {
        return this.getPowerName();
    }

    public ChatColor getDefaultColor() {
        return this.getColor();
    }

    public boolean isSpectatorAccessible() {
        return false;
    }

    public List<String> getDescription() {
        return new ArrayList<>();
    }

    public boolean isClonable() {
        return false;
    }

    public boolean isSendCooldownMessage() {
        return true;
    }

    public boolean isBypassDisabler() {
        return false;
    }

    public List<Power> getLinkedPowers() {
        return linkedPowers;
    }

    public boolean hasRestriction(RestrictionType restriction) {
        return restrictions.contains(restriction);
    }

    public int getCooldownAmount() {
        return cooldownAmount;
    }

    public void setCooldownAmount(int cooldownAmount) {
        this.cooldownAmount = cooldownAmount;
    }

    public boolean isRoleDescriptionDisplay() {
        return roleDescriptionDisplay;
    }

    public void setRoleDescriptionDisplay(boolean roleDescriptionDisplay) {
        this.roleDescriptionDisplay = roleDescriptionDisplay;
    }

    public int getMaxUses() {
        return maxUses;
    }

    public void setMaxUses(int maxUses) {
        this.maxUses = maxUses;
    }

    public Cooldown getCooldown() {
        return cooldown;
    }

    public int getUses() {
        return uses;
    }

    public void setUses(int uses) {
        this.uses = uses;
    }

    public boolean isCloned() {
        return cloned;
    }

    public void setCloned(boolean cloned) {
        this.cloned = cloned;
    }

    public <T extends Power> T getPower(Class<T> clazz) {
        if (profile == null || profile.getRole() == null) {
            return null;
        }

        return profile.getRole().getPower(clazz);
    }

    public boolean usePower(Player player) {
        GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(player);
        if ((!gameProfile.isAlive() || gameProfile.getDeathProcess() != null) && !this.isSpectatorAccessible()) {
            player.sendMessage(CC.prefix("§cTu ne peux pas utiliser de pouvoir en étant mort.", CC.GAME_PREFIX));
            return false;
        }

        if (gameProfile.isPowerDisabled() && !isBypassDisabler()) {
            player.sendMessage(CC.prefix("§cTes pouvoirs sont actuellement désactivés.", CC.GAME_PREFIX));
            return false;
        }

        if (lastUse != -1L && System.currentTimeMillis() - lastUse < 200L && !(this instanceof BlockPlacePower)) {
            return false;
        }
        lastUse = System.currentTimeMillis();

        if (this instanceof ItemPower itemPower) {
            if (itemPower.isSneakDisabled() && player.isSneaking()) {
                return false;
            }

            if (itemPower.isOnlySneaking() && !player.isSneaking()) {
                return false;
            }

            if (itemPower.onPreInteraction(player)) {
                return false;
            }
        }

        if (this instanceof CommandPower commandPower) {
            if (commandPower.onPreCommand(player)) {
                return false;
            }
        }

        if (hasRestriction(RestrictionType.USES) && uses >= maxUses) {
            player.sendMessage(CC.prefix("§cTu as atteint la limite de §4" + maxUses + "§c utilisations.", CC.GAME_PREFIX));
            return false;
        }

        if (hasRestriction(RestrictionType.COOLDOWN) && (isSendCooldownMessage() ? cooldown.hasCooldown(player) :
                cooldown.hasCooldown())) {
            return false;
        }

        GamePowerPreUsePlayerEvent event = new GamePowerPreUsePlayerEvent(player, gameProfile, this);
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled()) {
            return false;
        }

        if (!this.onEnable(player)) {
            return false;
        }

        GamePowerUsePlayerEvent useEvent = new GamePowerUsePlayerEvent(player, gameProfile, this);
        Bukkit.getPluginManager().callEvent(useEvent);

        uses++;

        if (this.hasRestriction(RestrictionType.COOLDOWN)) {
            cooldown.setCooldown(cooldownAmount);
            cooldown.start();
        }

        return true;
    }

    public boolean hasPower(Player player) {
        if (!profile.getUniqueId().equals(player.getUniqueId())) {
            return false;
        }
        return profile.getRole() != null && profile.getRole().getPowers().contains(this);
    }

    public boolean hasPower(GameProfile gameProfile) {
        if (gameProfile == null) {
            return false;
        }
        return gameProfile.getRole() != null && gameProfile.getRole().getPowers().contains(this);
    }

    protected boolean hasSword(Player player) {
        return player.getItemInHand() != null && player.getItemInHand().getType().name().contains("SWORD");
    }

    @Nullable
    public Player getPlayer() {
        return this.profile == null || !profile.isAlive() ? null : this.profile.getPlayer();
    }
}
