package fr.akiramc.uhc.world;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.effect.entity.defaults.EnginePictureFakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.rect.EmptyRectAttribute;
import fr.akiramc.bukkit.effect.entity.defaults.picture.defaults.rect.RectType;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.hologram.HologramBuilder;
import fr.akiramc.bukkit.hologram.line.SpacerLine;
import fr.akiramc.bukkit.hologram.line.TextLine;
import fr.akiramc.bukkit.nametag.NametagHandler;
import fr.akiramc.bukkit.picture.Picture;
import fr.akiramc.bukkit.picture.PictureBuilder;
import fr.akiramc.bukkit.server.lootbox.LootBoxHandler;
import fr.akiramc.bukkit.server.lootbox.placed.PlacedLootBox;
import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.bukkit.util.block.BlockLocation;
import fr.akiramc.bukkit.util.block.BlockUtils;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Reflection;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import fr.akiramc.bukkit.util.schematics.Schematic;
import fr.akiramc.bukkit.util.schematics.event.BlockInfo;
import fr.akiramc.bukkit.util.schematics.event.SchematicEvent;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.modules.lootbox.LootBox;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.task.PlayersCheckTask;
import fr.akiramc.uhc.nametag.impl.BundledWaitingAdapter;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.util.VoidGenerator;
import fr.akiramc.uhc.world.command.WorldCommand;
import fr.akiramc.uhc.world.listener.CancelListener;
import fr.akiramc.uhc.world.listener.GlobalListener;
import fr.akiramc.uhc.world.task.SecondTask;
import fr.akiramc.uhc.world.updater.GameServerUpdater;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_8_R3.CraftChunk;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.PluginManager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.security.SecureRandom;
import java.util.*;

import static com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange.EncodedBlock;

@Getter
@Setter
public class EngineWorldHandler implements WorldHandler {
    public static final SecureRandom RANDOM = new SecureRandom();

    private final GameEngine gameEngine;
    private final World gameWorld;
    private static final int FALLBACK_BOX_RADIUS = 10;
    private static final int FALLBACK_BOX_HEIGHT = 5;

    private final List<Location> pastedLocations = new ArrayList<>();
    private Hologram waitingHologram;

    private final List<Picture> pictures = new ArrayList<>();
    private List<PlacedLootBox> lootBoxes = new ArrayList<>();

    public EngineWorldHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        this.gameWorld = Bukkit.getWorld("world");

        // tasks
        new PlayersCheckTask(gameEngine);
        new SecondTask(gameEngine);

        NametagHandler nametagHandler = BukkitAPI.getNametagHandler();
        nametagHandler.registerAdapter(new BundledWaitingAdapter(gameEngine));

        CommandHandler commandHandler = BukkitAPI.getCommandHandler();
        commandHandler.registerCommandWithSubCommands(new WorldCommand(gameEngine));

