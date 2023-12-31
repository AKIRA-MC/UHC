package fr.akiramc.uhc.module.role;

import com.google.common.collect.Sets;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.nametag.BufferedEffectNameTag;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import javax.annotation.Nullable;
import java.util.*;

public abstract class Role implements Listener {
    protected final List<QuickRoleInfo> knownRoles = new ArrayList<>();
    private final Set<Power> powers = Sets.newConcurrentHashSet();
    private final Set<PermanentEffect> permanentEffects = Sets.newConcurrentHashSet();
    private final Set<ItemPower> notReceivedPowerItems = Sets.newConcurrentHashSet();
    private double strengthAmplifier = 1D;
    private double resistanceAmplifier = 1D;
    private float speedAmplifier = 1F;
    private int seconds = 0;

    /**
     * @param powers les pouvoirs du rôle
     */
    public Role(Power... powers) {
        for (Power power : powers) {
            this.powers.add(power);

            power.setRoleDescriptionDisplay(true);
        }
    }

    @Nullable
    public static GameProfile findPlayer(QuickRoleInfo info) {
        if (info.getRoleClass() == null) {
            return null;
        }

        for (UUID uuid : GameAPI.getGameHandler().getPlayers()) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(uuid);
            if (gameProfile != null) {
                if (gameProfile.getRole() != null && gameProfile.getRole().getClass().getSimpleName().equals(
                        info.getRoleClass().getSimpleName())) {
                    return gameProfile;
                }
            }
        }
        return null;
    }

    /**
     * Permet de récupérer les joueurs possédant un rôle
     *
     * @param info le rôle à trouver
     * @return les joueurs possédant le rôle
     */
    public static List<GameProfile> findPlayers(QuickRoleInfo info) {
        List<GameProfile> list = new ArrayList<>();
        for (UUID uuid : GameAPI.getGameHandler().getPlayers()) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(uuid);
            if (gameProfile == null) {
                continue;
            }

            if (info.getRoleClass() == null) {
                continue;
            }

            if (gameProfile.getRole() != null && gameProfile.getRole().getClass().getSimpleName().equals(info.getRoleClass().getSimpleName())) {
                list.add(gameProfile);
            }

        }
        return list;
    }

    /**
     * Permet de vérifier si un joueur possède un rôle
     *
     * @param uniqueId l'uuid du joueur
     * @param info     le rôle à vérifier
     * @return true si le joueur possède le rôle
     */
    public static boolean hasRole(UUID uniqueId, QuickRoleInfo info) {
        for (GameProfile gameProfile : findPlayers(info)) {
            if (gameProfile.getUniqueId().equals(uniqueId)) {
                return true;
            }
        }

        return false;
    }

    public static boolean hasRole(GameProfile gameProfile, QuickRoleInfo info) {
        return hasRole(gameProfile.getUniqueId(), info);
    }

    public static boolean hasRole(Player player, QuickRoleInfo info) {
        return hasRole(player.getUniqueId(), info);
    }

    /**
     * Permet d'envoyer à un joueur l'identité d'un autre joueur possédant un rôle particulier
     *
     * @param player le joueur
     * @param info   le rôle
     */
    public static void knowsRole(Player player, QuickRoleInfo info) {
        Role role = GameAPI.getProfileHandler().getProfile(player).getRole();
        if (role == null) {
            return;
        }

        role.knowsRole(info);
    }

    /**
     * Permet de récupérer la liste des joueurs possédant un camp spécifique
     *
     * @param camp le camp
     * @return la liste des joueurs dans le camp
     */
    public static List<GameProfile> getPlayersInCamp(Camp camp) {
        List<GameProfile> list = new ArrayList<>();
        for (UUID player : GameAPI.getGameHandler().getPlayers()) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(player);
            if (gameProfile != null) {
                if (gameProfile.getCamp() != null && gameProfile.getCamp().equals(camp)) {
                    list.add(gameProfile);
                }
            }
        }

        return list;
    }

    /**
     * Permet de récupérer la liste des joueurs possédant un camp spécifique
     *
     * @param camp le camp
     * @return la liste des joueurs dans le camp
     */
    public static List<GameProfile> getPlayersAliveInCamp(Camp camp) {
        List<GameProfile> list = new ArrayList<>();
        for (UUID player : GameAPI.getGameHandler().getPlayers()) {
            GameProfile gameProfile = GameAPI.getProfileHandler().getProfile(player);
            if (gameProfile != null) {
                if (gameProfile.getCamp() != null && gameProfile.getCamp().equals(camp)) {
                    if (gameProfile.isAlive()) {
                        list.add(gameProfile);
                    }
                }
            }
        }

        return list;
    }

    public Collection<BufferedEffectNameTag> getPlate(Player player) {
        return Collections.emptyList();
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

    /**
     * Permet de récupérer le rôle méta
     *
     * @return la role méta du rôle
     */
    public RoleMeta getMeta() {
        return this.getClass().getAnnotation(RoleMeta.class);
    }

    /**
     * Permet de récupérer le nom du rôle
     *
     * @return le nom du rôle
     */
    public String getName() {
        return this.getMeta().name();
    }

    /**
     * Permet de récupérer le camp du rôle
     *
     * @return le camp du rôle
     */
    public Class<? extends Camp> getCampClass() {
        return this.getMeta().camp();
    }

    /**
     * Permet de récupérer le camp du rôle
     *
     * @return le camp du rôle
     */
    public Camp getCamp() {
        for (Camp camp : GameAPI.getModuleHandler().getCurrentModule().getCamps()) {
            if (camp.getClass().equals(this.getCampClass())) {
                return camp;
            }
        }
        return null;
    }

    /**
     * Permet de récupérer les auteurs du rôle
     *
     * @return les auteurs du rôle
     */
    public abstract List<String> getAuthors();

    /**
     * Permet de créer une liste beaucoup plus rapidement
     *
     * @param t   les éléments à ajouter
     * @param <T> le type des éléments
     * @return une liste contenant les éléments
     */
    @SafeVarargs
    protected final <T> List<T> of(T... t) {
        return new ArrayList<>(Arrays.asList(t));
    }

    /**
     * Permet d'ajouter un pouvoir au rôle
     *
     * @param power le pouvoir à ajouter
     */
    public void addPower(Power power) {
        this.powers.add(power);
    }

    /**
     * Permet de retirer un pouvoir du rôle
     *
     * @param power le pouvoir à retirer
     */
    public void removePower(Power power) {
        this.powers.remove(power);
    }

    public void onDistribute(GameProfile gameProfile, Player player) {
    }

    public Set<PermanentEffect> getPermanentEffects() {
        return permanentEffects;
    }

    /**
     * Methode executée lorsque le joueur reçoit la description du rôle.
     * Cette méthode est donc appelée lors de la distribution du rôle mais aussi
     * lorsqu'il utilise la commande /module me
     *
     * @param player le joueur
     */
    public void onDescription(Player player) {
    }

    /**
     * Methode executée lors du jour
     *
     * @param player le joueur
     */
    public void onDay(Player player) {
    }

    /**
     * Methode executée lors de la nuit
     *
     * @param player le joueur
     */
    public void onNight(Player player) {
    }

    /**
     * Methode executée lors d'un épisode
     *
     * @param player  le joueur
     * @param episode l'épisode
     */
    public void onEpisode(Player player, int episode) {
    }

    public void onSecond(Player player, int seconds) {
    }

    public final void onSecond(Player player) {
        this.seconds++;

        this.onSecond(player, this.seconds);
    }

    public void updatePermanentEffects(Player player) {
        for (PermanentEffect effect : this.permanentEffects) {
            PotionEffect currentEffect = null;

            for (PotionEffect activePotionEffect : player.getActivePotionEffects()) {
                if (activePotionEffect.getType().equals(effect.getType())) {
                    currentEffect = activePotionEffect;
                    break;
                }
            }

            if (currentEffect != null) {
                if (currentEffect.getDuration() < 10 * 20 || currentEffect.getAmplifier() < effect.getAmplifier()) {
                    player.removePotionEffect(effect.getType());
                    player.addPotionEffect(effect.toPotionEffect());
                }
            } else {
                player.addPotionEffect(effect.toPotionEffect());
            }
        }
    }

    public void onTick(Player player) {
    }

    /**
     * Permet de récupérer le joueur possédant ce rôle
     *
     * @return permet de récupérer le joueur possédant ce rôle
     */
    @Nullable
    protected GameProfile getProfile() {
        for (GameProfile gameProfile : GameAPI.getProfileHandler().getProfiles()) {
            if (gameProfile.isAlive() && this.equals(gameProfile.getRole())) {
                return gameProfile;
            }
        }
        return null;
    }

    /**
     * Permet de récupérer le profil du joueur possédant ce rôle
     *
     * @return le profil du joueur possédant ce rôle
     */
    @Nullable
    protected Player getPlayer() {
        return this.getProfile() == null ? null : this.getProfile().getPlayer();
    }

    /**
     * Permet de vérifier si un joueur possède ce rôle
     *
     * @param player le joueur
     * @return true si le joueur possède ce rôle
     */
    protected boolean hasRole(Player player) {
        GameProfile profile = GameAPI.getProfileHandler().getProfile(player);
        if (profile == null) {
            return false;
        }

        return hasRole(profile);
    }

    /**
     * Permet de vérifier si un joueur possède ce rôle
     *
     * @param gameProfile le profile
     * @return true si le joueur possède ce rôle
     */
    protected boolean hasRole(GameProfile gameProfile) {
        if (gameProfile == null || gameProfile.getRole() == null || !gameProfile.isAlive()) {
            return false;
        }

        return gameProfile.getRole().equals(this);
    }

    /**
     * Permet de récupérer si le joueur possède une épée dans sa main
     *
     * @param player le joueur
     * @return true si le joueur possède une épée dans sa main
     */
    protected boolean hasSword(Player player) {
        return player.getItemInHand() != null && player.getItemInHand().getType().name().contains("SWORD");
    }

    public void giveItemToPlayer(Player player, ItemPower itemPower) {
        this.giveItemToPlayer(player, itemPower, -1);
    }

    public void giveItemToPlayer(Player player, ItemPower itemPower, int forceAmount) {
        itemPower.onGive(player);
        ItemStack toAdd = itemPower.getItemStack();
        if (this.hasEnoughSpace(toAdd)) {
            if (forceAmount != -1L) {
                toAdd.setAmount(forceAmount);
            }

            player.getInventory().addItem(toAdd);
        } else {
            this.notReceivedPowerItems.add(itemPower);
        }
    }

    /**
     * Distribue les objets de type ItemPower au joueur associé à cette instance de pouvoir.
     * Les objets doivent être pris en compte selon la valeur de shouldGiveAtDistribution().
     * Si un nombre d'objets ne peut être distribué faute de place dans l'inventaire, une notification est envoyée au joueur.
     */
    public void giveItemsToPlayer() {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        for (Power power : this.getPowers()) {
            if (!(power instanceof ItemPower itemPower)) {
                continue;
            }

            if (!itemPower.shouldGiveAtDistribution()) {
                continue;
            }

            this.giveItemToPlayer(player, itemPower);
        }

        if (!this.notReceivedPowerItems.isEmpty()) {
            Bukkit.getScheduler().runTaskLater(GameAPI.getPlugin(), () -> {
                player.sendMessage(CC.error("Certaines de vos compétences n'ont pas pu être distribuées car vous n'avez " +
                        "pas assez de place dans votre inventaire. Utilisez la commande /claim pour les récupérer."));
            }, 5);
        }
    }

    /**
     * Vérifie si le joueur possède suffisamment d'espace pour l'item donné dans son inventaire
     *
     * @param is l'item à vérifier
     * @return true si le joueur possède suffisamment d'espace, false sinon
     */
    public boolean hasEnoughSpace(ItemStack is) {
        Player player = this.getPlayer();
        if (player == null) {
            return false;
        }

        int foundcount = is.getAmount();
        for (ItemStack stack : player.getInventory().getContents()) {
            if (stack == null) {
                foundcount -= is.getMaxStackSize();
                continue;
            }

            boolean sameName;
            if (stack.hasItemMeta() && is.hasItemMeta() && stack.getItemMeta().hasDisplayName()
                    && is.getItemMeta().hasDisplayName()) {
                sameName = stack.getItemMeta().getDisplayName().equalsIgnoreCase(is.getItemMeta().getDisplayName());
            } else {
                sameName = !stack.hasItemMeta() && !is.hasItemMeta();
            }

            if (stack.getType() == is.getType() && sameName) {
                if (stack.getDurability() == is.getDurability()) {
                    foundcount -= is.getMaxStackSize() - stack.getAmount();
                }
            }
        }

        return foundcount <= 0;
    }

    public List<QuickRoleInfo> getKnownRoles() {
        return knownRoles;
    }

    public void knowsRole(QuickRoleInfo info) {
        Player player = this.getPlayer();
        if (player == null) {
            return;
        }

        List<String> foundPlayers = new ArrayList<>();
        for (GameProfile gameProfile : findPlayers(info)) {
            foundPlayers.add(gameProfile.getName());
        }
        if (foundPlayers.isEmpty())
            return;

        String nameDisplay = String.join("§f, §a", foundPlayers);
        if (foundPlayers.size() == 1) {
            player.sendMessage(CC.prefix("§fLe §c" + info.getCamp().getColor() + info.getName() + " §fde la partie est " +
                    info.getCamp().getColor() + nameDisplay));
        } else {
            player.sendMessage(CC.prefix("§fLes §c" + info.getCamp().getColor() + info.getName() + "s §fde la partie sont §a" +
                    info.getCamp().getColor() + nameDisplay));
        }

        this.knownRoles.add(info);
    }

    /**
     * Permet de récupérer un pouvoir par son type
     *
     * @param power le pouvoir
     * @param <T>   le type du pouvoir
     * @return le pouvoir
     */
    public <T extends Power> T getPower(Class<T> power) {
        for (Power power1 : this.powers) {
            if (power1.getClass().getSimpleName().equals(power.getSimpleName())) {
                return power.cast(power1);
            }
        }
        return null;
    }

    /**
     * Permet de récupérer les pouvoirs du rôle
     *
     * @return les pouvoirs du rôle
     */
    public Set<Power> getPowers() {
        return powers;
    }

    /**
     * Permet de récupérer l'amplificateur de force
     * Par exemple, si l'amplificateur est de 2, le joueur aura 100% de force. Si l'amplificateur est de 1, le joueur aura une force basique.
     * Si l'amplificateur est de 0.5, le joueur aura 50% de weakness.
     *
     * @return l'amplificateur de force
     */
    public double getStrengthAmplifier() {
        return strengthAmplifier;
    }

    /**
     * Permet de définir l'amplificateur de force
     *
     * @param strengthAmplifier l'amplificateur de force
     */
    public void setStrengthAmplifier(double strengthAmplifier) {
        this.strengthAmplifier = strengthAmplifier;
    }

    /**
     * Permet de récupérer l'amplificateur de resistance
     * Par exemple, si l'amplificateur est de 2, le joueur aura 100% de resistance. Si l'amplificateur est de 1,
     * le joueur aura une resistance basique.
     * Si l'amplificateur est de 0.5, le joueur prendra 50% de dégâts en plus.
     *
     * @return l'amplificateur de resistance
     */
    public double getResistanceAmplifier() {
        return resistanceAmplifier;
    }

    /**
     * Permet de définir l'amplificateur de resistance
     *
     * @param resistanceAmplifier l'amplificateur de resistance
     */
    public void setResistanceAmplifier(double resistanceAmplifier) {
        this.resistanceAmplifier = resistanceAmplifier;
    }

    /**
     * Permet de récupérer l'amplificateur de vitesse.
     * Par exemple, si l'amplificateur est de 2, le joueur aura 100% de vitesse. Si l'amplificateur est de 1, le joueur aura une vitesse basique.
     * Si l'amplificateur est de 0.5, le joueur aura 50% de ralentissement.
     *
     * @return l'amplificateur de vitesse
     */
    public float getSpeedAmplifier() {
        return speedAmplifier;
    }

    /**
     * Permet de définir l'amplificateur de vitesse
     *
     * @param speedAmplifier l'amplificateur de vitesse
     */
    public void setSpeedAmplifier(float speedAmplifier) {
        this.speedAmplifier = speedAmplifier;
    }

    public boolean isCanSeeHealth() {
        return false;
    }

    public Set<ItemPower> getNotReceivedPowerItems() {
        return notReceivedPowerItems;
    }

    // Description
    public List<String> getParticularities() {
        return new ArrayList<>();
    }

    public Map<String, List<String>> getOtherParticularities() {
        return new HashMap<>();
    }

    public Map<String, String> getAdditionalParticularities() {
        return new HashMap<>();
    }

    public String getPassives() {
        return null;
    }
}
