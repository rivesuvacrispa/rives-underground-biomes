package com.rivesuvacrispa.rivesundergroundbiomes.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.rivesuvacrispa.rivesundergroundbiomes.ModBlocks;
import com.rivesuvacrispa.rivesundergroundbiomes.ModEntities;
import com.rivesuvacrispa.rivesundergroundbiomes.RivesUndergroundBiomes;
import com.rivesuvacrispa.rivesundergroundbiomes.block.Host;
import com.rivesuvacrispa.rivesundergroundbiomes.block.OreKind;
import com.rivesuvacrispa.rivesundergroundbiomes.block.SpeleothemBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.blockstates.BlockStateGenerator;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.DelegatedModel;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.data.models.model.TexturedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ModelProvider implements DataProvider {
    // our own copy of the vanilla chest item model, mods like Enhanced Block Entities replace that one
    private static final ModelTemplate CHEST_ITEM = new ModelTemplate(
            Optional.of(RivesUndergroundBiomes.id("item/template_chest")), Optional.empty(), TextureSlot.PARTICLE);
    private static final ModelTemplate SPELEOTHEM = new ModelTemplate(
            Optional.of(ResourceLocation.withDefaultNamespace("block/pointed_dripstone")),
            Optional.empty(),
            TextureSlot.CROSS);

    private final PackOutput.PathProvider blockStates;
    private final PackOutput.PathProvider models;

    public ModelProvider(PackOutput output) {
        this.blockStates = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "blockstates");
        this.models = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "models");
    }

    // same as the vanilla model provider but only for our blocks
    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        Map<Block, BlockStateGenerator> states = new LinkedHashMap<>();
        Map<ResourceLocation, Supplier<JsonElement>> modelJsons = new LinkedHashMap<>();
        Set<Item> skippedItems = new HashSet<>();
        BlockModelGenerators blocks = new BlockModelGenerators(
                state -> {
                    if (states.put(state.getBlock(), state) != null)
                        throw new IllegalStateException("Duplicate blockstate definition for " + state.getBlock());
                },
                (id, json) -> {
                    if (modelJsons.put(id, json) != null)
                        throw new IllegalStateException("Duplicate model definition for " + id);
                },
                skippedItems::add);
        generateBlockStateModels(blocks);
        generateItemModels(new ItemModelGenerators(blocks.modelOutput));

        List<Block> missing = BuiltInRegistries.BLOCK.stream()
                .filter(block ->
                        BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(RivesUndergroundBiomes.MOD_ID))
                .filter(block -> !states.containsKey(block))
                .toList();
        if (!missing.isEmpty()) throw new IllegalStateException("Missing blockstate definitions for: " + missing);
        for (Block block : states.keySet()) {
            Item item = Item.BY_BLOCK.get(block);
            if (item == null || skippedItems.contains(item)) continue;
            modelJsons.putIfAbsent(
                    ModelLocationUtils.getModelLocation(item),
                    new DelegatedModel(ModelLocationUtils.getModelLocation(block)));
        }
        Map<ResourceLocation, String> renderTypes = renderTypes(states);

        List<CompletableFuture<?>> saves = new ArrayList<>();
        states.forEach((block, state) -> saves.add(
                DataProvider.saveStable(output, state.get(), blockStates.json(BuiltInRegistries.BLOCK.getKey(block)))));
        modelJsons.forEach((id, json) -> {
            JsonElement model = json.get();
            String renderType = renderTypes.get(id);
            if (renderType != null) model.getAsJsonObject().addProperty("render_type", renderType);
            saves.add(DataProvider.saveStable(output, model, models.json(id)));
        });
        return CompletableFuture.allOf(saves.toArray(CompletableFuture[]::new));
    }

    // every model used by the block states gets the block render type
    private static Map<ResourceLocation, String> renderTypes(Map<Block, BlockStateGenerator> states) {
        Map<Block, String> byBlock = new HashMap<>();
        ModBlocks.decorations().forEach(block -> byBlock.put(block, "minecraft:cutout"));
        ModBlocks.prismarineBuds().forEach(block -> byBlock.put(block, "minecraft:cutout"));
        byBlock.put(ModBlocks.THIN_ICE, "minecraft:translucent");
        byBlock.put(ModBlocks.PRISMARINE_CRYSTAL_ORE, "minecraft:cutout_mipped");
        Map<ResourceLocation, String> byModel = new HashMap<>();
        byBlock.forEach(
                (block, renderType) -> collectModels(states.get(block).get(), model -> byModel.put(model, renderType)));
        return byModel;
    }

    private static void collectModels(JsonElement json, Consumer<ResourceLocation> models) {
        if (json.isJsonArray()) {
            json.getAsJsonArray().forEach(element -> collectModels(element, models));
        } else if (json.isJsonObject()) {
            json.getAsJsonObject().entrySet().forEach(entry -> {
                if (entry.getKey().equals("model") && entry.getValue().isJsonPrimitive()) {
                    models.accept(ResourceLocation.parse(entry.getValue().getAsString()));
                } else {
                    collectModels(entry.getValue(), models);
                }
            });
        }
    }

    @Override
    public String getName() {
        return "Block states and models";
    }

    private void generateBlockStateModels(BlockModelGenerators generators) {
        generators.createAxisAlignedPillarBlock(ModBlocks.SANDSLATE, TexturedModel.COLUMN);
        generators.createAxisAlignedPillarBlock(ModBlocks.MUDSTONE, TexturedModel.COLUMN);
        generators.createAxisAlignedPillarBlock(ModBlocks.GLACISLATE, TexturedModel.COLUMN);
        generators.createTrivialCube(ModBlocks.PERMAFROST);
        generators.createTrivialCube(ModBlocks.PEARLSTONE);
        generators.createTrivialCube(ModBlocks.PEARL_SAND);
        generators.createRotatedPillarWithHorizontalVariant(
                ModBlocks.PEARLSTONE_PILLAR, TexturedModel.COLUMN_ALT, TexturedModel.COLUMN_HORIZONTAL_ALT);
        generators
                .family(ModBlocks.PERMAFROST_BRICKS)
                .generateFor(new BlockFamily.Builder(ModBlocks.PERMAFROST_BRICKS)
                        .stairs(ModBlocks.PERMAFROST_BRICK_STAIRS)
                        .slab(ModBlocks.PERMAFROST_BRICK_SLAB)
                        .wall(ModBlocks.PERMAFROST_BRICK_WALL)
                        .getFamily());
        generators
                .family(ModBlocks.PEARLSTONE_BRICKS)
                .generateFor(new BlockFamily.Builder(ModBlocks.PEARLSTONE_BRICKS)
                        .stairs(ModBlocks.PEARLSTONE_BRICK_STAIRS)
                        .slab(ModBlocks.PEARLSTONE_BRICK_SLAB)
                        .wall(ModBlocks.PEARLSTONE_BRICK_WALL)
                        .chiseled(ModBlocks.CHISELED_PEARLSTONE)
                        .getFamily());
        generators
                .family(ModBlocks.SMOOTH_PEARLSTONE)
                .generateFor(new BlockFamily.Builder(ModBlocks.SMOOTH_PEARLSTONE)
                        .stairs(ModBlocks.SMOOTH_PEARLSTONE_STAIRS)
                        .slab(ModBlocks.SMOOTH_PEARLSTONE_SLAB)
                        .wall(ModBlocks.SMOOTH_PEARLSTONE_WALL)
                        .getFamily());
        for (Host host : Host.VALUES) {
            for (OreKind kind : OreKind.VALUES) {
                generators.createTrivialCube(ModBlocks.ore(host, kind));
            }
        }

        ModBlocks.speleothems().forEach(block -> speleothem(generators, block));
        crystal(generators, ModBlocks.FROST_CRYSTAL);
        ModBlocks.prismarineBuds().forEach(block -> crystal(generators, block));
        generators.createTrivialCube(ModBlocks.BUDDING_PRISMARINE);
        glowingCube(generators, ModBlocks.PRISMARINE_CRYSTAL_ORE);
        generators.createCrossBlockWithDefaultItem(ModBlocks.GLOWSHROOM, BlockModelGenerators.TintState.NOT_TINTED);
        generators.createCrossBlock(ModBlocks.ANTHILL, BlockModelGenerators.TintState.NOT_TINTED);
        vanillaTextured(generators, ModBlocks.QUICKSAND, "sand");
        vanillaTextured(generators, ModBlocks.THIN_ICE, "ice");
        chest(generators, ModBlocks.DESERT_CHEST, Blocks.CUT_SANDSTONE);
        chest(generators, ModBlocks.JUNGLE_CHEST, Blocks.JUNGLE_PLANKS);
        chest(generators, ModBlocks.FROST_CHEST, ModBlocks.PERMAFROST_BRICKS);
        chest(generators, ModBlocks.PRISMARINE_CHEST, Blocks.PRISMARINE_BRICKS);
        chest(generators, ModBlocks.SPIDER_CHEST, Blocks.OAK_PLANKS);
    }

    private static void crystal(BlockModelGenerators generators, Block block) {
        ResourceLocation model =
                ModelTemplates.CROSS.create(block, TextureMapping.cross(block), generators.modelOutput);
        generators.blockStateOutput.accept(
                MultiVariantGenerator.multiVariant(block, Variant.variant().with(VariantProperties.MODEL, model))
                        .with(generators.createColumnWithFacing()));
        generators.createSimpleFlatItemModel(block);
    }

    private static void glowingCube(BlockModelGenerators generators, Block block) {
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", TextureMapping.getBlockTexture(block).toString());
        textures.addProperty("base", TextureMapping.getBlockTexture(block).toString());
        textures.addProperty(
                "glow", TextureMapping.getBlockTexture(block, "_emissive").toString());
        JsonArray elements = new JsonArray();
        elements.add(cube("#base"));
        // drawn at full brightness like emission map in unity's shader graph
        JsonObject glow = cube("#glow");
        glow.addProperty("shade", false);
        JsonObject lighting = new JsonObject();
        lighting.addProperty("block_light", 15);
        lighting.addProperty("sky_light", 15);
        lighting.addProperty("ambient_occlusion", false);
        glow.add("forge_data", lighting);
        elements.add(glow);
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");
        model.add("textures", textures);
        model.add("elements", elements);
        ResourceLocation location = ModelLocationUtils.getModelLocation(block);
        generators.modelOutput.accept(location, () -> model);
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, location));
    }

    private static JsonObject cube(String texture) {
        JsonObject faces = new JsonObject();
        for (Direction direction : Direction.values()) {
            JsonObject face = new JsonObject();
            face.addProperty("texture", texture);
            face.addProperty("cullface", direction.getSerializedName());
            faces.add(direction.getSerializedName(), face);
        }
        JsonObject element = new JsonObject();
        element.add("from", corner(0));
        element.add("to", corner(16));
        element.add("faces", faces);
        return element;
    }

    private static JsonArray corner(int value) {
        JsonArray corner = new JsonArray();
        for (int i = 0; i < 3; i++) corner.add(value);
        return corner;
    }

    // particle only like the vanilla chest
    private static void chest(BlockModelGenerators generators, Block chest, Block particleBlock) {
        TextureMapping particle = TextureMapping.particle(particleBlock);
        ResourceLocation model = ModelTemplates.PARTICLE_ONLY.create(chest, particle, generators.modelOutput);
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(chest, model));
        CHEST_ITEM.create(ModelLocationUtils.getModelLocation(chest.asItem()), particle, generators.modelOutput);
        generators.skipAutoItemBlock(chest);
    }

    private static void vanillaTextured(BlockModelGenerators generators, Block block, String texture) {
        ResourceLocation model = ModelTemplates.CUBE_ALL.create(
                block,
                TextureMapping.cube(ResourceLocation.withDefaultNamespace("block/" + texture)),
                generators.modelOutput);
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, model));
    }

    private static void speleothem(BlockModelGenerators generators, SpeleothemBlock block) {
        PropertyDispatch dispatch = PropertyDispatch.properties(
                        SpeleothemBlock.TIP_DIRECTION, SpeleothemBlock.THICKNESS)
                .generate((tip, thickness) -> {
                    String suffix = "_" + tip.getSerializedName() + "_" + thickness.getSerializedName();
                    ResourceLocation model = SPELEOTHEM.createWithSuffix(
                            block,
                            suffix,
                            TextureMapping.cross(TextureMapping.getBlockTexture(block, suffix)),
                            generators.modelOutput);
                    return Variant.variant().with(VariantProperties.MODEL, model);
                });
        generators.blockStateOutput.accept(
                MultiVariantGenerator.multiVariant(block).with(dispatch));
    }

    private void generateItemModels(ItemModelGenerators generators) {
        ModBlocks.speleothems().forEach(block -> generators.generateFlatItem(block.asItem(), ModelTemplates.FLAT_ITEM));
        generators.generateFlatItem(ModBlocks.QUICKSAND_BUCKET, ModelTemplates.FLAT_ITEM);
        ModelTemplate spawnEgg = new ModelTemplate(
                Optional.of(ResourceLocation.withDefaultNamespace("item/template_spawn_egg")), Optional.empty());
        ModEntities.SPAWN_EGGS.forEach(egg -> generators.generateFlatItem(egg, spawnEgg));
    }
}
