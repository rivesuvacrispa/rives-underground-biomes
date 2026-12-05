package com.rivesuvacrispa.rivesundergroundbiomes.client;

import com.rivesuvacrispa.rivesundergroundbiomes.RivesUndergroundBiomes;
import com.rivesuvacrispa.rivesundergroundbiomes.block.BiomeChestBlockEntity;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.util.HashMap;
import java.util.Map;

public class BiomeChestRenderer extends ChestRenderer<BiomeChestBlockEntity> {
    private final Map<Block, Material> materials = new HashMap<>();

    public BiomeChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Material getMaterial(BiomeChestBlockEntity chest, ChestType type) {
        return materials.computeIfAbsent(
                chest.getBlockState().getBlock(),
                block -> new Material(
                        Sheets.CHEST_SHEET,
                        RivesUndergroundBiomes.id("entity/"
                                + BuiltInRegistries.BLOCK.getKey(block).getPath())));
    }
}
