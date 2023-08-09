package fr.rhodless.uhc.world;

import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.util.world.WorldGenCavesPatched;
import lombok.Getter;
import lombok.Setter;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
@Setter
public class EngineWorldHandler implements WorldHandler {
    public static final SecureRandom RANDOM = new SecureRandom();

    private final GameEngine plugin;

    private final World gameWorld;
    private WorldConfigurationStatus currentStatus = WorldConfigurationStatus.NOT_GENERATED;

    public EngineWorldHandler(GameEngine plugin) {
        this.plugin = plugin;

        this.gameWorld = Bukkit.getWorld("world");

        this.loadWorld();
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

        GameAPI.getProfileHandler().getProfile(player).clearInventory();
        player.setGameMode(GameMode.SPECTATOR);

        TextComponent teleportBack = new TextComponent(CC.prefix("§fCliquez §aici §fpour retourner au spawn ou utilisez la commande §a/spawn§f."));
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

        WorldGenCavesPatched.load(gameWorld, 1);
        int borderSize = plugin.getGameHandler().getGameConfiguration().getBorder().getInitialBorder();
        WorldGeneration generation = new WorldGeneration(gameWorld, borderSize + 100);

        generation.load();
    }

    @Override
    public void updateBorder() {
        gameWorld.getWorldBorder().setSize(2 * plugin.getGameHandler().getGameConfiguration().getBorder().getInitialBorder());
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
    }

    @Override
    public float getDistance(Location location) {
        int x = location.getBlockX();
        int z = location.getBlockZ();

        if (x < 0) x *= -1;
        if (z < 0) z *= -1;

        return Math.max(x, z);
    }
}