package com.rivesuvacrispa.rivesundergroundbiomes.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.loot.LootTable;

public class JungleSlime extends Slime {
    // like thorns 3
    private static final float THORNS_CHANCE = 0.45F;

    public JungleSlime(EntityType<? extends JungleSlime> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt
                && source.getDirectEntity() instanceof LivingEntity attacker
                && !source.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS)
                && random.nextFloat() < THORNS_CHANCE) {
            attacker.hurt(damageSources().thorns(this), 1 + random.nextInt(4));
        }
        return hurt;
    }

    // the vanilla slime loot table checks the size itself so it works for any Slime subclass
    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        return EntityType.SLIME.getDefaultLootTable();
    }

    public static boolean checkJungleSlimeSpawnRules(
            EntityType<JungleSlime> type,
            ServerLevelAccessor level,
            MobSpawnType reason,
            BlockPos pos,
            RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && Monster.isDarkEnoughToSpawn(level, pos, random)
                && checkMobSpawnRules(type, level, reason, pos, random);
    }
}
