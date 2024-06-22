package fr.akiramc.uhc.world;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.command.CommandHandler;
import fr.akiramc.bukkit.hologram.Hologram;
import fr.akiramc.bukkit.hologram.HologramBuilder;
import fr.akiramc.bukkit.hologram.line.SpacerLine;
import fr.akiramc.bukkit.hologram.line.TextLine;
import fr.akiramc.bukkit.nametag.NametagHandler;
import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.bukkit.util.block.BlockLocation;
import fr.akiramc.bukkit.util.block.BlockUtils;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.schematics.Schematic;
import fr.akiramc.shared.API;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.task.PlayersCheckTask;
import fr.akiramc.uhc.nametag.impl.BundledWaitingAdapter;
import fr.akiramc.uhc.world.command.WorldCommand;
import fr.akiramc.uhc.world.listener.CancelListener;
import fr.akiramc.uhc.world.listener.GlobalListener;
import fr.akiramc.uhc.world.task.SecondTask;
import fr.akiramc.uhc.world.updater.GameServerUpdater;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_8_R3.CraftChunk;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;

import java.io.File;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class EngineWorldHandler implements WorldHandler {
    public static final SecureRandom RANDOM = new SecureRandom();

    private final GameEngine gameEngine;
    private final World gameWorld;
    private final List<Location> pastedLocations = new ArrayList<>();
    private Hologram waitingHologram;

    private WorldConfigurationStatus currentStatus = WorldConfigurationStatus.NOT_GENERATED;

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
        Bukkit.getScheduler().runTaskLater(gameEngine, () -> API.getServerHandler().setServerUpdater(new GameServerUpdater(gameEngine)), 3 * 20);

        this.loadWorld();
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
                .line(new TextLine(" §7[§6§l!§7] §f§lVous avez besoin d'aide ?" + "      "))
                .line(new TextLine(" §8[§b§l▪ /rules - /helpop - /aide§8]" + "      "))
                .line(new TextLine("§f§m+----§e§m----§6§m-----------§e§m----§f§m----+"))
                .build();
    }

    @Override
    public void loadWorld() {
        this.gameWorld.setPVP(false);
        this.gameWorld.setDifficulty(Difficulty.NORMAL);
        this.gameWorld.setGameRuleValue("naturalRegeneration", "false");
        this.gameWorld.setGameRuleValue("doDaylightCycle", "false");
        this.gameWorld.setGameRuleValue("doFireTick", "false");
        this.gameWorld.setGameRuleValue("doMobSpawning", "false");
        this.gameWorld.setSpawnLocation(0, 100, 0);

        this.gameWorld.getEntities().stream()
                .filter(entity -> !(entity instanceof Player))
                .forEach(Entity::remove);
    }

    @Override
    public void teleportToWorld(Player player) {
        player.teleport(gameWorld.getSpawnLocation());

        gameEngine.getProfileHandler().getProfile(player).clearInventory();
        player.setGameMode(GameMode.SPECTATOR);

        TextComponent teleportBack = new TextComponent(CC.prefix("§fCliquez §aici §fpour retourner au spawn ou " +
                "utilisez la commande §a/spawn§f."));
        teleportBack.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/spawn"));
        player.spigot().sendMessage(teleportBack);
    }

    @Override
    public void generateWorld(Player player) {
        if (currentStatus == WorldConfigurationStatus.GENERATED) {
            player.sendMessage(CC.error("Le monde a déjà été généré."));
            return;
        }

        currentStatus = WorldConfigurationStatus.GENERATED;

        int borderSize = gameEngine.getGameHandler().getGameConfiguration().getBorder().getInitialBorder();
        WorldGeneration generation = new WorldGeneration(gameEngine, gameWorld, borderSize + 100);

        generation.load();
    }

    @Override
    public void updateBorder() {
        gameWorld.getWorldBorder().setSize(2 * gameEngine.getGameHandler().getGameConfiguration().getBorder().getInitialBorder());
    }

    @Override
    public void cleanCenter(Player player) {
        if (this.getCurrentStatus() != WorldConfigurationStatus.GENERATED) {
            player.sendMessage(CC.error("Le monde n'a pas encore été généré."));
            return;
        }

        player.closeInventory();
        Bukkit.broadcastMessage(CC.prefix("§fNettoyage du centre du monde en §ecours§f..."));

        List<Location> placedTrees = new ArrayList<>();
        List<Location> birchTrees = new ArrayList<>();
        for (int x = -400; x < 400; x++) {
            for (int y = 58; y < 70; y++) {
                for (int z = -400; z < 400; z++) {
                    Location location = new Location(gameWorld, x, y, z);
                    Block block = location.getBlock();

                    if ((block.getType() == Material.SAND || block.getType() == Material.GRAVEL) ||
                            ((block.getType() == Material.WATER || block.getType() == Material.STATIONARY_WATER) && block.getData() == 0)) {
                        block.setType(Material.GRASS);

                        Location location1 = block.getLocation().clone().add(0, 1, 0);
                        if (block.getRelative(BlockFace.UP).getType() == Material.AIR) {
                            boolean near = false;
                            for (Location placedTree : placedTrees) {
                                if (placedTree.distance(location1) <= 7) {
                                    near = true;
                                    break;
                                }
                            }

                            if (!near) {
                                block.getWorld().generateTree(location1, TreeType.DARK_OAK);
                                placedTrees.add(location1);
                            }

                            int i = RANDOM.nextInt(100);
                            if (i <= 14) {
                                block.getRelative(BlockFace.UP).setTypeIdAndData(Material.LONG_GRASS.getId(), (byte) 1, false);
                            } else if (i == 32) {
                                block.getRelative(BlockFace.UP).setType(Material.YELLOW_FLOWER);
                            } else if (i == 33) {
                                block.getWorld().generateTree(location1, TreeType.BROWN_MUSHROOM);
                            } else if (i == 34) {
                                block.getWorld().generateTree(location1, TreeType.RED_MUSHROOM);
                            } else if (i >= 35 && i <= 38) {
                                boolean birchNear = false;
                                for (Location birchTree : birchTrees) {
                                    if (birchTree.distance(location1) <= 6) {
                                        birchNear = true;
                                        break;
                                    }
                                }
                                for (Location placedTree : placedTrees) {
                                    if (placedTree.distance(location1) <= 3) {
                                        birchNear = true;
                                        break;
                                    }
                                }

                                if (!birchNear) {
                                    block.getWorld().generateTree(location1, TreeType.BIRCH);
                                    birchTrees.add(location1);
                                }
                            }
                        }
                    }
                }
            }
        }

        Bukkit.broadcastMessage(CC.prefix("§fNettoyage du centre du monde §aterminé§f."));
    }

    @Override
    public void pasteLobby() {
        Schematic schematic = new Schematic(new File(gameEngine.getDataFolder() + "/lobby.schematic"), false);
        schematic.paste(new Location(Bukkit.getWorld("world"), -60, 115, -60), true, new Schematic.SchematicEvent() {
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

        BukkitAPI.getExecutorService().execute(() -> {
            World world = gameEngine.getGameHandler().getLobbyWorld();
            List<Chunk> chunks = new ArrayList<>();

            for (Location location : this.pastedLocations) {
                Block block = location.getBlock();
                if (block.getType() == Material.AIR) {
                    continue;
                }

                if (block.getType().name().contains("SIGN")) {
                    Bukkit.getScheduler().runTask(gameEngine, () -> block.setType(Material.AIR));
                } else {
                    BlockUtils.setBlockInNativeDataPalette(world, location.getBlockX(), location.getBlockY(), location.getBlockZ(), 0, (byte) 0);
                }

                Chunk chunk = block.getChunk();
                if (!chunks.contains(chunk)) {
                    chunks.add(chunk);
                }
            }

            for (Chunk chunk : chunks) {
                chunk.getWorld().refreshChunk(chunk.getX(), chunk.getZ());
                ((CraftChunk) chunk).getHandle().initLighting();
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

    @Override
    public float getDistance(Location location) {
        int x = location.getBlockX();
        int z = location.getBlockZ();

        if (x < 0)
            x *= -1;
        if (z < 0)
            z *= -1;

        return Math.max(x, z);
    }
}