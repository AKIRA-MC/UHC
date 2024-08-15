package fr.akiramc.uhc.util;

import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;

public class VoidGenerator extends ChunkGenerator {
    @Override
    public byte[] generate(World world, java.util.Random random, int x, int z) {
        return new byte[32768];
    }
}
