package com.rivesuvacrispa.rivesundergroundbiomes;

import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.AncientRuinFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.AntBurrowFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.AttachedBlockFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.BeeNestFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.BuriedRelicFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.DungeonFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.FloodProcessor;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.GiantHiveFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.HangingCoralFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.IceBubbleFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.JungleShaftFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.MossCoatFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.NoiseNetFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.PrismarineGrottoFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.ReefCarpetFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.ReefGeodeFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.ReefShrineFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.ReefTempleFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.RibCageFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.RockFormationFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.RootTangleFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.RuinProcessor;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.SpeleothemFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.SpiderNestFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.SunkenSubmarineFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.SupportedBlobFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.UnderwaterGardenFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.VineCurtainFeature;
import com.rivesuvacrispa.rivesundergroundbiomes.world.feature.WaterCoatFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraftforge.registries.RegisterEvent;

public final class ModFeatures {
    public static SpeleothemFeature SPELEOTHEM;
    public static AttachedBlockFeature ATTACHED_BLOCK;
    public static RootTangleFeature ROOT_TANGLE;
    public static BeeNestFeature BEE_NEST;
    public static GiantHiveFeature GIANT_HIVE;
    public static SpiderNestFeature SPIDER_NEST;
    public static RibCageFeature RIB_CAGE;
    public static BuriedRelicFeature BURIED_RELIC;
    public static NoiseNetFeature NOISE_NET;
    public static MossCoatFeature MOSS_COAT;
    public static VineCurtainFeature VINE_CURTAIN;
    public static UnderwaterGardenFeature UNDERWATER_GARDEN;
    public static DungeonFeature DUNGEON;
    public static JungleShaftFeature JUNGLE_SHAFT;
    public static PrismarineGrottoFeature PRISMARINE_GROTTO;
    public static IceBubbleFeature ICE_BUBBLE;
    public static AntBurrowFeature ANT_BURROW;
    public static SupportedBlobFeature SUPPORTED_BLOB;
    public static WaterCoatFeature WATER_COAT;
    public static HangingCoralFeature HANGING_CORAL;
    public static RockFormationFeature ROCK_FORMATION;
    public static ReefCarpetFeature REEF_CARPET;
    public static ReefShrineFeature REEF_SHRINE;
    public static SunkenSubmarineFeature SUNKEN_SUBMARINE;
    public static ReefTempleFeature REEF_TEMPLE;
    public static AncientRuinFeature ANCIENT_RUIN;
    public static ReefGeodeFeature REEF_GEODE;

    public static StructureProcessorType<FloodProcessor> FLOOD_PROCESSOR;
    public static StructureProcessorType<RuinProcessor> RUIN_PROCESSOR;

    public static void registerFeatures(RegisterEvent.RegisterHelper<Feature<?>> helper) {
        SPELEOTHEM = register(helper, "speleothem", new SpeleothemFeature());
        ATTACHED_BLOCK = register(helper, "attached_block", new AttachedBlockFeature());
        ROOT_TANGLE = register(helper, "root_tangle", new RootTangleFeature());
        BEE_NEST = register(helper, "bee_nest", new BeeNestFeature());
        GIANT_HIVE = register(helper, "giant_hive", new GiantHiveFeature());
        SPIDER_NEST = register(helper, "spider_nest", new SpiderNestFeature());
        RIB_CAGE = register(helper, "rib_cage", new RibCageFeature());
        BURIED_RELIC = register(helper, "buried_relic", new BuriedRelicFeature());
        NOISE_NET = register(helper, "noise_net", new NoiseNetFeature());
        MOSS_COAT = register(helper, "moss_coat", new MossCoatFeature());
        VINE_CURTAIN = register(helper, "vine_curtain", new VineCurtainFeature());
        UNDERWATER_GARDEN = register(helper, "underwater_garden", new UnderwaterGardenFeature());
        DUNGEON = register(helper, "dungeon", new DungeonFeature());
        JUNGLE_SHAFT = register(helper, "jungle_shaft", new JungleShaftFeature());
        PRISMARINE_GROTTO = register(helper, "prismarine_grotto", new PrismarineGrottoFeature());
        ICE_BUBBLE = register(helper, "ice_bubble", new IceBubbleFeature());
        ANT_BURROW = register(helper, "ant_burrow", new AntBurrowFeature());
        SUPPORTED_BLOB = register(helper, "supported_blob", new SupportedBlobFeature());
        WATER_COAT = register(helper, "water_coat", new WaterCoatFeature());
        HANGING_CORAL = register(helper, "hanging_coral", new HangingCoralFeature());
        ROCK_FORMATION = register(helper, "rock_formation", new RockFormationFeature());
        REEF_CARPET = register(helper, "reef_carpet", new ReefCarpetFeature());
        REEF_SHRINE = register(helper, "reef_shrine", new ReefShrineFeature());
        SUNKEN_SUBMARINE = register(helper, "sunken_submarine", new SunkenSubmarineFeature());
        REEF_TEMPLE = register(helper, "reef_temple", new ReefTempleFeature());
        ANCIENT_RUIN = register(helper, "ancient_ruin", new AncientRuinFeature());
        REEF_GEODE = register(helper, "reef_geode", new ReefGeodeFeature());
    }

    public static void registerProcessors(RegisterEvent.RegisterHelper<StructureProcessorType<?>> helper) {
        FLOOD_PROCESSOR = () -> FloodProcessor.CODEC;
        RUIN_PROCESSOR = () -> RuinProcessor.CODEC;
        helper.register(RivesUndergroundBiomes.id("flood"), FLOOD_PROCESSOR);
        helper.register(RivesUndergroundBiomes.id("ruin"), RUIN_PROCESSOR);
    }

    private static <C extends FeatureConfiguration, F extends Feature<C>> F register(
            RegisterEvent.RegisterHelper<Feature<?>> helper, String name, F feature) {
        helper.register(RivesUndergroundBiomes.id(name), feature);
        return feature;
    }

    private ModFeatures() {}
}
