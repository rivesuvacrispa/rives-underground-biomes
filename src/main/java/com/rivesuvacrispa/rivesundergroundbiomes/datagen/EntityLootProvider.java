package com.rivesuvacrispa.rivesundergroundbiomes.datagen;

import com.rivesuvacrispa.rivesundergroundbiomes.ModEntities;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class EntityLootProvider extends SimpleFabricLootTableProvider {
    private final CompletableFuture<HolderLookup.Provider> registryLookup;

    public EntityLootProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup, LootContextParamSets.ENTITY);
        this.registryLookup = registryLookup;
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> exporter) {
        HolderLookup.Provider registries = registryLookup.join();
        exporter.accept(ModEntities.FROZEN.getDefaultLootTable(), withExtra(registries, EntityType.ZOMBIE, Items.ICE));
        exporter.accept(
                ModEntities.MUMMY_SKELETON.getDefaultLootTable(),
                withExtra(registries, EntityType.SKELETON, Items.SAND));
    }

    private static LootTable.Builder withExtra(
            HolderLookup.Provider registries, EntityType<?> vanilla, ItemLike extra) {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(vanilla.getDefaultLootTable())))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(extra)
                                .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                        registries, UniformGenerator.between(0, 1))))
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
                                registries, 0.65F, 0.1F)));
    }
}
