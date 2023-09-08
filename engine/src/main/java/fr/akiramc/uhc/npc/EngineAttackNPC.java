package fr.akiramc.uhc.npc;

import fr.akiramc.bukkit.util.Skin;
import fr.akiramc.uhc.GameAPI;
import lombok.Getter;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.ai.EntityTarget;
import net.citizensnpcs.api.ai.Navigator;
import net.citizensnpcs.api.npc.NPC;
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

import java.util.UUID;

@Getter
public class EngineAttackNPC implements AttackNPC {
    private final UUID id;
    private final NPC npc;
    private final EngineAttackNPCHandler npcHandler;
    private int cps = 12;
    private int reach = 3;

    public EngineAttackNPC(EngineAttackNPCHandler npcHandler, String name, String skinName) {
        this.npcHandler = npcHandler;
        this.npc = CitizensAPI.getNPCRegistry().createNPC(EntityType.PLAYER, name);
        this.npc.getTrait(SkinTrait.class).setSkinName(skinName);

        this.id = this.npc.getUniqueId();

        this.npc.setUseMinecraftAI(true);
        this.npc.setProtected(false);
    }

    public void spawn(Location location) {
        this.npc.spawn(location);
        this.npc.getEntity().setMetadata("npc_hit_cooldown", new FixedMetadataValue(GameAPI.getPlugin(), false));

        Bukkit.getScheduler().runTaskLater(GameAPI.getPlugin(), () -> {
            Navigator navigator = this.npc.getNavigator();
            // get the location where he is going
            EntityTarget targetPlayer = navigator.getEntityTarget();
            Location target = navigator.getTargetAsLocation();

            this.refreshNPC();

            if (targetPlayer != null) {
                navigator.setTarget(target);
            } else if (target != null) {
                navigator.setTarget(target);
            }
        }, 30);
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

        getNavigator().cancelNavigation();
        getNavigator().setTarget(player, true);
        getNavigator().getLocalParameters().attackRange(this.reach).attackDelayTicks(getDelayTicks());

        Bukkit.getScheduler().runTaskLater(GameAPI.getPlugin(), () -> this.attack(player), 30);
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

    public void setCps(int cps) {
        this.cps = cps;

        if (hasSpawned() && this.npc.getNavigator().isNavigating()) {
            getNavigator().getLocalParameters().updatePathRate(getDelayTicks());
            getNavigator().getLocalParameters().attackRange(this.reach).attackDelayTicks(getDelayTicks());
        }
    }

    public void setReach(int reach) {
        this.reach = reach;
        if (hasSpawned() && this.npc.getNavigator().isNavigating()) {
            getNavigator().getLocalParameters().updatePathRate(getDelayTicks());
            getNavigator().getLocalParameters().attackRange(this.reach).attackDelayTicks(getDelayTicks());
        }
    }
}