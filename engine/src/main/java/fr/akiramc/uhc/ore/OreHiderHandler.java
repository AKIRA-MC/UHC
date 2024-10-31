package fr.akiramc.uhc.ore;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.world.chunk.BaseChunk;
import com.github.retrooper.packetevents.protocol.world.chunk.Column;
import com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.server.*;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.bukkit.util.block.BlockUtils;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.GameStartEvent;
import fr.akiramc.uhc.ore.commands.OreHiderCommand;
import fr.akiramc.uhc.profile.info.GameProfile;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.*;

@Setter
@Getter
public class OreHiderHandler implements PacketListener, Listener {
    private static final List<Material> ORES = Arrays.asList(Material.DIAMOND_ORE, Material.GOLD_ORE);

    private final GameEngine gameEngine;

    private boolean enabled = true;
    private final Map<UUID, OreHiderPlayer> players = new HashMap<>();

    public OreHiderHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        BukkitAPI.getCommandHandler().registerCommandWithSubCommands(new OreHiderCommand(gameEngine));
        Bukkit.getPluginManager().registerEvents(this, gameEngine);
        PacketEvents.getAPI().getEventManager().registerListener(this, PacketListenerPriority.MONITOR);
    }

    public OreHiderPlayer getPlayer(UUID uuid) {
        return players.get(uuid);
    }

    @EventHandler
    public void onStartGame(GameStartEvent event) {
        new Scheduler.Builder()
                .asTimerTask(10)
                .asTask(() -> {

                    if(!enabled) {
                        return;
                    }

                    players.values().forEach(oreHiderPlayer -> {
                        GameProfile gameProfile = oreHiderPlayer.getGameProfile();
                        Player player = gameProfile.getPlayer();
                        if (player == null || !gameProfile.isAlive()) {
                            return;
                        }

                        oreHiderPlayer.updateHider(player);
                    });
                }).run();
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        Player player = (Player) event.getPlayer();

        if (!enabled || player == null) {
            return;
        }


        OreHiderPlayer oreHiderPlayer = players.get(player.getUniqueId());
        if (oreHiderPlayer == null) {
            return;
        }


        if (event.getPacketType() == PacketType.Play.Server.BLOCK_CHANGE) {
            WrapperPlayServerBlockChange blockChange = new WrapperPlayServerBlockChange(event);

            if (ORES.stream().anyMatch(ore -> ore.getId() << 4 == blockChange.getBlockId())) {
                blockChange.setBlockID(Material.STONE.getId() << 4);
            }
        } else if (event.getPacketType() == PacketType.Play.Server.BLOCK_ACTION) {
            WrapperPlayServerBlockAction blockAction = new WrapperPlayServerBlockAction(event);

            if (ORES.stream().anyMatch(ore -> ore.getId() << 4 == blockAction.getBlockTypeId())) {
                blockAction.setBlockTypeId(Material.STONE.getId() << 4);
            }
        } else if (event.getPacketType() == PacketType.Play.Server.MULTI_BLOCK_CHANGE) {
            WrapperPlayServerMultiBlockChange multiBlockChange = new WrapperPlayServerMultiBlockChange(event);

            WrapperPlayServerMultiBlockChange.EncodedBlock[] blockChanges = multiBlockChange.getBlocks();

            for (WrapperPlayServerMultiBlockChange.EncodedBlock blockChange : blockChanges) {
                if (ORES.stream().anyMatch(ore -> ore.getId() << 4 == blockChange.getBlockId())) {
                    blockChange.setBlockId(Material.STONE.getId() << 4);
                }
            }
        }
    }

    public boolean isPlayerHidden(GameProfile gameProfile) {
        return players.containsKey(gameProfile.getUniqueId());
    }

    public void hidePlayer(GameProfile gameProfile) {
        players.put(gameProfile.getUniqueId(), new OreHiderPlayer(gameProfile));
    }

    public void showPlayer(GameProfile gameProfile) {
        players.remove(gameProfile.getUniqueId());
    }

}
