package com.rivesuvacrispa.rivesundergroundbiomes.datagen;

import com.rivesuvacrispa.rivesundergroundbiomes.ModBlocks;
import com.rivesuvacrispa.rivesundergroundbiomes.ModEntities;
import com.rivesuvacrispa.rivesundergroundbiomes.RivesUndergroundBiomes;
import com.rivesuvacrispa.rivesundergroundbiomes.block.Host;
import com.rivesuvacrispa.rivesundergroundbiomes.block.ModBlockTags;
import com.rivesuvacrispa.rivesundergroundbiomes.block.OreKind;
import com.rivesuvacrispa.rivesundergroundbiomes.world.ModBiomeTags;
import com.rivesuvacrispa.rivesundergroundbiomes.world.ModStructureTags;
import com.rivesuvacrispa.rivesundergroundbiomes.world.Zone;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public final class TagProviders {
    static <T> TagKey<T> c(ResourceKey<? extends Registry<T>> registry, String path) {
        return TagKey.create(registry, ResourceLocation.fromNamespaceAndPath("c", path));
    }

    static <T> TagKey<T> forge(ResourceKey<? extends Registry<T>> registry, String path) {
        return TagKey.create(registry, ResourceLocation.fromNamespaceAndPath("forge", path));
    }

    public static class Blocks extends BlockTagsProvider {
        public Blocks(
                PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper files) {
            super(output, registries, RivesUndergroundBiomes.MOD_ID, files);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            IntrinsicHolderTagsProvider.IntrinsicTagAppender<Block> pickaxe = tag(BlockTags.MINEABLE_WITH_PICKAXE);
            IntrinsicHolderTagsProvider.IntrinsicTagAppender<Block> shovel = tag(BlockTags.MINEABLE_WITH_SHOVEL);
            IntrinsicHolderTagsProvider.IntrinsicTagAppender<Block> ores = tag(c(Registries.BLOCK, "ores"));
            // hosts count as base stone for moss, sculk and dripstone checks
            ModBlocks.newHosts().forEach(host -> {
                pickaxe.add(host);
                tag(BlockTags.BASE_STONE_OVERWORLD).add(host);
            });
            for (Host host : Host.VALUES) {
                for (OreKind kind : OreKind.VALUES) {
                    Block ore = ModBlocks.ore(host, kind);
                    // mud ores dig like mud
                    // tool tiers and Fortune work the same with a shovel
                    (host == Host.MUD ? shovel : pickaxe).add(ore);
                    ores.add(ore);
                    tag(kind.blockTag).add(ore);
                    tag(c(Registries.BLOCK, kind.id + "_ores")).add(ore);
                    if (kind.toolTier != null) tag(kind.toolTier).add(ore);
                }
            }
            pickaxe.add(ModBlocks.ICICLE, ModBlocks.POINTED_SANDSTONE);
            shovel.add(ModBlocks.POINTED_MUD, ModBlocks.QUICKSAND);
            pickaxe.add(ModBlocks.THIN_ICE);
            ModBlocks.permafrostBricks().forEach(pickaxe::add);
            ModBlocks.pearlstoneBricks().forEach(pickaxe::add);
            pickaxe.add(ModBlocks.DESERT_CHEST, ModBlocks.FROST_CHEST, ModBlocks.PRISMARINE_CHEST);
            pickaxe.add(ModBlocks.BUDDING_PRISMARINE, ModBlocks.PRISMARINE_CRYSTAL_ORE);
            ModBlocks.prismarineBuds().forEach(pickaxe::add);
            ores.add(ModBlocks.PRISMARINE_CRYSTAL_ORE);
            tag(BlockTags.NEEDS_STONE_TOOL).add(ModBlocks.PRISMARINE_CRYSTAL_ORE);
            tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.JUNGLE_CHEST, ModBlocks.SPIDER_CHEST);
            ModBlocks.chests().forEach(chest -> {
                tag(BlockTags.FEATURES_CANNOT_REPLACE).add(chest);
                tag(BlockTags.GUARDED_BY_PIGLINS).add(chest);
            });
            tag(BlockTags.STONE_BRICKS).add(ModBlocks.PERMAFROST_BRICKS);
            tag(BlockTags.STAIRS).add(ModBlocks.PERMAFROST_BRICK_STAIRS);
            tag(BlockTags.SLABS).add(ModBlocks.PERMAFROST_BRICK_SLAB);
            tag(BlockTags.WALLS).add(ModBlocks.PERMAFROST_BRICK_WALL);
            tag(BlockTags.STONE_BRICKS).add(ModBlocks.PEARLSTONE_BRICKS, ModBlocks.CHISELED_PEARLSTONE);
            tag(BlockTags.STAIRS).add(ModBlocks.PEARLSTONE_BRICK_STAIRS);
            tag(BlockTags.SLABS).add(ModBlocks.PEARLSTONE_BRICK_SLAB);
            tag(BlockTags.WALLS).add(ModBlocks.PEARLSTONE_BRICK_WALL);
            tag(BlockTags.STAIRS).add(ModBlocks.SMOOTH_PEARLSTONE_STAIRS);
            tag(BlockTags.SLABS).add(ModBlocks.SMOOTH_PEARLSTONE_SLAB);
            tag(BlockTags.WALLS).add(ModBlocks.SMOOTH_PEARLSTONE_WALL);
            IntrinsicHolderTagsProvider.IntrinsicTagAppender<Block> bare =
                    tag(ModBlockTags.REEF_BARE).addTag(BlockTags.BASE_STONE_OVERWORLD);
            for (OreKind kind : OreKind.VALUES) bare.addTag(kind.blockTag);
            bare.add(ModBlocks.PRISMARINE_CRYSTAL_ORE);
            IntrinsicHolderTagsProvider.IntrinsicTagAppender<Block> structure = tag(ModBlockTags.REEF_STRUCTURE)
                    .add(ModBlocks.PRISMARINE_CHEST)
                    .add(
                            net.minecraft.world.level.block.Blocks.COPPER_BLOCK,
                            net.minecraft.world.level.block.Blocks.CUT_COPPER,
                            net.minecraft.world.level.block.Blocks.CUT_COPPER_STAIRS,
                            net.minecraft.world.level.block.Blocks.CUT_COPPER_SLAB,
                            net.minecraft.world.level.block.Blocks.WAXED_COPPER_BLOCK,
                            net.minecraft.world.level.block.Blocks.WAXED_CUT_COPPER,
                            net.minecraft.world.level.block.Blocks.WAXED_CUT_COPPER_STAIRS,
                            net.minecraft.world.level.block.Blocks.WAXED_CUT_COPPER_SLAB,
                            net.minecraft.world.level.block.Blocks.EXPOSED_COPPER,
                            net.minecraft.world.level.block.Blocks.EXPOSED_CUT_COPPER,
                            net.minecraft.world.level.block.Blocks.EXPOSED_CUT_COPPER_STAIRS,
                            net.minecraft.world.level.block.Blocks.EXPOSED_CUT_COPPER_SLAB,
                            net.minecraft.world.level.block.Blocks.WAXED_EXPOSED_COPPER,
                            net.minecraft.world.level.block.Blocks.WAXED_EXPOSED_CUT_COPPER,
                            net.minecraft.world.level.block.Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS,
                            net.minecraft.world.level.block.Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB,
                            net.minecraft.world.level.block.Blocks.WEATHERED_COPPER,
                            net.minecraft.world.level.block.Blocks.WEATHERED_CUT_COPPER,
                            net.minecraft.world.level.block.Blocks.WEATHERED_CUT_COPPER_STAIRS,
                            net.minecraft.world.level.block.Blocks.WEATHERED_CUT_COPPER_SLAB,
                            net.minecraft.world.level.block.Blocks.WAXED_WEATHERED_COPPER,
                            net.minecraft.world.level.block.Blocks.WAXED_WEATHERED_CUT_COPPER,
                            net.minecraft.world.level.block.Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS,
                            net.minecraft.world.level.block.Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB,
                            net.minecraft.world.level.block.Blocks.OXIDIZED_COPPER,
                            net.minecraft.world.level.block.Blocks.OXIDIZED_CUT_COPPER,
                            net.minecraft.world.level.block.Blocks.OXIDIZED_CUT_COPPER_STAIRS,
                            net.minecraft.world.level.block.Blocks.OXIDIZED_CUT_COPPER_SLAB,
                            net.minecraft.world.level.block.Blocks.WAXED_OXIDIZED_COPPER,
                            net.minecraft.world.level.block.Blocks.WAXED_OXIDIZED_CUT_COPPER,
                            net.minecraft.world.level.block.Blocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS,
                            net.minecraft.world.level.block.Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB,
                            net.minecraft.world.level.block.Blocks.DARK_PRISMARINE,
                            net.minecraft.world.level.block.Blocks.PRISMARINE_BRICKS,
                            net.minecraft.world.level.block.Blocks.PRISMARINE_BRICK_STAIRS,
                            net.minecraft.world.level.block.Blocks.PRISMARINE_BRICK_SLAB,
                            net.minecraft.world.level.block.Blocks.GLASS,
                            net.minecraft.world.level.block.Blocks.SPAWNER,
                            net.minecraft.world.level.block.Blocks.BARREL,
                            net.minecraft.world.level.block.Blocks.BLAST_FURNACE,
                            net.minecraft.world.level.block.Blocks.REDSTONE_LAMP,
                            net.minecraft.world.level.block.Blocks.LIGHTNING_ROD,
                            net.minecraft.world.level.block.Blocks.LADDER,
                            net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS,
                            net.minecraft.world.level.block.Blocks.DECORATED_POT,
                            net.minecraft.world.level.block.Blocks.GOLD_BLOCK,
                            net.minecraft.world.level.block.Blocks.RAW_GOLD_BLOCK,
                            net.minecraft.world.level.block.Blocks.EMERALD_BLOCK,
                            net.minecraft.world.level.block.Blocks.LAPIS_BLOCK,
                            net.minecraft.world.level.block.Blocks.WET_SPONGE,
                            net.minecraft.world.level.block.Blocks.SEA_LANTERN)
                    .add(ModBlocks.BUDDING_PRISMARINE);
            ModBlocks.prismarineBuds().forEach(structure::add);
            ModBlocks.pearlstoneBricks().forEach(structure::add);
            IntrinsicHolderTagsProvider.IntrinsicTagAppender<Block> masonry = tag(ModBlockTags.PEARLSTONE_MASONRY);
            ModBlocks.pearlstoneBricks().forEach(masonry::add);
            tag(BlockTags.ICE).add(ModBlocks.THIN_ICE);
            shovel.add(ModBlocks.PEARL_SAND);
            tag(BlockTags.SAND).add(ModBlocks.PEARL_SAND);
            tag(ModBlockTags.ROOT_PIERCEABLE)
                    .addTag(BlockTags.BASE_STONE_OVERWORLD)
                    .addTag(BlockTags.DIRT)
                    .add(net.minecraft.world.level.block.Blocks.GRAVEL, net.minecraft.world.level.block.Blocks.CLAY);
            IntrinsicHolderTagsProvider.IntrinsicTagAppender<Block> speleothems =
                    tag(ModBlockTags.SPELEOTHEMS).add(net.minecraft.world.level.block.Blocks.POINTED_DRIPSTONE);
            ModBlocks.speleothems().forEach(speleothems::add);
            tag(ModBlockTags.ANTHILL_PLACEABLE)
                    .addTag(BlockTags.SAND)
                    .add(
                            net.minecraft.world.level.block.Blocks.SANDSTONE,
                            net.minecraft.world.level.block.Blocks.RED_SANDSTONE,
                            ModBlocks.SANDSLATE);
        }
    }

    public static class Items extends ItemTagsProvider {
        public Items(
                PackOutput output,
                CompletableFuture<HolderLookup.Provider> registries,
                CompletableFuture<TagLookup<Block>> blockTags,
                ExistingFileHelper files) {
            super(output, registries, blockTags, RivesUndergroundBiomes.MOD_ID, files);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            copy(c(Registries.BLOCK, "ores"), c(Registries.ITEM, "ores"));
            for (OreKind kind : OreKind.VALUES) {
                copy(kind.blockTag, kind.itemTag);
                copy(c(Registries.BLOCK, kind.id + "_ores"), c(Registries.ITEM, kind.id + "_ores"));
            }
            copy(BlockTags.STONE_BRICKS, ItemTags.STONE_BRICKS);
            copy(BlockTags.STAIRS, ItemTags.STAIRS);
            copy(BlockTags.SLABS, ItemTags.SLABS);
            copy(BlockTags.WALLS, ItemTags.WALLS);
            // hosts count as cobblestone for stone tools and furnaces like cobbled deepslate
            ModBlocks.newHosts().forEach(host -> {
                tag(ItemTags.STONE_TOOL_MATERIALS).add(host.asItem());
                tag(ItemTags.STONE_CRAFTING_MATERIALS).add(host.asItem());
            });
        }
    }

    public static class EntityTypes extends EntityTypeTagsProvider {
        public EntityTypes(
                PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper files) {
            super(output, registries, RivesUndergroundBiomes.MOD_ID, files);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            tag(EntityTypeTags.SKELETONS).add(ModEntities.MUMMY_SKELETON);
            tag(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES).add(ModEntities.FROZEN);
            tag(EntityTypeTags.POWDER_SNOW_WALKABLE_MOBS).add(ModEntities.FROZEN);
        }
    }

    public static class Biomes extends TagsProvider<Biome> {
        public Biomes(
                PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper files) {
            super(output, Registries.BIOME, registries, RivesUndergroundBiomes.MOD_ID, files);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            tag(Zone.DESERT.surfaceTag)
                    .add(net.minecraft.world.level.biome.Biomes.DESERT)
                    .addOptionalTag(c(Registries.BIOME, "desert"))
                    .addOptionalTag(c(Registries.BIOME, "is_desert"))
                    .addOptionalTag(forge(Registries.BIOME, "is_desert"));
            tag(Zone.JUNGLE.surfaceTag)
                    .addTag(BiomeTags.IS_JUNGLE)
                    .addOptionalTag(c(Registries.BIOME, "jungle"))
                    .addOptionalTag(c(Registries.BIOME, "is_jungle"))
                    .addOptionalTag(ResourceLocation.fromNamespaceAndPath("natures_spirit", "is_tropical_woods"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("regions_unexplored", "bamboo_forest"));
            tag(Zone.ICE.surfaceTag)
                    .add(
                            net.minecraft.world.level.biome.Biomes.SNOWY_PLAINS,
                            net.minecraft.world.level.biome.Biomes.ICE_SPIKES,
                            net.minecraft.world.level.biome.Biomes.SNOWY_TAIGA,
                            net.minecraft.world.level.biome.Biomes.SNOWY_BEACH,
                            net.minecraft.world.level.biome.Biomes.FROZEN_RIVER,
                            net.minecraft.world.level.biome.Biomes.FROZEN_OCEAN,
                            net.minecraft.world.level.biome.Biomes.DEEP_FROZEN_OCEAN,
                            net.minecraft.world.level.biome.Biomes.GROVE,
                            net.minecraft.world.level.biome.Biomes.SNOWY_SLOPES,
                            net.minecraft.world.level.biome.Biomes.FROZEN_PEAKS,
                            net.minecraft.world.level.biome.Biomes.JAGGED_PEAKS)
                    .addOptionalTag(c(Registries.BIOME, "snowy"))
                    .addOptionalTag(c(Registries.BIOME, "icy"))
                    .addOptionalTag(c(Registries.BIOME, "is_snowy"))
                    .addOptionalTag(c(Registries.BIOME, "is_icy"))
                    .addOptionalTag(forge(Registries.BIOME, "is_snowy"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("biomeswevegone", "frosted_taiga"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("biomeswevegone", "frosted_coniferous_forest"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("natures_spirit", "snowy_redwood_forest"));
            tag(Zone.REEF.surfaceTag).add(net.minecraft.world.level.biome.Biomes.WARM_OCEAN);
            tag(ModBiomeTags.NO_UNDERGROUND_ZONE)
                    .addOptional(ResourceLocation.fromNamespaceAndPath("natures_spirit", "snowcapped_red_peaks"))
                    .addOptionalTag(c(Registries.BIOME, "caves"))
                    .addOptionalTag(forge(Registries.BIOME, "is_underground"));

            tag(ModBiomeTags.REPLACEABLE_CAVES)
                    .add(
                            net.minecraft.world.level.biome.Biomes.LUSH_CAVES,
                            net.minecraft.world.level.biome.Biomes.DRIPSTONE_CAVES)
                    .addTag(ModBiomeTags.TERRALITH_CAVES)
                    .addTag(ModBiomeTags.YUNGS_CAVES);
            TagsProvider.TagAppender<Biome> terralith = tag(ModBiomeTags.TERRALITH_CAVES);
            for (String cave : new String[] {
                "andesite_caves", "deep_caves", "diorite_caves", "frostfire_caves", "fungal_caves",
                "granite_caves", "infested_caves", "mantle_caves", "thermal_caves", "tuff_caves"
            }) {
                terralith.addOptional(ResourceLocation.fromNamespaceAndPath("terralith", "cave/" + cave));
            }
            tag(ModBiomeTags.YUNGS_CAVES)
                    .addOptional(ResourceLocation.fromNamespaceAndPath("yungscavebiomes", "lost_caves"))
                    .addOptional(ResourceLocation.fromNamespaceAndPath("yungscavebiomes", "frosted_caves"));
            tag(ModBiomeTags.INHERITS_NEIGHBOURS).addTag(BiomeTags.IS_RIVER).addTag(BiomeTags.IS_BEACH);

            for (Zone zone : Zone.VALUES) {
                tag(BiomeTags.IS_OVERWORLD).add(zone.biome);
                tag(c(Registries.BIOME, "caves")).add(zone.biome);
                if (zone != Zone.REEF) tag(BiomeTags.HAS_MINESHAFT).add(zone.biome);
            }
            tag(BiomeTags.PLAYS_UNDERWATER_MUSIC).add(Zone.REEF.biome);
            tag(BiomeTags.SNOW_GOLEM_MELTS).add(Zone.DESERT.biome);
            tag(c(Registries.BIOME, "climate_hot")).add(Zone.DESERT.biome, Zone.JUNGLE.biome);
            tag(c(Registries.BIOME, "climate_dry")).add(Zone.DESERT.biome);
            tag(c(Registries.BIOME, "climate_wet")).add(Zone.JUNGLE.biome);
            tag(c(Registries.BIOME, "climate_cold")).add(Zone.ICE.biome);
            tag(TagKey.create(
                            Registries.BIOME,
                            ResourceLocation.fromNamespaceAndPath("stoneholm", "has_structure/underground_village")))
                    .add(Zone.JUNGLE.biome, Zone.ICE.biome);
        }
    }

    public static class Structures extends TagsProvider<Structure> {
        public Structures(
                PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper files) {
            super(output, Registries.STRUCTURE, registries, RivesUndergroundBiomes.MOD_ID, files);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            tag(ModStructureTags.REEF_AVOIDS).add(BuiltinStructures.STRONGHOLD, BuiltinStructures.ANCIENT_CITY);
            tag(ModStructureTags.NOT_IN_REEF).add(BuiltinStructures.MINESHAFT, BuiltinStructures.MINESHAFT_MESA);
        }
    }

    private TagProviders() {}
}
