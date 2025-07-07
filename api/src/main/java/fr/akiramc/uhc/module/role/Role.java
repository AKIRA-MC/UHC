package fr.akiramc.uhc.module.role;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.game.cycle.CycleHandler;
import fr.akiramc.uhc.game.cycle.CycleState;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.module.role.effect.PermanentEffect;
import fr.akiramc.uhc.module.role.health.HealthType;
import fr.akiramc.uhc.nametag.BufferedEffectNameTag;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.With;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

import static fr.akiramc.uhc.utils.RoleUtils.findPlayers;

public abstract class Role implements Listener {
    protected GameProfile profile;

    private final Queue<Power> powers = new ConcurrentLinkedQueue<>();
    private final List<PermanentEffect> permanentEffects = Lists.newArrayList();
    private final List<QuickRoleInfo> knownRoles = Lists.newArrayList();

    private final QuickRoleInfo roleInfo;

    private double strengthAmplifier = 1D;
    private double resistanceAmplifier = 1D;
    private float speedAmplifier = 1F;

    protected boolean passivesDisabled = false;

    public Role(QuickRoleInfo roleInfo, GameProfile profile, Power... powers) {
        this.profile = profile;
        this.roleInfo = roleInfo;

        for (Power power : powers) {
            this.powers.add(power);
            power.setRoleDescriptionDisplay(true);
        }
    }

    public void setProfile(GameProfile profile) {
        this.profile = profile;
    }

    public abstract void onDistribute(GameProfile gameProfile, Player player);

    public abstract void onDescription(Player player);

    public abstract void onDay(Player player);

    public abstract void onNight(Player player);

    public abstract void onEpisode(Player player, int episode);

    public abstract void onSecond(Player player, int seconds);

    public abstract void onTick(Player player);

    public abstract String getDocURL();

    public Collection<BufferedEffectNameTag> getPlate(Player player) {
        return Collections.emptyList();
    }

    public Map<GameProfile, String> getSuffixes() {
        return Maps.newHashMap();
    }

    public Map<GameProfile, String> getPrefixes() {
        return Maps.newHashMap();
    }

    public String getDeathInformation() {
        return null;
    }

    public String getCustomPlayerName() {
        return null;
    }

    public void addPermanentEffect(PermanentEffect effect) {
        this.permanentEffects.add(effect);
    }

    public void addPermanentEffect(PotionEffectType type, int amplifier) {
        this.addPermanentEffect(new PermanentEffect(type, amplifier));
    }

    public void addPermanentEffect(PotionEffectType type) {
        this.addPermanentEffect(new PermanentEffect(type, 0));
    }

    public void addPermanentEffect(PotionEffectType type, int amplifier, boolean temporary) {
        this.addPermanentEffect(new PermanentEffect(type, amplifier, temporary));
    }

    public void addPermanentEffect(PotionEffectType type, boolean temporary) {
        this.addPermanentEffect(new PermanentEffect(type, 0, temporary));
    }

    public void removePermanentEffect(PotionEffectType type) {
        Iterator<PermanentEffect> iterator = this.permanentEffects.iterator();
        while (iterator.hasNext()) {
            PermanentEffect effect = iterator.next();
            if (effect.getType().equals(type)) {
                iterator.remove();

                Player player = this.getPlayer();
                if (player == null) {
                    continue;
                }
                PotionEffect currentEffect = player.getActivePotionEffects().stream().filter(potionEffect -> potionEffect.getType().equals(type))
                        .findFirst().orElse(null);
                if (currentEffect != null && currentEffect.getAmplifier() == effect.getAmplifier()) {
                    player.removePotionEffect(type);
                }
            }
        }
    }

    public void addNightPermanentEffect(PotionEffectType type, int amplifier) {
        this.addPermanentEffect(new PermanentEffect(type, amplifier, false, true));
    }

    public void addNightPermanentEffect(PotionEffectType type) {
        this.addPermanentEffect(new PermanentEffect(type, 0, false, true));
    }

    public void addDayPermanentEffect(PotionEffectType type, int amplifier) {
        this.addPermanentEffect(new PermanentEffect(type, amplifier, true, false));
    }

    public void addDayPermanentEffect(PotionEffectType type) {
        this.addPermanentEffect(new PermanentEffect(type, 0, true, false));
    }

