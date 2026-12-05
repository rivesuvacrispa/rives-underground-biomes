package com.rivesuvacrispa.rivesundergroundbiomes.client;

import com.rivesuvacrispa.rivesundergroundbiomes.ModBlockEntities;
import com.rivesuvacrispa.rivesundergroundbiomes.ModEntities;
import com.rivesuvacrispa.rivesundergroundbiomes.RivesUndergroundBiomes;
import com.rivesuvacrispa.rivesundergroundbiomes.entity.JungleSpider;
import net.minecraft.client.renderer.entity.SilverfishRenderer;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = RivesUndergroundBiomes.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public final class RivesUndergroundBiomesClient {
    private static final ResourceLocation ANT = RivesUndergroundBiomes.id("textures/entity/ant.png");
    private static final ResourceLocation MUMMY_SKELETON =
            RivesUndergroundBiomes.id("textures/entity/mummy_skeleton.png");
    private static final ResourceLocation FROZEN = RivesUndergroundBiomes.id("textures/entity/frozen.png");
    private static final ResourceLocation JUNGLE_SPIDER =
            RivesUndergroundBiomes.id("textures/entity/jungle_spider.png");

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.BIOME_CHEST, BiomeChestRenderer::new);

        event.registerEntityRenderer(ModEntities.ANT, context -> new SilverfishRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(Silverfish entity) {
                return ANT;
            }
        });
        event.registerEntityRenderer(ModEntities.MUMMY_SKELETON, context -> new SkeletonRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(AbstractSkeleton entity) {
                return MUMMY_SKELETON;
            }
        });
        event.registerEntityRenderer(ModEntities.FROZEN, context -> new ZombieRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(Zombie entity) {
                return FROZEN;
            }
        });
        event.registerEntityRenderer(ModEntities.JUNGLE_SPIDER, context -> new SpiderRenderer<JungleSpider>(context) {
            @Override
            public ResourceLocation getTextureLocation(JungleSpider entity) {
                return JUNGLE_SPIDER;
            }
        });
        event.registerEntityRenderer(ModEntities.JUNGLE_SLIME, JungleSlimeRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(JungleSlimeRenderer.SPIKES, JungleSlimeRenderer::createSpikesLayer);
    }

    private RivesUndergroundBiomesClient() {}
}
