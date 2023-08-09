package fr.rhodless.uhc.profile.info.plate;

import fr.rhodless.bukkit.util.Cuboid;
import fr.rhodless.bukkit.util.block.BlockLocation;
import fr.rhodless.bukkit.util.block.BlockLocationSet;
import lombok.Getter;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.PacketPlayOutWorldEvent;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
public class EngineGameProfileTeleportPlate implements GameProfileTeleportPlate {
    private final Location center;
    private final BlockLocationSet blockLocations;

    public EngineGameProfileTeleportPlate(Location location) {
        this.center = location.clone().add(0.5, 2, 0.5);
        this.blockLocations = new BlockLocationSet(new Cuboid(location.clone().add(2, 0, 2), location.clone().add(-2, 0, -2)).getBlockList());
    }

    @Override
    public void create() {
        for (BlockLocation blockLocation : this.blockLocations) {
            blockLocation.getBlock().setTypeIdAndData(Material.STAINED_GLASS.getId(), (byte) 4, false);
        }
    }

    @Override
    public void remove(Player player) {
        this.blockLocations.forEach(blockLocation -> {
            Block block = blockLocation.getBlock();

            if (player != null) {
                PacketPlayOutWorldEvent packet = new PacketPlayOutWorldEvent(2001, new BlockPosition(blockLocation.getX(), blockLocation.getY(), blockLocation.getZ()), block.getTypeId(), false);
                ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
            }
            block.setType(Material.AIR);
        });
    }
}