    public PermanentEffect getPermanentEffect(PotionEffectType type) {
        return this.permanentEffects.stream().filter(effect -> effect.getType().equals(type)).findFirst().orElse(null);
    }

    public Collection<PermanentEffect> getPermanentEffects() {
        return Collections.unmodifiableCollection(this.permanentEffects);
    }

    public boolean hasPermanentEffect(PotionEffectType type) {
        return getPermanentEffect(type) != null;
    }

    public String getName() {
        return this.roleInfo.getName();
    }

    public Camp getCamp() {
        return this.roleInfo.getCamp();
    }

    public <T extends QuickRoleInfo> T getRoleInfo() {
        return (T) roleInfo;
    }

    public void addPower(Power power) {
        this.powers.add(power);
    }

    public void removePower(Power power) {
        this.powers.remove(power);
    }

    public void updatePermanentEffects(Player player) {
        for (PotionEffect activePotionEffect : player.getActivePotionEffects()) {
            boolean match = permanentEffects.stream().anyMatch(effect -> effect.getType().equals(activePotionEffect.getType()));

            if (activePotionEffect.getDuration() >= Integer.MAX_VALUE / 2 && !match) {
                player.removePotionEffect(activePotionEffect.getType());
            }
        }

        for (PermanentEffect effect : this.permanentEffects) {
            PotionEffect currentEffect = null;

            CycleHandler cycleHandler = GameAPI.getGameHandler().getCycleHandler();
            boolean day = cycleHandler.getCycleState() == CycleState.DAY;
            boolean night = cycleHandler.getCycleState() == CycleState.NIGHT;
            if ((effect.isOnlyDay() && !day) || (effect.isOnlyNight() && !night)) {
                PotionEffect first = player.getActivePotionEffects().stream().filter(potionEffect -> potionEffect.getType().equals(effect.getType()))
                        .findFirst().orElse(null);
                if (first != null && first.getAmplifier() == effect.getAmplifier() && first.getDuration() > 60 * 60 * 20) {
                    player.removePotionEffect(effect.getType());
                }
                continue;
            }

            for (PotionEffect activePotionEffect : player.getActivePotionEffects()) {
                if (activePotionEffect.getType().equals(effect.getType())) {
                    currentEffect = activePotionEffect;
                    break;
                }
            }

            if (currentEffect != null) {
                if (currentEffect.getAmplifier() < effect.getAmplifier()) {
                    player.addPotionEffect(effect.toPotionEffect(), true);
                }
            } else {
                player.addPotionEffect(effect.toPotionEffect());
            }
        }
    }

    protected Player getPlayer() {
        return this.profile == null || !this.profile.isAlive() ? null : this.profile.getPlayer();
    }

    protected boolean hasRole(Player player) {
        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        if (profile == null) {
            return false;
        }

        return hasRole(profile);
    }

    protected boolean hasRole(GameProfile gameProfile) {
        if (gameProfile == null || gameProfile.getRole() == null || !gameProfile.isAlive()) {
            return false;
        }

        return gameProfile.getRole().equals(this);
    }

    protected boolean hasSword(Player player) {
        return player.getItemInHand() != null && player.getItemInHand().getType().name().contains("SWORD");
    }

    public void giveItemToPlayer(Player player, ItemPower itemPower) {
        this.giveItemToPlayer(player, itemPower, -1);
    }

    public void giveItemToPlayer(Player player, ItemPower itemPower, int forceAmount) {
        itemPower.onGive(player);
        ItemStack toAdd = itemPower.getItemStack();
        if (this.canFitInventory(player, toAdd)) {
            if (forceAmount != -1L) {
                toAdd.setAmount(forceAmount);
            }

            player.getInventory().addItem(toAdd);
        } else {
            itemPower.setGiven(false);

            Bukkit.getScheduler().runTaskLater(GameAPI.getPlugin(), () -> {
                player.sendMessage(CC.prefix("§cL'item §4" + itemPower.getDefaultPowerName() + "§c n'a pas pu t'être donné. " +
                        "Utilise /claim pour récupérer vos items.", CC.GAME_PREFIX));
                player.playSound(player.getLocation(), Sound.VILLAGER_NO, 1f, 1f);
            }, 20L);
        }
    }

