package com.rivesuvacrispa.rivesundergroundbiomes.datagen;

import com.rivesuvacrispa.rivesundergroundbiomes.ModBlocks;
import com.rivesuvacrispa.rivesundergroundbiomes.ModEntities;
import com.rivesuvacrispa.rivesundergroundbiomes.RivesUndergroundBiomes;
import com.rivesuvacrispa.rivesundergroundbiomes.block.Host;
import com.rivesuvacrispa.rivesundergroundbiomes.block.OreKind;
import com.rivesuvacrispa.rivesundergroundbiomes.world.Zone;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.LanguageProvider;

import java.util.Arrays;
import java.util.stream.Collectors;

public class LangProvider extends LanguageProvider {
    public LangProvider(PackOutput output) {
        super(output, RivesUndergroundBiomes.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup." + RivesUndergroundBiomes.MOD_ID, "Rives Underground Biomes");
        add(biomeKey(Zone.DESERT.biome), "Underground Desert");
        add(biomeKey(Zone.JUNGLE.biome), "Underground Jungle");
        add(biomeKey(Zone.ICE.biome), "Ice Caves");
        add(biomeKey(Zone.REEF.biome), "Underground Reef");
        add(ModBlocks.QUICKSAND, "Quicksand");
        add(ModBlocks.QUICKSAND_BUCKET, "Quicksand Bucket");
        add(ModBlocks.THIN_ICE, "Thin Ice");
        add(ModBlocks.PEARL_SAND, "Pearl Sand");
        ModBlocks.newHosts().forEach(block -> add(block, titleOf(block)));
        ModBlocks.decorations().forEach(block -> add(block, titleOf(block)));
        ModBlocks.permafrostBricks().forEach(block -> add(block, titleOf(block)));
        ModBlocks.pearlstoneBricks().forEach(block -> add(block, titleOf(block)));
        ModBlocks.chests().forEach(block -> add(block, titleOf(block)));
        ModBlocks.prismarineBuds().forEach(block -> add(block, titleOf(block)));
        add(ModBlocks.BUDDING_PRISMARINE, "Budding Prismarine");
        add(ModBlocks.PRISMARINE_CRYSTAL_ORE, "Prismarine Crystal Ore");
        add(ModEntities.ANT, "Ant");
        add(ModEntities.MUMMY_SKELETON, "Mummy Skeleton");
        add(ModEntities.FROZEN, "Frozen");
        add(ModEntities.JUNGLE_SLIME, "Jungle Slime");
        add(ModEntities.JUNGLE_SPIDER, "Jungle Spider");
        ModEntities.SPAWN_EGGS.forEach(
                egg -> add(egg, title(BuiltInRegistries.ITEM.getKey(egg).getPath())));
        for (Host host : Host.VALUES) {
            for (OreKind kind : OreKind.VALUES) {
                Block ore = ModBlocks.ore(host, kind);
                add(ore, titleOf(ore));
            }
        }
    }

    private static String biomeKey(ResourceKey<Biome> biome) {
        return "biome." + biome.location().getNamespace() + "."
                + biome.location().getPath();
    }

    private static String titleOf(Block block) {
        return title(BuiltInRegistries.BLOCK.getKey(block).getPath());
    }

    private static String title(String id) {
        return Arrays.stream(id.split("_"))
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}
