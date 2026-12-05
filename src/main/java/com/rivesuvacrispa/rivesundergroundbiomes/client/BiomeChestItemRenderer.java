package com.rivesuvacrispa.rivesundergroundbiomes.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rivesuvacrispa.rivesundergroundbiomes.block.BiomeChestBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class BiomeChestItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final BiomeChestBlockEntity display;

    public BiomeChestItemRenderer(Block chest) {
        super(
                Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
        this.display = new BiomeChestBlockEntity(BlockPos.ZERO, chest.defaultBlockState());
    }

    @Override
    public void renderByItem(
            ItemStack stack,
            ItemDisplayContext context,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            int overlay) {
        Minecraft.getInstance()
                .getBlockEntityRenderDispatcher()
                .renderItem(display, poseStack, buffers, light, overlay);
    }
}
