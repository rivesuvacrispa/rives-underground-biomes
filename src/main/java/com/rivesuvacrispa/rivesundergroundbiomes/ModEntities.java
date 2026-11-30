package com.rivesuvacrispa.rivesundergroundbiomes;

import com.rivesuvacrispa.rivesundergroundbiomes.entity.Ant;
import com.rivesuvacrispa.rivesundergroundbiomes.entity.Frozen;
import com.rivesuvacrispa.rivesundergroundbiomes.entity.JungleSlime;
import com.rivesuvacrispa.rivesundergroundbiomes.entity.JungleSpider;
import com.rivesuvacrispa.rivesundergroundbiomes.entity.MummySkeleton;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;

public final class ModEntities {
    public static final List<SpawnEggItem> SPAWN_EGGS = new ArrayList<>();

    public static EntityType<Ant> ANT;
    public static EntityType<MummySkeleton> MUMMY_SKELETON;
    public static EntityType<Frozen> FROZEN;
    public static EntityType<JungleSlime> JUNGLE_SLIME;
    public static EntityType<JungleSpider> JUNGLE_SPIDER;

    public static void init() {
        // ants only come out of anthills so no spawn restriction
        ANT = register(
                "ant",
                FabricEntityType.Builder.createMob(
                                Ant::new,
                                MobCategory.MONSTER,
                                mob -> mob.defaultAttributes(Silverfish::createAttributes))
                        .sized(0.4F, 0.3F)
                        .eyeHeight(0.13F)
                        .passengerAttachments(0.2375F)
                        .clientTrackingRange(8)
                        .build(),
                0x4A2414,
                0xB0562E);
        MUMMY_SKELETON = register(
                "mummy_skeleton",
                FabricEntityType.Builder.createMob(
                                MummySkeleton::new,
                                MobCategory.MONSTER,
                                mob -> mob.defaultAttributes(AbstractSkeleton::createAttributes)
                                        .spawnRestriction(
                                                SpawnPlacementTypes.ON_GROUND,
                                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                                Monster::checkMonsterSpawnRules))
                        .sized(0.6F, 1.99F)
                        .eyeHeight(1.74F)
                        .ridingOffset(-0.7F)
                        .clientTrackingRange(8)
                        .build(),
                0xD9C9A0,
                0x6B5636);
        FROZEN = register(
                "frozen",
                FabricEntityType.Builder.createMob(
                                Frozen::new,
                                MobCategory.MONSTER,
                                mob -> mob.defaultAttributes(() -> Zombie.createAttributes()
                                                .add(Attributes.MAX_HEALTH, 24.0)
                                                .add(Attributes.MOVEMENT_SPEED, 0.21))
                                        .spawnRestriction(
                                                SpawnPlacementTypes.ON_GROUND,
                                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                                Monster::checkMonsterSpawnRules))
                        .sized(0.6F, 1.95F)
                        .eyeHeight(1.74F)
                        .passengerAttachments(2.0125F)
                        .ridingOffset(-0.7F)
                        .clientTrackingRange(8)
                        .build(),
                0x8CC4DE,
                0x2E5A73);
        JUNGLE_SLIME = register(
                "jungle_slime",
                FabricEntityType.Builder.createMob(
                                JungleSlime::new,
                                MobCategory.MONSTER,
                                mob -> mob.defaultAttributes(Monster::createMonsterAttributes)
                                        .spawnRestriction(
                                                SpawnPlacementTypes.ON_GROUND,
                                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                                JungleSlime::checkJungleSlimeSpawnRules))
                        .sized(0.52F, 0.52F)
                        .eyeHeight(0.325F)
                        .spawnDimensionsScale(4.0F)
                        .clientTrackingRange(10)
                        .build(),
                0x4F8A2C,
                0x8C6B2E);
        JUNGLE_SPIDER = register(
                "jungle_spider",
                FabricEntityType.Builder.createMob(
                                JungleSpider::new,
                                MobCategory.MONSTER,
                                mob -> mob.defaultAttributes(Spider::createAttributes)
                                        .spawnRestriction(
                                                SpawnPlacementTypes.ON_GROUND,
                                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                                Monster::checkMonsterSpawnRules))
                        .sized(1.4F, 0.9F)
                        .eyeHeight(0.65F)
                        .passengerAttachments(0.765F)
                        .clientTrackingRange(8)
                        .build(),
                0x2F3D1C,
                0x8BBF3A);
    }

    private static <T extends Mob> EntityType<T> register(String name, EntityType<T> type, int eggColor, int eggSpots) {
        Registry.register(BuiltInRegistries.ENTITY_TYPE, RivesUndergroundBiomes.id(name), type);
        SpawnEggItem egg = Registry.register(
                BuiltInRegistries.ITEM,
                RivesUndergroundBiomes.id(name + "_spawn_egg"),
                new SpawnEggItem(type, eggColor, eggSpots, new Item.Properties()));
        SPAWN_EGGS.add(egg);
        ModBlocks.ALL_ITEMS.add(egg);
        return type;
    }

    private ModEntities() {}
}
