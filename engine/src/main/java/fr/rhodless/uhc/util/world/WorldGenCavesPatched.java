package fr.rhodless.uhc.util.world;

import lombok.SneakyThrows;
import net.minecraft.server.v1_8_R3.*;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.generator.NormalChunkGenerator;

import java.lang.reflect.Field;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class WorldGenCavesPatched extends WorldGenCaves {
    private final int amount;

    public WorldGenCavesPatched(int amountOfCaves) {
        this.amount = amountOfCaves;
    }

    @Override
    public void a(IChunkProvider chunkProvider, World world, int chunkX, int chunkZ, ChunkSnapshot chunksnapshot) {
        for (int i = 0; i < this.amount; i++) {
            int k = this.a;
            this.c = world;
            this.b.setSeed(world.getSeed() + i);
            long l = this.b.nextLong();
            long i1 = this.b.nextLong();
            for (int j1 = chunkX - k; j1 <= chunkX + k; j1++) {
                for (int k1 = chunkZ - k; k1 <= chunkZ + k; k1++) {
                    long l1 = j1 * l;
                    long i2 = k1 * i1;
                    this.b.setSeed(l1 ^ i2 ^ world.getSeed());
                    a(world, j1, k1, chunkX, chunkZ, chunksnapshot);
                }
            }
        }
    }

    @SneakyThrows
    public static void load(org.bukkit.World world, int amountOfCaves) {
        WorldServer worldServer = ((CraftWorld) world).getHandle();
        Field chunkProviderWorldField = World.class.getDeclaredField("chunkProvider");
        chunkProviderWorldField.setAccessible(true);
        Field chunkProviderChunkProviderField = ChunkProviderServer.class.getDeclaredField("chunkProvider");
        chunkProviderChunkProviderField.setAccessible(true);
        Field chunkProviderField = NormalChunkGenerator.class.getDeclaredField("provider");
        chunkProviderField.setAccessible(true);
        Field worldGenCaveField = ChunkProviderGenerate.class.getDeclaredField("u");
        worldGenCaveField.setAccessible(true);
        worldGenCaveField.set(chunkProviderField.get(chunkProviderChunkProviderField.get(chunkProviderWorldField.get(worldServer))), new WorldGenCavesPatched(amountOfCaves));
    }
}