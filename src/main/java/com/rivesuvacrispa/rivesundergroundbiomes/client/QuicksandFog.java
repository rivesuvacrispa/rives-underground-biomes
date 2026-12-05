package com.rivesuvacrispa.rivesundergroundbiomes.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.rivesuvacrispa.rivesundergroundbiomes.ModBlocks;
import com.rivesuvacrispa.rivesundergroundbiomes.RivesUndergroundBiomes;
import net.minecraft.client.Camera;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = RivesUndergroundBiomes.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE,
        value = Dist.CLIENT)
public final class QuicksandFog {
    private static final int QUICKSAND_FOG = 0xA8916A;

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor event) {
        if (!inQuicksand(event.getCamera())) return;
        event.setRed((QUICKSAND_FOG >> 16 & 255) / 255F);
        event.setGreen((QUICKSAND_FOG >> 8 & 255) / 255F);
        event.setBlue((QUICKSAND_FOG & 255) / 255F);
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog event) {
        if (!inQuicksand(event.getCamera())) return;
        event.setNearPlaneDistance(0.0F);
        event.setFarPlaneDistance(3.0F);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    private static boolean inQuicksand(Camera camera) {
        Level level = camera.getEntity() == null ? null : camera.getEntity().level();
        return level != null && level.getBlockState(camera.getBlockPosition()).is(ModBlocks.QUICKSAND);
    }

    private QuicksandFog() {}
}
