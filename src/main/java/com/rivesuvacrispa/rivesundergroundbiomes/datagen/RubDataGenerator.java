package com.rivesuvacrispa.rivesundergroundbiomes.datagen;

import com.rivesuvacrispa.rivesundergroundbiomes.RivesUndergroundBiomes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = RivesUndergroundBiomes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class RubDataGenerator {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper files = event.getExistingFileHelper();
        boolean server = event.includeServer();
        boolean client = event.includeClient();

        RegistrySetBuilder worldgen = new RegistrySetBuilder()
                .add(Registries.CONFIGURED_FEATURE, ModWorldgen::configured)
                .add(Registries.PLACED_FEATURE, ModWorldgen::placed)
                .add(Registries.BIOME, BiomeProvider::bootstrap);
        DatapackBuiltinEntriesProvider worldgenProvider = generator.addProvider(
                server,
                new DatapackBuiltinEntriesProvider(
                        output, event.getLookupProvider(), worldgen, Set.of(RivesUndergroundBiomes.MOD_ID)));
        CompletableFuture<HolderLookup.Provider> registries = worldgenProvider.getRegistryProvider();

        generator.addProvider(client, new ModelProvider(output));
        generator.addProvider(server, new LootTables(output));
        TagProviders.Blocks blockTags =
                generator.addProvider(server, new TagProviders.Blocks(output, registries, files));
        generator.addProvider(server, new TagProviders.Items(output, registries, blockTags.contentsGetter(), files));
        generator.addProvider(server, new TagProviders.Biomes(output, registries, files));
        generator.addProvider(server, new TagProviders.EntityTypes(output, registries, files));
        generator.addProvider(server, new TagProviders.Structures(output, registries, files));
        generator.addProvider(server, new RecipeProvider(output));
        generator.addProvider(client, new LangProvider(output));
        generator.addProvider(server, new CreateCrushingProvider(output));
    }

    private static class LootTables extends LootTableProvider {
        LootTables(PackOutput output) {
            super(
                    output,
                    Set.of(),
                    List.of(
                            new SubProviderEntry(LootProvider::new, LootContextParamSets.BLOCK),
                            new SubProviderEntry(EntityLootProvider::new, LootContextParamSets.ENTITY),
                            new SubProviderEntry(ChestLootProvider::new, LootContextParamSets.CHEST)));
        }

        // stops vanilla validation
        @Override
        protected void validate(Map<ResourceLocation, LootTable> map, ValidationContext context) {}
    }

    private RubDataGenerator() {}
}
