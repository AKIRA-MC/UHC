package fr.akiramc.uhc.ore;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.util.block.BlockUtils;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftChunk;
import org.bukkit.entity.Player;

import java.util.*;

@Setter
@Getter
@RequiredArgsConstructor
public class OreHiderPlayer {
    private static final List<Material> ORES = Arrays.asList(Material.DIAMOND_ORE, Material.GOLD_ORE);

    private static final int HIDE_DISTANCE = 32;

    private final GameProfile gameProfile;

    public void updateHider(Player player) {
        World world = player.getWorld();
        Location currentLocation = player.getLocation();

        BukkitAPI.getExecutorService().execute(() -> {
            List<Chunk> chunks = new ArrayList<>();
            Map<Vector3i, List<WrapperPlayServerMultiBlockChange.EncodedBlock>> encodedBlocks = new HashMap<>();

            for (int x = -HIDE_DISTANCE; x <= HIDE_DISTANCE; x++) {
                for (int y = -HIDE_DISTANCE; y <= HIDE_DISTANCE; y++) {
                    for (int z = -HIDE_DISTANCE; z <= HIDE_DISTANCE; z++) {
                        Location location = currentLocation.clone().add(x, y, z);

                        Block block = location.getBlock();
                        Material blockType = block.getType();

                        if (!ORES.contains(blockType)) {
                            continue;
                        }

                        Vector3i vector3i = BlockUtils.getChunkPosition(location);
                        List<WrapperPlayServerMultiBlockChange.EncodedBlock> chunkBlocks = encodedBlocks.getOrDefault(vector3i, new ArrayList<>());
                        chunkBlocks.add(BlockUtils.getEncodedBlock(location, Material.STONE, (byte) 0));

                        encodedBlocks.put(vector3i, chunkBlocks);

                        Chunk chunk = block.getChunk();
                        if (!chunks.contains(chunk)) {
                            chunks.add(chunk);
                        }
                    }
                }
            }

            for (Map.Entry<Vector3i, List<WrapperPlayServerMultiBlockChange.EncodedBlock>> entry : encodedBlocks.entrySet()) {
                Vector3i chunkPosition = entry.getKey();
                WrapperPlayServerMultiBlockChange.EncodedBlock[] encodedBlockList = entry.getValue().toArray(new WrapperPlayServerMultiBlockChange.EncodedBlock[0]);


                Chunk chunk = world.getChunkAt(chunkPosition.getX(), chunkPosition.getZ());
                ((CraftChunk) chunk).getHandle().initLighting();
                WrapperPlayServerMultiBlockChange packet = new WrapperPlayServerMultiBlockChange(chunkPosition, false, encodedBlockList);
                PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet);
            }
        });
    }

}
