package com.rivesuvacrispa.rivesundergroundbiomes;

import com.rivesuvacrispa.rivesundergroundbiomes.block.BiomeChestBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.RegisterEvent;

public final class ModBlockEntities {
    public static BlockEntityType<BiomeChestBlockEntity> BIOME_CHEST;

    public static void register(RegisterEvent.RegisterHelper<BlockEntityType<?>> helper) {
        BIOME_CHEST = BlockEntityType.Builder.of(
                        BiomeChestBlockEntity::new, ModBlocks.chests().toArray(new Block[0]))
                .build(null);
        helper.register(RivesUndergroundBiomes.id("biome_chest"), BIOME_CHEST);
    }

    private ModBlockEntities() {}
}