    public void giveItemsToPlayer() {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        for (Power power : this.getPowers()) {
            if (!(power instanceof ItemPower itemPower) || !itemPower.isGive()) {
                continue;
            }

            this.giveItemToPlayer(player, itemPower);
        }
    }

    public boolean canFitInventory(Player player, ItemStack itemStack) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item == null) {
                return true;
            }

            if (item.isSimilar(itemStack) && item.getAmount() + itemStack.getAmount() <= item.getMaxStackSize()) {
                return true;
            }
        }

        return false;
    }

    public void knowsRoles(boolean list, ChatColor color, QuickRoleInfo... info) {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        if (list) {
            List<GameProfile> players = Lists.newArrayList();;
            for (QuickRoleInfo quickRoleInfo : info) {
                players.addAll(findPlayers(quickRoleInfo));
            }

            if (players.isEmpty()) {
                return;
            }

            List<String> foundPlayers = players.stream().map(GameProfile::getName).toList();
            player.sendMessage(" §8» " + color + String.join("§f, " + color, foundPlayers));
        } else {
            for (QuickRoleInfo quickRoleInfo : info) {
                this.knowsRole(quickRoleInfo);
            }
        }
    }

    public void knowsRole(QuickRoleInfo info) {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        List<String> foundPlayers = Lists.newArrayList();
        for (GameProfile gameProfile : findPlayers(info)) {
            foundPlayers.add(gameProfile.getName());
        }
        if (foundPlayers.isEmpty())
            return;

        String nameDisplay = String.join("§f, §a", foundPlayers);
        if (foundPlayers.size() == 1) {
            player.sendMessage(CC.prefix("§fLe §c" + info.getCamp().getColor() + info.getName() + " §fde la partie est " +
                    info.getCamp().getColor() + nameDisplay, CC.GAME_PREFIX));
        } else {
            player.sendMessage(CC.prefix("§fLes §c" + info.getCamp().getColor() + info.getName() + "s §fde la partie sont §a" +
                    info.getCamp().getColor() + nameDisplay, CC.GAME_PREFIX));
        }

        this.knownRoles.add(info);
    }

    public <T extends Power> T getPower(Class<T> power) {
        for (Power power1 : this.powers) {
            if (power1.getClass().getSimpleName().equals(power.getSimpleName())) {
                return power.cast(power1);
            }
        }
        return null;
    }

    public Queue<Power> getPowers() {
        return powers;
    }

    public double getStrengthAmplifier() {
        return strengthAmplifier;
    }

    public final double getFinalStrengthAmplifier() {
        return this.strengthAmplifier;
    }

    public void setStrengthAmplifier(double strengthAmplifier) {
        this.strengthAmplifier = strengthAmplifier;
    }

    public double getResistanceAmplifier() {
        return resistanceAmplifier;
    }

    public final double getFinalResistanceAmplifier() {
        return this.resistanceAmplifier;
    }

    public void setResistanceAmplifier(double resistanceAmplifier) {
        this.resistanceAmplifier = resistanceAmplifier;
    }

    public float getSpeedAmplifier() {
        return speedAmplifier;
    }

    public final float getFinalSpeedAmplifier() {
        return this.speedAmplifier;
    }

    public void setSpeedAmplifier(float speedAmplifier) {
        this.speedAmplifier = speedAmplifier;
    }

    public HealthType getShowHealthType() {
        return HealthType.NONE;
    }

    public List<QuickRoleInfo> getKnownRoles() {
        return knownRoles;
    }

    public boolean isPassivesDisabled() {
        return passivesDisabled;
    }

    public void setPassivesDisabled(boolean passivesDisabled) {
        this.passivesDisabled = passivesDisabled;
    }

    // Description
    public boolean isHoverPowers() {
        return false;
    }

    public Map<String, List<String>> getParticularities() {
        return Maps.newHashMap();
    }

    public Map<String, List<String>> getOtherParticularities() {
        return Maps.newHashMap();
    }

    public Map<String, String> getParticularitiesLinks() {
        return Maps.newHashMap();
    }

    public Map<String, String> getAdditionalParticularities() {
        return Maps.newHashMap();
    }

    public String getPassives() {
        return null;
    }

    public String getForcedSuffix() {
        return null;
    }
}
