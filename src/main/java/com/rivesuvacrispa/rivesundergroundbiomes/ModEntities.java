package com.rivesuvacrispa.rivesundergroundbiomes;

import com.rivesuvacrispa.rivesundergroundbiomes.entity.Ant;
import com.rivesuvacrispa.rivesundergroundbiomes.entity.Frozen;
import com.rivesuvacrispa.rivesundergroundbiomes.entity.JungleSlime;
import com.rivesuvacrispa.rivesundergroundbiomes.entity.JungleSpider;
import com.rivesuvacrispa.rivesundergroundbiomes.entity.MummySkeleton;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ModEntities {
    public static final List<SpawnEggItem> SPAWN_EGGS = new ArrayList<>();

    public static EntityType<Ant> ANT;
    public static EntityType<MummySkeleton> MUMMY_SKELETON;
    public static EntityType<Frozen> FROZEN;
    public static EntityType<JungleSlime> JUNGLE_SLIME;
    public static EntityType<JungleSpider> JUNGLE_SPIDER;

    public static void registerTypes(RegisterEvent.RegisterHelper<EntityType<?>> helper) {
        ANT = register(
                helper,
                "ant",
                EntityType.Builder.of(Ant::new, MobCategory.MONSTER)
                        .sized(0.4F, 0.3F)
                        .clientTrackingRange(8));
        MUMMY_SKELETON = register(
                helper,
                "mummy_skeleton",
                EntityType.Builder.of(MummySkeleton::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.99F)
                        .clientTrackingRange(8));
        FROZEN = register(
                helper,
                "frozen",
                EntityType.Builder.of(Frozen::new, MobCategory.MONSTER)
                        .sized(0.6F, 1.95F)
                        .clientTrackingRange(8));
        JUNGLE_SLIME = register(
                helper,
                "jungle_slime",
                EntityType.Builder.of(JungleSlime::new, MobCategory.MONSTER)
                        .sized(2.04F, 2.04F)
                        .clientTrackingRange(10));
        JUNGLE_SPIDER = register(
                helper,
                "jungle_spider",
                EntityType.Builder.of(JungleSpider::new, MobCategory.MONSTER)
                        .sized(1.4F, 0.9F)
                        .clientTrackingRange(8));
    }

    public static void registerSpawnEggs(RegisterEvent.RegisterHelper<Item> helper) {
        spawnEgg(helper, "ant", () -> ANT, 0x4A2414, 0xB0562E);
        spawnEgg(helper, "mummy_skeleton", () -> MUMMY_SKELETON, 0xD9C9A0, 0x6B5636);
        spawnEgg(helper, "frozen", () -> FROZEN, 0x8CC4DE, 0x2E5A73);
        spawnEgg(helper, "jungle_slime", () -> JUNGLE_SLIME, 0x4F8A2C, 0x8C6B2E);
        spawnEgg(helper, "jungle_spider", () -> JUNGLE_SPIDER, 0x2F3D1C, 0x8BBF3A);
    }

    public static void createAttributes(EntityAttributeCreationEvent event) {
        event.put(ANT, Silverfish.createAttributes().build());
        event.put(MUMMY_SKELETON, AbstractSkeleton.createAttributes().build());
        event.put(
                FROZEN,
                Zombie.createAttributes()
                        .add(Attributes.MAX_HEALTH, 24.0)
                        .add(Attributes.MOVEMENT_SPEED, 0.21)
                        .build());
        event.put(JUNGLE_SLIME, Monster.createMonsterAttributes().build());
        event.put(JUNGLE_SPIDER, Spider.createAttributes().build());
    }

    // ants only come out of anthills so no spawn restriction
    public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        onGround(event, MUMMY_SKELETON, Monster::checkMonsterSpawnRules);
        onGround(event, FROZEN, Monster::checkMonsterSpawnRules);
        onGround(event, JUNGLE_SLIME, JungleSlime::checkJungleSlimeSpawnRules);
        onGround(event, JUNGLE_SPIDER, Monster::checkMonsterSpawnRules);
    }

    private static <T extends Entity> void onGround(
            SpawnPlacementRegisterEvent event, EntityType<T> type, SpawnPlacements.SpawnPredicate<T> predicate) {
        event.register(
                type,
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                predicate,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static <T extends Mob> EntityType<T> register(
            RegisterEvent.RegisterHelper<EntityType<?>> helper, String name, EntityType.Builder<T> builder) {
        EntityType<T> type = builder.build(RivesUndergroundBiomes.id(name).toString());
        helper.register(RivesUndergroundBiomes.id(name), type);
        return type;
    }

    // egg references unregistered entity type if it goes before its entity
    private static void spawnEgg(
            RegisterEvent.RegisterHelper<Item> helper,
            String name,
            Supplier<EntityType<? extends Mob>> type,
            int eggColor,
            int eggSpots) {
        SpawnEggItem egg = new ForgeSpawnEggItem(type, eggColor, eggSpots, new Item.Properties());
        helper.register(RivesUndergroundBiomes.id(name + "_spawn_egg"), egg);
        SPAWN_EGGS.add(egg);
        ModBlocks.ALL_ITEMS.add(egg);
    }

    private ModEntities() {}
}
