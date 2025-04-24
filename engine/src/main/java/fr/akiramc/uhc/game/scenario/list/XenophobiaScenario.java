package fr.akiramc.uhc.game.scenario.list;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.events.game.list.player.list.GameDeathPlayerEvent;
import fr.akiramc.uhc.game.scenario.EngineScenarioType;
import fr.akiramc.uhc.game.scenario.ScenarioType;
import fr.akiramc.uhc.game.scenario.WrappedScenario;
import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class XenophobiaScenario extends WrappedScenario {
    private final Set<EntityType> includedTypes = new HashSet<>(Arrays.asList(
            EntityType.BAT, EntityType.CHICKEN, EntityType.COW, EntityType.HORSE,
            EntityType.MUSHROOM_COW, EntityType.OCELOT, EntityType.PIG, EntityType.RABBIT,
            EntityType.SHEEP, EntityType.SQUID, EntityType.WOLF,
            EntityType.BLAZE, EntityType.CAVE_SPIDER, EntityType.CREEPER, EntityType.ENDERMAN,
            EntityType.ENDERMITE, EntityType.GHAST, EntityType.GUARDIAN, EntityType.IRON_GOLEM,
            EntityType.MAGMA_CUBE, EntityType.PIG_ZOMBIE, EntityType.SILVERFISH, EntityType.SKELETON,
            EntityType.SLIME, EntityType.SNOWMAN, EntityType.SPIDER, EntityType.WITCH,
            EntityType.WITHER, EntityType.ZOMBIE, EntityType.PLAYER
    ));

    public XenophobiaScenario(GameEngine gameEngine) {
        super(gameEngine);
    }

    @Override
    public String getName() {
        return "Xénophobie";
    }

    @Override
    public ScenarioType getCategory() {
        return EngineScenarioType.MINING;
    }

    @Override
    public boolean isEnabledAfterPvP() {
        return true;
    }

    @Override
    public List<String> getDescription() {
        return Arrays.asList(
                "§7Tous les joueurs verront toutes",
                "§7les entités comme des villageois."
        );
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(Material.MONSTER_EGG, 1, (short) 120);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        injectPacketHandler(event.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        removePacketHandler(event.getPlayer());
    }

    @Override
    public void onPreStart() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            injectPacketHandler(player);
        }
    }

    @EventHandler
    public void onDeath(GameDeathPlayerEvent event) {
        Player player = event.getPlayer();

        Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
            for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                if (player.canSee(onlinePlayer)) {
                    player.hidePlayer(onlinePlayer);
                    player.showPlayer(onlinePlayer);
                }

                if (onlinePlayer.canSee(player)) {
                    onlinePlayer.hidePlayer(player);
                    onlinePlayer.showPlayer(player);
                }
            }
        }, 1);
    }

    private void injectPacketHandler(Player player) {
        ChannelDuplexHandler channelDuplexHandler = new ChannelDuplexHandler() {
            @Override
            @SuppressWarnings("all")
            public void write(ChannelHandlerContext ctx, Object packet, ChannelPromise promise) throws Exception {
                label:
                if (packet instanceof PacketPlayOutSpawnEntityLiving) {
                    PacketPlayOutSpawnEntityLiving spawnPacket = (PacketPlayOutSpawnEntityLiving) packet;
                    if (spawnPacket.getA() == player.getEntityId()) {
                        break label;
                    }

                    int entityId = (int) getField(spawnPacket, "a");
                    int entityTypeId = (int) getField(spawnPacket, "b");
                    EntityType entityType = getEntityTypeById(entityTypeId);
                    Entity entity = getEntityById(player.getWorld(), entityId);
                    if (entity instanceof Player player1 && player1.getGameMode() == GameMode.SPECTATOR) {
                        break label;
                    }

                    if (entityType != null && includedTypes.contains(entityType)) {
                        int x = (int) getField(spawnPacket, "c");
                        int y = (int) getField(spawnPacket, "d");
                        int z = (int) getField(spawnPacket, "e");
                        byte yaw = (byte) getField(spawnPacket, "i");
                        byte pitch = (byte) getField(spawnPacket, "j");

                        EntityVillager villager = new EntityVillager(((CraftPlayer) player).getHandle().world);
                        villager.setLocation(
                                x / 32.0D,
                                y / 32.0D,
                                z / 32.0D,
                                yaw * 360.0F / 256.0F,
                                pitch * 360.0F / 256.0F
                        );

                        PacketPlayOutSpawnEntityLiving newPacket = new PacketPlayOutSpawnEntityLiving(villager);
                        setField(newPacket, "a", entityId);

                        packet = newPacket;
                    }
                }

                label:
                if (packet instanceof PacketPlayOutNamedEntitySpawn) {
                    PacketPlayOutNamedEntitySpawn spawnPacket = (PacketPlayOutNamedEntitySpawn) packet;
                    if (spawnPacket.getA() == player.getEntityId()) {
                        break label;
                    }

                    int entityId = (int) getField(spawnPacket, "a");
                    int x = (int) getField(spawnPacket, "c");
                    int y = (int) getField(spawnPacket, "d");
                    int z = (int) getField(spawnPacket, "e");
                    byte yaw = (byte) getField(spawnPacket, "f");
                    byte pitch = (byte) getField(spawnPacket, "g");
                    Entity entity = getEntityById(player.getWorld(), entityId);
                    if (entity instanceof Player player1 && player1.getGameMode() == GameMode.SPECTATOR) {
                        break label;
                    }

                    EntityVillager villager = new EntityVillager(((CraftPlayer) player).getHandle().world);
                    villager.setLocation(
                            x / 32.0D,
                            y / 32.0D,
                            z / 32.0D,
                            yaw * 360.0F / 256.0F,
                            pitch * 360.0F / 256.0F
                    );

                    PacketPlayOutSpawnEntityLiving newPacket = new PacketPlayOutSpawnEntityLiving(villager);
                    setField(newPacket, "a", entityId);

                    packet = newPacket;
                }

                label:
                if (packet instanceof PacketPlayOutEntityMetadata) {
                    PacketPlayOutEntityMetadata metadataPacket = (PacketPlayOutEntityMetadata) packet;
                    if (metadataPacket.getA() == player.getEntityId()) {
                        break label;
                    }

                    int entityId = (int) getField(metadataPacket, "a");
                    Entity entity = getEntityById(player.getWorld(), entityId);
                    if (entity instanceof Player player1 && player1.getGameMode() == GameMode.SPECTATOR) {
                        break label;
                    }

                    if (entity != null && includedTypes.contains(entity.getType())) {
                        EntityVillager villager = new EntityVillager(((CraftPlayer) player).getHandle().world);
                        villager.setHealth((float) player.getHealth());
                        packet = new PacketPlayOutEntityMetadata(
                                entityId,
                                villager.getDataWatcher(),
                                true
                        );
                    }
                }

                super.write(ctx, packet, promise);
            }
        };

        try {
            Channel channel = ((CraftPlayer) player).getHandle().playerConnection.networkManager.channel;
            channel.pipeline().addBefore("packet_handler", player.getName(), channelDuplexHandler);
        } catch (Exception e) {
            gameEngine.getLogger().warning("Failed to inject packet handler for " + player.getName());
        }
    }

    private void removePacketHandler(Player player) {
        try {
            Channel channel = ((CraftPlayer) player).getHandle().playerConnection.networkManager.channel;
            if (channel.pipeline().get(player.getName()) != null) {
                channel.pipeline().remove(player.getName());
            }
        } catch (Exception e) {
        }
    }

    private Object getField(Object obj, String fieldName) {
        try {
            java.lang.reflect.Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(obj);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void setField(Object obj, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Entity getEntityById(org.bukkit.World world, int entityId) {
        for (Entity entity : world.getEntities()) {
            if (entity.getEntityId() == entityId) {
                return entity;
            }
        }
        return null;
    }

    private EntityType getEntityTypeById(int id) {
        for (EntityType type : EntityType.values()) {
            if (type.getTypeId() == id) {
                return type;
            }
        }
        return null;
    }

}