        // listeners
        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new CancelListener(gameEngine, gameEngine.getGameHandler()), gameEngine);
        pluginManager.registerEvents(new GlobalListener(gameEngine, gameEngine.getGameHandler()), gameEngine);

        pasteLobby();
        Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
            UUID host = gameEngine.getGameHandler().getHost();
            if (host != null) {
                gameEngine.getGameHandler().loadGame(host);
            }
            API.getServerHandler().setServerUpdater(new GameServerUpdater(gameEngine));
        }, 3 * 20);

        /*Cuboid footballCuboid = new Cuboid(new Location(gameWorld, -36.5, 178, 35.5), new Location(gameWorld, -64.5, 178, -12.5));
        for (BlockLocation blockLocation : footballCuboid.getBlockList()) {
            // set biome to plains
            Block block = blockLocation.getLocation().getBlock();
            block.setBiome(Biome.PLAINS);
        }*/

        //BukkitEngine.getInstance().getFootballHandler().setFootballWrapper(new GameFootballWrapper(gameEngine, this));

        this.loadPictures();
        this.loadWorld();
        this.loadRecipes();
        this.spawnLootBoxes();
    }

    @SneakyThrows
    private void loadPictures() {
        for (int i = 1; i <= 3; i++) {
            File image = new File(gameEngine.getDataFolder(), "images/pack" + i + ".png");
            BufferedImage bufferedImage = ImageIO.read(image);

            Location location = new Location(gameWorld, -0.5, 194, -10.5);
            PictureBuilder builder = new PictureBuilder(bufferedImage, location, BlockFace.SOUTH);

            if (i != 3) {
                builder.attribute(new EmptyRectAttribute(315, 450, 243, 60).type(RectType.FILLED).color(new java.awt.Color(26, 26, 26))
                        .interaction((_, player, clickedLoc, _) -> {
                            if (player.hasMetadata("click_cooldown") && System.currentTimeMillis() < player.getMetadata("click_cooldown").get(0).asLong()) {
                                return;
                            }

                            player.setMetadata("click_cooldown", new FixedMetadataValue(gameEngine, System.currentTimeMillis() + 200));

                            ParticleEffect.FIREWORKS_SPARK.display(0f, 0f, 0f, 0, 1, clickedLoc, player);
                            player.playSound(player.getLocation(), Sound.WOOD_CLICK, 1f, 1f);

                            GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
                            profile.setPackPanelState(profile.getPackPanelState() + 1);

                            Picture nextPicture = this.pictures.get(profile.getPackPanelState() - 1);
                            for (PictureFakeEntity fakeEntity1 : nextPicture.getFakeEntities()) {
                                EnginePictureFakeEntity entity = (EnginePictureFakeEntity) fakeEntity1;

                                if (entity.getViewers().add(player)) {
                                    entity.getEntityHandler().onShow(entity, Collections.singletonList(player));
                                }
                            }

                            Picture currentPicture = this.pictures.get(profile.getPackPanelState() - 2);
                            for (PictureFakeEntity fakeEntity2 : currentPicture.getFakeEntities()) {
                                EnginePictureFakeEntity entity = (EnginePictureFakeEntity) fakeEntity2;

                                if (entity.getViewers().remove(player)) {
                                    entity.getEntityHandler().onHide(entity, Collections.singletonList(player));
                                }
                            }

                            if (profile.getPackPanelState() == 3) {
                                Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
                                    profile.setPackPanelState(1);
                                }, 5 * 20);
                            }
                        }));
                if (i == 1) {
                    builder.attribute(new EmptyRectAttribute(205, 250, 450, 150).type(RectType.FILLED).color(new java.awt.Color(26, 26, 26))
                            .interaction((_, player, _, _) -> player.performCommand("pack")));
                }
            }

            int finalI = i;
            Picture picture = builder.build(new FakeEntityVisibilityHandler() {
                @Override
                public boolean isVisibleFor(Player player) {
                    GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
                    return profile.getPackPanelState() == finalI;
                }
            });

            pictures.add(picture);
        }
    }

    private void spawnLootBoxes() {
        Location location = new Location(gameWorld, -7.5, 188.5, 7.5, -130, 0);
        LootBoxHandler lootBoxHandler = BukkitEngine.getInstance().getLootBoxHandler();

        PlacedLootBox lootBox = new PlacedLootBox(location);
        lootBoxHandler.addLootBox(lootBox);
        this.lootBoxes.add(lootBox);
    }

    private void loadRecipes() {
        Recipe recipe = new ShapelessRecipe(new ItemStack(Material.STRING))
                .addIngredient(Material.WOOL)
                .addIngredient(Material.WOOL)
                .addIngredient(Material.WOOL)
                .addIngredient(Material.WOOL);
        Bukkit.addRecipe(recipe);
    }

    public void loadHologram(String hostName) {
        String serverType = gameEngine.getGameHandler().isPrivateServer() ? "§c§lServeur Privé" : "§6§lServeur Public";
        Location location = gameEngine.getGameHandler().getLobbyLocation().clone().add(-12, 0, 0);
        location.clone().add(0, -1, 0).getBlock().setType(Material.AIR);
        this.waitingHologram = new HologramBuilder(location)
                .line(new TextLine("§f§m+----§e§m----§6§m-----------§e§m----§f§m----+"))
                .line(new TextLine(" §8» " + serverType + " §7▪ §e§l" + hostName + "    "))
                .line(SpacerLine.createSmall())
                .line(new TextLine(" §7■ §eHost: §3§l" + hostName + "   "))
                .line(new TextLine(" §7■ §eJeu: §c§l" + gameEngine.getModuleHandler().getCurrentModule().getDisplayName() + "   "))
                .line(SpacerLine.createSmall())
                .line(new TextLine(" §7[§6!§7] §f§lVous avez besoin d'aide ?" + "      "))
                .line(new TextLine(" §8[§b§l▪ /rules - /helpop - /aide§8]" + "      "))
                .line(new TextLine("§f§m+----§e§m----§6§m-----------§e§m----§f§m----+"))
                .build();
    }

    @Override
    @SneakyThrows
    public void loadWorld() {
        this.gameWorld.setPVP(false);
        this.gameWorld.setDifficulty(Difficulty.NORMAL);
        this.gameWorld.setGameRuleValue("naturalRegeneration", "false");
        this.gameWorld.setGameRuleValue("doDaylightCycle", "false");
        this.gameWorld.setGameRuleValue("doFireTick", "false");
        this.gameWorld.setGameRuleValue("doMobSpawning", "true");
        this.gameWorld.setSpawnLocation(0, 100, 0);

        CraftWorld craftWorld = (CraftWorld) this.gameWorld;
        Field generatorField = craftWorld.getClass().getDeclaredField("generator");
        generatorField.setAccessible(true);

        Field modifiers = Reflection.getModifiersField();
        modifiers.setAccessible(true);
        modifiers.setInt(generatorField, generatorField.getModifiers() & ~Modifier.FINAL);

        generatorField.set(craftWorld, new VoidGenerator());

        World netherWorld = Bukkit.getWorld("world_nether");
        if (netherWorld != null) {
            netherWorld.setGameRuleValue("naturalRegeneration", "false");
            netherWorld.setGameRuleValue("doDaylightCycle", "false");
            netherWorld.setGameRuleValue("doFireTick", "false");
            netherWorld.setGameRuleValue("doMobSpawning", "true");

            netherWorld.getWorldBorder().setSize(800);
        }
    }

    @Override
    public void teleportToWorld(Player player) {
        player.teleport(gameWorld.getSpawnLocation());

        gameEngine.getProfileHandler().getProfile(player).clearInventory();
        player.setGameMode(GameMode.SPECTATOR);

        TextComponent teleportBack = new TextComponent(CC.prefix("§fUtilisez la commande §6/§espawn §fpour revenir au spawn.", CC.UHC_PREFIX));
        teleportBack.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/spawn"));
        player.spigot().sendMessage(teleportBack);
    }

    @Override
    public void updateBorder() {
        gameWorld.getWorldBorder().setSize(2 * gameEngine.getGameHandler().getGameConfiguration().getBorder().getInitialBorder());
    }

    @Override
    public void pasteLobby() {
        Schematic schematic = new Schematic(new File(gameEngine.getDataFolder() + "/lobby.schematic"), false);
        schematic.paste(new Location(Bukkit.getWorld("world"), -73, 105, -53), true, new SchematicEvent() {
            @Override
            public BlockInfo onPaste(Location loc, BlockInfo info) {
                pastedLocations.add(loc);
                return info;
            }

            @Override
            public void onFileNotFound() {
                pasteFallbackBox();
            }
        });
    }

    /**
     * Le monde est généré en void: sans schematic de lobby les joueurs tomberaient
     * à l'infini. On pose une boîte de barrières (invisibles) autour du spawn.
     */
    private void pasteFallbackBox() {
        Location spawn = gameWorld.getSpawnLocation();
        int minX = spawn.getBlockX() - FALLBACK_BOX_RADIUS;
        int maxX = spawn.getBlockX() + FALLBACK_BOX_RADIUS;
        int minZ = spawn.getBlockZ() - FALLBACK_BOX_RADIUS;
        int maxZ = spawn.getBlockZ() + FALLBACK_BOX_RADIUS;
        int minY = spawn.getBlockY() - 1;
        int maxY = spawn.getBlockY() + FALLBACK_BOX_HEIGHT;

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    boolean shell = x == minX || x == maxX || y == minY || y == maxY || z == minZ || z == maxZ;
                    if (!shell) {
                        continue;
                    }

                    Location location = new Location(gameWorld, x, y, z);
                    location.getBlock().setType(Material.BARRIER);
                    pastedLocations.add(location);
                }
            }
        }

        gameEngine.getLogger().warning("lobby.schematic introuvable, boîte de secours posée au spawn.");
    }

    @Override
    public void removeLobby() {
        if (this.waitingHologram != null) {
            this.waitingHologram.remove();
            this.waitingHologram = null;
        }

        for (Picture picture : this.pictures) {
            picture.remove();
        }
        this.pictures.clear();

        for (PlacedLootBox lootBox : this.lootBoxes) {
            BukkitEngine.getInstance().getLootBoxHandler().removeLootBox(lootBox);
        }

        Cuboid footballCuboid = new Cuboid(new Location(gameWorld, -36.5, 178, 35.5), new Location(gameWorld, -64.5, 178, -12.5));

        Chunk centerChunk = gameWorld.getChunkAt(0, 0);
        Biome centerBiome = centerChunk.getBlock(0, 0, 0).getBiome();
        for (BlockLocation blockLocation : footballCuboid.getBlockList()) {
            // set biome to plains
            Block block = blockLocation.getLocation().getBlock();
            block.setBiome(centerBiome);
        }

        BukkitEngine.getInstance().getFootballHandler().destroyFootballWrapper();
        BukkitAPI.getExecutorService().execute(() -> {
            World world = gameEngine.getGameHandler().getLobbyWorld();
            List<Chunk> chunks = new ArrayList<>();
            Map<Vector3i, List<EncodedBlock>> encodedBlocks = new HashMap<>();

            Location centerLoc = new Location(world, 0, 200, 0);
            for (Location location : this.pastedLocations) {
                Block block = location.getBlock();
                if (block.getType() == Material.AIR) {
                    continue;
                }

                if (block.getType().name().contains("SIGN")) {
                    Bukkit.getScheduler().runTask(gameEngine, () -> block.setType(Material.AIR));
                } else {
                    BlockUtils.setBlockInNativeDataPalette(world, location.getBlockX(), location.getBlockY(), location.getBlockZ(), 0, (byte) 0);
                    Vector3i chunkPos = BlockUtils.getChunkPosition(location);
                    List<EncodedBlock> chunkBlocks = encodedBlocks.getOrDefault(chunkPos, new ArrayList<>());
                    chunkBlocks.add(BlockUtils.getEncodedBlock(location, Material.AIR, (byte) 0));
                    encodedBlocks.put(chunkPos, chunkBlocks);
                }

                Chunk chunk = block.getChunk();
                if (!chunks.contains(chunk)) {
                    chunks.add(chunk);
                }
            }
            pastedLocations.clear();

            for (Map.Entry<Vector3i, List<EncodedBlock>> entry : encodedBlocks.entrySet()) {
                Vector3i chunkPosition = entry.getKey();
                EncodedBlock[] encodedBlockList = entry.getValue().toArray(new EncodedBlock[0]);

                Chunk chunk = world.getChunkAt(chunkPosition.getX(), chunkPosition.getZ());
                ((CraftChunk) chunk).getHandle().initLighting();
                WrapperPlayServerMultiBlockChange packet = new WrapperPlayServerMultiBlockChange(chunkPosition, false, encodedBlockList);
                BlockUtils.getPlayersChunkMap(centerLoc).forEach(player -> PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet));
            }
        });

        Bukkit.getScheduler().runTaskLater(gameEngine, () -> {
            Location lobbyLocation = gameEngine.getGameHandler().getLobbyLocation();

            Cuboid cuboid = new Cuboid(lobbyLocation.clone().add(5, 4, 5), lobbyLocation.clone().add(-5, -1, -5));
            for (BlockLocation blockLocation : cuboid.getBlockList(true)) {
                BlockUtils.setBlockInNativeDataPalette(blockLocation.getLocation(), Material.BARRIER);
            }
        }, 15 * 20L);
    }
}