package fr.akiramc.uhc.module.power;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.events.game.list.player.list.GamePowerUsePlayerEvent;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public abstract class Power implements Listener {
    private final List<RestrictionType> restrictions = new ArrayList<>();
    private final Cooldown cooldown;
    private final List<Power> linkedPowers = new ArrayList<>();
    private final List<String> metadata = new ArrayList<>();
    private boolean roleDescriptionDisplay = false;
    private int cooldownAmount;
    private int maxUses;
    private int uses = 0;
    private boolean cloned = false;

    public Power(int cooldown, int maxUses, String... metadata) {
        this.cooldownAmount = cooldown;
        this.maxUses = maxUses;

        if (cooldownAmount != -1) {
            this.restrictions.add(RestrictionType.COOLDOWN);
        }

        if (this.maxUses != -1) {
            this.restrictions.add(RestrictionType.USES);
        }

        this.metadata.addAll(Arrays.asList(metadata));
        this.cooldown = new Cooldown(this.getPowerName(), null);

        Bukkit.getPluginManager().registerEvents(this, GameAPI.getPlugin());
    }

    public boolean hasMetadata(String metadata) {
        return this.metadata.contains(metadata);
    }

    public List<String> getMetadata() {
        return metadata;
    }

    /**
     * Permet de récupérer le nom du pouvoir
     *
     * @return le nom du pouvoir
     */
    public abstract String getPowerName();

    /**
     * Methode executée lors de l'utilisation du pouvoir
     *
     * @param player le joueur
     * @return true si le pouvoir s'est executé avec succès
     */
    public abstract boolean onEnable(Player player);

    public List<String> getDescription() {
        return new ArrayList<>();
    }

    /**
     * Permet de récupérer le cooldown du pouvoir
     *
     * @param restriction la restriction
     * @return true si le pouvoir a la restriction
     */
    public boolean hasRestriction(RestrictionType restriction) {
        return getRestrictions().contains(restriction);
    }

    public <T extends Power> T getPower(Class<T> clazz) {
        GameProfile gameProfile = this.getProfile();

        if (gameProfile == null || gameProfile.getRole() == null) {
            return null;
        }

        return gameProfile.getRole().getPower(clazz);
    }

    /**
     * Permet de récupérer les restrictions du pouvoir.
     *
     * @return les restrictions du pouvoir
     */
    public List<RestrictionType> getRestrictions() {
        return this.restrictions;
    }

    public boolean canBeClonedToOtherRole() {
        return true;
    }

    /**
     * Méthode executée lorsqu'un joueur essaye d'utiliser le pouvoir.
     * Cette méthode est appelée avant onEnable, elle permet de vérifier si le joueur peut utiliser le pouvoir.
     *
     * @param player le joueur
     * @return true si le joueur peut utiliser le pouvoir
     */
    public boolean usePower(Player player) {
        GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(player);
        if ((!gameProfile.isAlive() || gameProfile.getDeathProcess() != null) && !this.shouldBeAccessibleFromSpectator()) {
            player.sendMessage(CC.error("Vous ne pouvez pas utiliser de pouvoir en étant mort."));
            return false;
        }

        if (gameProfile.isPowerDisabled() && !bypassesDisabler()) {
            player.sendMessage(CC.error("Vous ne pouvez pas utiliser de pouvoir."));
            return false;
        }

        if (this instanceof ItemPower itemPower) {
            if (itemPower.doesntWorkWhileSneaking() && player.isSneaking()) {
                return false;
            }

            if (itemPower.onlyWorksWhileSneaking() && !player.isSneaking()) {
                return false;
            }

            if (itemPower.handlePreInteraction(player)) {
                return false;
            }
        }

        if (hasRestriction(RestrictionType.COOLDOWN) && (mustSendCooldownMessage() ? cooldown.isCooldown(player) :
                cooldown.isCooldownNoMessage())) {
            return false;
        }

        if (hasRestriction(RestrictionType.USES) && uses >= maxUses) {
            player.sendMessage(CC.error("Vous avez déjà utilisé ce pouvoir §8(§7" + maxUses + "x utilisations§8)"));
            return false;
        }

        if (!this.onEnable(player))
            return false;

        uses++;
        Bukkit.getPluginManager().callEvent(new GamePowerUsePlayerEvent(player, gameProfile, this));

        if (this.hasRestriction(RestrictionType.COOLDOWN)) {
            cooldown.setCooldown(cooldownAmount);
            cooldown.task();
        }

        return true;
    }

    @SafeVarargs
    protected final <T> List<T> of(T... elements) {
        return Arrays.asList(elements);
    }

    /**
     * Permet de savoir si le joueur doit recevoir un message de cooldown.
     *
     * @return true si le joueur doit recevoir un message de cooldown
     */
    public boolean mustSendCooldownMessage() {
        return true;
    }

    /**
     * Permet de savoir si le pouvoir bypass le système de désactivation des pouvoirs.
     *
     * @return true si le pouvoir bypass le système de désactivation des pouvoirs
     */
    public boolean bypassesDisabler() {
        return false;
    }

    /**
     * Permet de récupérer le cooldown du pouvoir.
     * Pour récupérer le cooldown du pouvoir en temps réel, utilisez {@link Cooldown#getSeconds()}
     *
     * @return le cooldown du pouvoir
     */
    public int getCooldownAmount() {
        return cooldownAmount;
    }

    /**
     * Permet de définir le cooldown du pouvoir.
     *
     * @param cooldownAmount le cooldown du pouvoir
     */
    public void setCooldownAmount(int cooldownAmount) {
        this.cooldownAmount = cooldownAmount;
    }

    public boolean isRoleDescriptionDisplay() {
        return roleDescriptionDisplay;
    }

    public void setRoleDescriptionDisplay(boolean roleDescriptionDisplay) {
        this.roleDescriptionDisplay = roleDescriptionDisplay;
    }

    /**
     * Permet de récupérer le nombre d'utilisations maximum du pouvoir.
     *
     * @return le nombre d'utilisations maximum du pouvoir
     */
    public int getMaxUses() {
        return maxUses;
    }

    /**
     * Permet de définir le nombre d'utilisations maximum du pouvoir.
     *
     * @param maxUses le nombre d'utilisations maximum du pouvoir
     */
    public void setMaxUses(int maxUses) {
        this.maxUses = maxUses;
    }

    /**
     * Permet de récupérer le cooldown du pouvoir.
     *
     * @return le cooldown du pouvoir
     */
    public Cooldown getCooldown() {
        return cooldown;
    }

    /**
     * Permet de récupérer le nombre d'utilisations du pouvoir.
     *
     * @return le nombre d'utilisations du pouvoir
     */
    public int getUses() {
        return uses;
    }

    /**
     * Permet de définir le nombre d'utilisations du pouvoir.
     *
     * @param uses le nombre d'utilisations du pouvoir
     */
    public void setUses(int uses) {
        this.uses = uses;
    }

    public boolean hasPower(Player player) {
        GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(player);
        if (gameProfile == null) {
            return false;
        }
        return gameProfile.getRole() != null && gameProfile.getRole().getPowers().contains(this);
    }

    public boolean hasPower(GameProfile gameProfile) {
        if (gameProfile == null) {
            return false;
        }
        return gameProfile.getRole() != null && gameProfile.getRole().getPowers().contains(this);
    }

    public List<Power> getLinkedPowers() {
        return linkedPowers;
    }

    public String getShortName() {
        return null;
    }

    @Nullable
    public GameProfile getProfile() {
        for (UUID uuid : GameAPI.getGameHandler().getPlayers()) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(uuid);
            if (gameProfile == null) {
                continue;
            }

            if (gameProfile.getRole() != null && gameProfile.getRole().getPowers().contains(this)) {
                return gameProfile;
            }
        }

        return null;
    }

    public boolean shouldBeAccessibleFromSpectator() {
        return false;
    }

    @Nullable
    public Player getPlayer() {
        return this.getProfile() == null ? null : this.getProfile().getPlayer();
    }

    public boolean isCloned() {
        return cloned;
    }

    public void setCloned(boolean cloned) {
        this.cloned = cloned;
    }

    protected boolean hasSword(Player player) {
        return player.getItemInHand() != null && player.getItemInHand().getType().name().contains("SWORD");
    }
}
