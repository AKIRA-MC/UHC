package fr.rhodless.uhc.util.world;

import net.minecraft.server.v1_8_R3.ChunkSnapshot;
import net.minecraft.server.v1_8_R3.WorldGenCanyon;
import net.minecraft.server.v1_8_R3.WorldGenCaves;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;

import java.util.ArrayList;
import java.util.Random;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class OrePopulator {
    private final ArrayList<Rule> rules;

    public OrePopulator() {
        this.rules = new ArrayList<>();
    }

    private int randInt(Random rand) {
        return rand.nextInt(200 + 200 + 1) - 200;
    }

    public void addRule(Rule rule) {
        if (!this.rules.contains(rule)) {
            this.rules.add(rule);
        }
    }

    public void populate(World world, Random random, Chunk chunk) {
        if (chunk == null) {
            return;
        }
        CraftWorld handle = (CraftWorld) world;
        int xr = this.randInt(random);

        if (xr >= 50) {
            new WorldGenCaves().a(handle.getHandle().chunkProviderServer, handle.getHandle(), chunk.getX(), chunk.getZ(), new ChunkSnapshot());
        } else if (xr <= -50) {
            new WorldGenCanyon().a(handle.getHandle().chunkProviderServer, handle.getHandle(), chunk.getX(), chunk.getZ(), new ChunkSnapshot());
        }

        for (final Rule bloc : this.rules) {
            for (int i = 0; i < bloc.round; ++i) {
                int x = chunk.getX() * 16 + random.nextInt(16);
                int y = bloc.minY + random.nextInt(bloc.maxY - bloc.minY);
                int z = chunk.getZ() * 16 + random.nextInt(16);
                this.generate(world, random, x, y, z, bloc.size, bloc);
            }
        }
    }

    private void generate(World world, Random rand, int x, int y, int z, int size, Rule material) {
        double rpi = rand.nextDouble() * Math.PI;
        double x2 = x + 8 + Math.sin(rpi) * size / 8.0;
        double x3 = x + 8 - Math.sin(rpi) * size / 8.0;
        double z2 = z + 8 + Math.cos(rpi) * size / 8.0;
        double z3 = z + 8 - Math.cos(rpi) * size / 8.0;
        double y2 = y + rand.nextInt(3) + 2;
        double y3 = y + rand.nextInt(3) + 2;

        for (int i = 0; i <= size; ++i) {
            double xPos = x2 + (x3 - x2) * i / size;
            double yPos = y2 + (y3 - y2) * i / size;
            double zPos = z2 + (z3 - z2) * i / size;
            double fuzz = rand.nextDouble() * size / 16.0;
            double fuzzXZ = (Math.sin((float) (i * Math.PI / size)) + 1.0) * fuzz + 1.0;
            double fuzzY = (Math.sin((float) (i * Math.PI / size)) + 1.0) * fuzz + 1.0;
            int xStart = (int) Math.floor(xPos - fuzzXZ / 2.0);
            int yStart = (int) Math.floor(yPos - fuzzY / 2.0);
            int zStart = (int) Math.floor(zPos - fuzzXZ / 2.0);
            int xEnd = (int) Math.floor(xPos + fuzzXZ / 2.0);
            int yEnd = (int) Math.floor(yPos + fuzzY / 2.0);
            int zEnd = (int) Math.floor(zPos + fuzzXZ / 2.0);

            for (int ix = xStart; ix <= xEnd; ++ix) {
                double xThresh = (ix + 0.5 - xPos) / (fuzzXZ / 2.0);

                if (xThresh * xThresh < 1.0) {
                    for (int iy = yStart; iy <= yEnd; ++iy) {
                        double yThresh = (iy + 0.5 - yPos) / (fuzzY / 2.0);

                        if (xThresh * xThresh + yThresh * yThresh < 1.0) {
                            for (int iz = zStart; iz <= zEnd; ++iz) {
                                double zThresh = (iz + 0.5 - zPos) / (fuzzXZ / 2.0);

                                if (xThresh * xThresh + yThresh * yThresh + zThresh * zThresh < 1.0) {
                                    Block block = this.getBlock(world, ix, iy, iz);
                                    if (block != null && block.getType() == Material.STONE) {
                                        block.setType(material.id);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private Block getBlock(World world, int x, int y, int z) {
        int cx = x >> 4;
        int cz = z >> 4;

        if (!world.isChunkLoaded(cx, cz) && !world.loadChunk(cx, cz, false)) {
            return null;
        }

        Chunk chunk = world.getChunkAt(cx, cz);
        if (chunk == null) {
            return null;
        }

        return chunk.getBlock(x & 0xF, y, z & 0xF);
    }

    public static class Rule {
        public Material id;
        public int round;
        public int minY;
        public int maxY;
        public int size;

        public Rule(Material type, int round, int minY, int maxY, int size) {
            this.id = type;
            this.round = round;
            this.minY = minY;
            this.maxY = maxY;
            this.size = size;
        }
    }
}
