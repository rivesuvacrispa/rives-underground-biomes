package com.rivesuvacrispa.rivesundergroundbiomes.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class WorldGenBiomes {
    // WorldGenRegion throws when asked for biomes of chunks that are not generated yet
    // so those come from the biome source
    public static Holder<Biome> at(WorldGenLevel level, BlockPos pos) {
        return level.getBiomeManager()
                .withDifferentSource((x, y, z) -> noiseBiome(level, x, y, z))
                .getBiome(pos);
    }

    private static Holder<Biome> noiseBiome(WorldGenLevel level, int x, int y, int z) {
        int chunkX = QuartPos.toSection(x);
        int chunkZ = QuartPos.toSection(z);
        if (level.hasChunk(chunkX, chunkZ)) {
            ChunkAccess chunk = level.getChunk(chunkX, chunkZ);
            if (chunk.getPersistedStatus().isOrAfter(ChunkStatus.BIOMES)) return chunk.getNoiseBiome(x, y, z);
        }
        return level.getUncachedNoiseBiome(x, y, z);
    }

    private WorldGenBiomes() {}
}
