package fr.akiramc.uhc.utils.hologram;

import fr.akiramc.bukkit.BukkitAPI;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class HologramUtils {
    public static EntityArmorStand sendHologram(Player player, Location location, String text) {
        NBTTagCompound nbtTag = new NBTTagCompound();
        CraftWorld craftWorld = (CraftWorld) location.getWorld();
        EntityArmorStand entityArmorStand = new EntityArmorStand(craftWorld.getHandle(), location.getX(), location.getY(), location.getZ());
        entityArmorStand.c(nbtTag);

        nbtTag.setBoolean("Marker", true);
        entityArmorStand.setInvisible(true);
        if (text == null) {
            entityArmorStand.setCustomNameVisible(false);
        } else {
            entityArmorStand.setCustomNameVisible(true);
            entityArmorStand.setCustomName(text);
        }
        entityArmorStand.setSmall(true);
        entityArmorStand.setArms(false);
        entityArmorStand.setBasePlate(false);

        PacketPlayOutSpawnEntityLiving packetPlayOutSpawnEntityLiving = new PacketPlayOutSpawnEntityLiving(entityArmorStand);
        PacketPlayOutEntityMetadata packetPlayOutEntityMetadata = new PacketPlayOutEntityMetadata(entityArmorStand.getId(),
                entityArmorStand.getDataWatcher(), true);

        BukkitAPI.getExecutorService().execute(() -> {
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packetPlayOutSpawnEntityLiving);
            ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packetPlayOutEntityMetadata);
        });

        return entityArmorStand;
    }

    public static void renameHologram(Player player, EntityArmorStand entityArmorStand, String text) {
        entityArmorStand.setCustomName(text);

        PacketPlayOutEntityMetadata metadataPacket = new PacketPlayOutEntityMetadata(entityArmorStand.getId(),
                entityArmorStand.getDataWatcher(), false);
        BukkitAPI.getExecutorService().execute(() -> ((CraftPlayer) player).getHandle().playerConnection.sendPacket(metadataPacket));
    }

    public static void teleportEntity(Player player, Location location, EntityArmorStand armorStand) {
        armorStand.setLocation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());

        PacketPlayOutEntityTeleport packetPlayOutEntityTeleport = new PacketPlayOutEntityTeleport(armorStand);
        BukkitAPI.getExecutorService().execute(() ->
                ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packetPlayOutEntityTeleport));
    }

    public static void deleteHologram(EntityArmorStand entityArmorStand, Player player) {
        PacketPlayOutEntityDestroy packetPlayOutEntityDestroy = new PacketPlayOutEntityDestroy(entityArmorStand.getId());
        BukkitAPI.getExecutorService().execute(() -> ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packetPlayOutEntityDestroy));
    }
}
