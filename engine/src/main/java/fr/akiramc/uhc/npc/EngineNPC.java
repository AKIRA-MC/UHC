package fr.akiramc.uhc.npc;

import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.listener.GameListener;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.ai.EntityTarget;
import net.citizensnpcs.api.ai.Navigator;
import net.citizensnpcs.api.ai.NavigatorParameters;
import net.citizensnpcs.api.trait.trait.Equipment;
import net.citizensnpcs.trait.SkinTrait;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

@Getter
public class EngineNPC implements NPC {
    public static final String NPC_METADATA = "NPC";
    private final GameEngine gameEngine;
    private final EngineNPCHandler npcHandler;

    private final UUID id;
    private final net.citizensnpcs.api.npc.NPC npc;
    private final Skin skin;
    private int cps = 17;
    private int reach = 3;

    public EngineNPC(GameEngine gameEngine, EngineNPCHandler npcHandler, String name, Skin skin) {
        this.gameEngine = gameEngine;
        this.npcHandler = npcHandler;
        this.skin = skin;

        this.npc = CitizensAPI.getNPCRegistry().createNPC(EntityType.PLAYER, "§f" + name);

        this.id = this.npc.getUniqueId();
        this.npc.setUseMinecraftAI(true);
        this.npc.setProtected(false);
    }

    public void spawn(Location location) {
        this.npc.getTrait(SkinTrait.class).setSkinPersistent(npc.getName(), skin.getSignature(), skin.getValue());
        this.npc.spawn(location);
        this.npc.getEntity().setMetadata(NPC_METADATA, new FixedMetadataValue(gameEngine, true));
        this.npc.getEntity().setMetadata(GameListener.LAST_NPC_DAMAGE, new FixedMetadataValue(gameEngine, System.currentTimeMillis()));

        Navigator navigator = this.npc.getNavigator();
        NavigatorParameters parameters = navigator.getDefaultParameters();
        parameters.attackRange(this.reach + 0.5).attackDelayTicks(getDelayTicks()).updatePathRate(40).useNewPathfinder(true).speedModifier(1.6F);

        Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
            EntityTarget targetPlayer = navigator.getEntityTarget();
            Location target = navigator.getTargetAsLocation();

            if (targetPlayer != null) {
                navigator.setTarget(target);
            } else if (target != null) {
                navigator.setTarget(target);
            }
        }, 30);
    }

    public Navigator getCitizensNavigator() {
        return this.npc.getNavigator();
    }

    public void equip(ItemStack weapon, ItemStack helmet, ItemStack chestplate, ItemStack leggings, ItemStack boots) {
        Equipment equipment = this.npc.getTrait(Equipment.class);

        if (isValid(weapon))
            equipment.set(Equipment.EquipmentSlot.HAND, weapon);
        if (isValid(helmet))
            equipment.set(Equipment.EquipmentSlot.HELMET, helmet);
        if (isValid(chestplate))
            equipment.set(Equipment.EquipmentSlot.CHESTPLATE, chestplate);
        if (isValid(leggings))
            equipment.set(Equipment.EquipmentSlot.LEGGINGS, leggings);
        if (isValid(boots))
            equipment.set(Equipment.EquipmentSlot.BOOTS, boots);
    }

    private boolean isValid(ItemStack itemStack) {
        if (itemStack == null) {
            return false;
        }

        return !itemStack.getType().equals(Material.AIR);
    }

    public void refreshNPC() {
        if (this.getPlayer() == null) {
            return;
        }

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.hidePlayer(this.getPlayer());
            onlinePlayer.showPlayer(this.getPlayer());
        }
    }

    public void setMaxHealth(int maxHealth) {
        getPlayer().setMaxHealth(maxHealth);
    }

    public Player getPlayer() {
        return hasSpawned() ? (Player) this.npc.getEntity() : null;
    }

    public EntityPlayer getEntity() {
        return hasSpawned() ? ((CraftPlayer) getPlayer()).getHandle() : null;
    }

    public Navigator getNavigator() {
        return this.npc.getNavigator();
    }

    public void setSkin(String value, String signature) {
        SkinTrait skinProperty = this.npc.getOrAddTrait(SkinTrait.class);
        skinProperty.clearTexture();
        skinProperty.setSkinPersistent(this.npc.getName(), value, signature);
    }

    public void despawn() {
        if (this.npc.isSpawned()) {
            this.npc.despawn();
        }
    }

    public void destroy() {
        this.npc.destroy();
        CitizensAPI.getNPCRegistry().deregister(this.npc);
    }

    public boolean hasSpawned() {
        return this.npc.isSpawned();
    }

    public void attack(Player player) {
        if (!hasSpawned()) {
            return;
        }

        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);

        Navigator navigator = getNavigator();
        navigator.cancelNavigation();
        navigator.setTarget(player, true);

        NavigatorParameters parameters = navigator.getDefaultParameters();
        parameters.attackRange(this.reach + 0.5).attackDelayTicks(getDelayTicks()).updatePathRate(40).useNewPathfinder(true)
                .speedModifier(1.8F);

        new BukkitRunnable() {
            @Override
            public void run() {

                if (!hasSpawned() || !player.isOnline() || !player.isValid() || !gameProfile.isAlive()) {
                    cancel();
                    return;
                }

                NavigatorParameters parameters = navigator.getDefaultParameters();
                parameters.attackRange(reach + 0.5).attackDelayTicks(getDelayTicks()).updatePathRate(40).useNewPathfinder(true)
                        .speedModifier(1.8f);

                navigator.setTarget(player, true);
            }
        }.runTaskTimer(gameEngine, 0, 40);
    }

    @Override
    public void navigateTo(Location location) {
        if (!hasSpawned()) {
            return;
        }

        getNavigator().setTarget(location);
    }

    @Override
    public void setProtected(boolean bool) {
        this.npc.setProtected(bool);
    }

    @Override
    public void removeStuckAction() {
        npc.getNavigator().getDefaultParameters().stuckAction(null);
    }

    public int getDelayTicks() {
        return 20 / this.cps;
    }

    @Override
    public void setCps(int cps) {
        this.cps = cps;

        NavigatorParameters parameters = getNavigator().getDefaultParameters();
        if (hasSpawned() && this.npc.getNavigator().isNavigating()) {
            parameters.updatePathRate(getDelayTicks());
            parameters.attackRange(this.reach).attackDelayTicks(getDelayTicks());
        }
    }

    @Override
    public void setReach(int reach) {
        this.reach = reach;
        NavigatorParameters parameters = getNavigator().getDefaultParameters();
        if (hasSpawned() && this.npc.getNavigator().isNavigating()) {
            parameters.updatePathRate(getDelayTicks());
            parameters.attackRange(this.reach).attackDelayTicks(getDelayTicks());
        }
    }

    @Override
    public void setSpeedModifier(float speedModifier) {
        NavigatorParameters parameters = getNavigator().getDefaultParameters();
        parameters.speedModifier(speedModifier);
    }
}