package fr.akiramc.uhc.world;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.util.Vector3i;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMultiBlockChange;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.hologram.HologramBuilder;
import fr.akiramc.bukkit.hologram.line.SpacerLine;
import fr.akiramc.bukkit.hologram.line.TextLine;
import fr.akiramc.bukkit.nametag.NametagHandler;
import fr.akiramc.bukkit.scoreboard.animation.FancyIp;
import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.bukkit.util.block.BlockLocation;
import fr.akiramc.bukkit.util.block.BlockUtils;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Reflection;
import fr.akiramc.bukkit.util.schematics.Schematic;
import fr.akiramc.shared.API;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.task.PlayersCheckTask;
import fr.akiramc.uhc.nametag.impl.BundledWaitingAdapter;
import fr.akiramc.uhc.util.VoidGenerator;
import fr.akiramc.uhc.world.command.WorldCommand;
import fr.akiramc.uhc.world.football.GameFootballWrapper;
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
import org.bukkit.craftbukkit.v1_8_R3.CraftChunk;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.plugin.PluginManager;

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
    private final List<Location> pastedLocations = new ArrayList<>();
    private Hologram waitingHologram;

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

        Cuboid footballCuboid = new Cuboid(new Location(gameWorld, -36.5, 178, 35.5), new Location(gameWorld, -64.5, 178, -12.5));
        for (BlockLocation blockLocation : footballCuboid.getBlockList()) {
            // set biome to plains
            Block block = blockLocation.getLocation().getBlock();
            block.setBiome(Biome.PLAINS);
        }

        BukkitEngine.getInstance().getFootballHandler().setFootballWrapper(new GameFootballWrapper(gameEngine, this));

        this.loadWorld();
        this.loadRecipes();

        FancyIp.MAIN_COLOR = ChatColor.YELLOW;
        FancyIp.CENTER_COLOR = ChatColor.WHITE;
        FancyIp.INTERMEDIATE_COLOR = ChatColor.GOLD;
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
        this.waitingHologram = new HologramBuilder(gameEngine.getGameHandler().getLobbyLocation().clone().add(-15, 0, 0))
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
        schematic.paste(new Location(Bukkit.getWorld("world"), -76, 111, -57), true, new Schematic.SchematicEvent() {
            @Override
            public Schematic.BlockInfo onPaste(Location loc, Schematic.BlockInfo info) {
                pastedLocations.add(loc);
                return info;
            }
        });
    }

    @Override
    public void removeLobby() {
        if (this.waitingHologram != null) {
            this.waitingHologram.remove();
            this.waitingHologram = null;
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