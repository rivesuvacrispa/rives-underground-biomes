package com.rivesuvacrispa.rivesundergroundbiomes;

import com.rivesuvacrispa.rivesundergroundbiomes.world.Conversions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

@Mod(RivesUndergroundBiomes.MOD_ID)
public class RivesUndergroundBiomes {
    public static final String MOD_ID = "rives_underground_biomes";
    public static final Logger LOGGER = LoggerFactory.getLogger("Rives' Underground Biomes");

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public RivesUndergroundBiomes(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        modBus.addListener(RivesUndergroundBiomes::register);
        modBus.addListener(ModEntities::createAttributes);
        modBus.addListener(ModEntities::registerSpawnPlacements);
        modBus.addListener(RivesUndergroundBiomes::addBuiltinPacks);
        modBus.addListener((FMLCommonSetupEvent event) -> Conversions.build());
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, ModBlocks::registerBlocks);
        event.register(Registries.ENTITY_TYPE, ModEntities::registerTypes);
        event.register(Registries.ITEM, helper -> {
            ModBlocks.registerItems(helper);
            ModEntities.registerSpawnEggs(helper);
        });
        event.register(Registries.BLOCK_ENTITY_TYPE, ModBlockEntities::register);
        event.register(Registries.FEATURE, ModFeatures::registerFeatures);
        event.register(Registries.STRUCTURE_PROCESSOR, ModFeatures::registerProcessors);
        event.register(
                Registries.CREATIVE_MODE_TAB,
                helper -> helper.register(
                        id("main"),
                        CreativeModeTab.builder()
                                .title(Component.translatable("itemGroup." + MOD_ID))
                                .icon(() -> new ItemStack(ModBlocks.GLOWSHROOM))
                                .displayItems((params, output) -> ModBlocks.ALL_ITEMS.forEach(output::accept))
                                .build()));
    }

    // Built in resource packs to make other cave mods overwrite ours
    private static void addBuiltinPacks(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) return;
        addBuiltinPack(event, "keep_terralith_caves", "Terralith caves overwrite Rives'");
        addBuiltinPack(event, "keep_yungs_caves", "YUNG's caves overwrite Rives'");
    }

    private static void addBuiltinPack(AddPackFindersEvent event, String name, String title) {
        Path path = ModList.get().getModFileById(MOD_ID).getFile().findResource("resourcepacks", name);
        Pack pack = Pack.readMetaAndCreate(
                id(name).toString(),
                Component.literal(title),
                false,
                packId -> new PathPackResources(packId, path, true),
                PackType.SERVER_DATA,
                Pack.Position.TOP,
                PackSource.FEATURE // listed but not enabled by default
                );
        if (pack == null) {
            LOGGER.error("Built in pack {} has no valid pack.mcmeta", name);
            return;
        }
        event.addRepositorySource(consumer -> consumer.accept(pack));
    }
}
