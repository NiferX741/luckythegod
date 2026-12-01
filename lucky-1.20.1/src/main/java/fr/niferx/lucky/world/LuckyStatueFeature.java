package fr.niferx.lucky.world;

import com.mojang.serialization.Codec;
import fr.niferx.lucky.LuckyMod;
import fr.niferx.lucky.registry.ModEntities;
import fr.niferx.lucky.world.LuckyStatuePlan.Kind;
import fr.niferx.lucky.world.LuckyStatuePlan.Voxel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.core.Direction;

public class LuckyStatueFeature extends Feature<NoneFeatureConfiguration> {
    /** One statue per disk of dry land with a radius of 50,000 blocks. A chunk covers 256 blocks. */
    private static final double SPAWN_CHANCE = 256.0 / (Math.PI * 50_000.0 * 50_000.0);
    private static final ResourceLocation LOOT =
            ResourceLocation.fromNamespaceAndPath(LuckyMod.MOD_ID, "chests/lucky_statue");

    public LuckyStatueFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        if (!level.getFluidState(origin).isEmpty()) {
            return false;
        }
        BlockPos ground = origin.below();
        BlockState below = level.getBlockState(ground);
        if (below.isAir() || !below.getFluidState().isEmpty() || !below.isFaceSturdy(level, ground, Direction.UP)) {
            return false;
        }
        if (ground.getY() < level.getMinBuildHeight() + 2 || ground.getY() + 32 >= level.getMaxBuildHeight()) {
            return false;
        }
        RandomSource random = context.random();
        if (random.nextDouble() >= SPAWN_CHANCE) {
            return false;
        }
        clearFoliage(level, ground);
        for (Voxel voxel : LuckyStatuePlan.voxels()) {
            BlockPos pos = ground.offset(voxel.x, voxel.y, voxel.z);
            level.setBlock(pos, stateFor(voxel.kind), 2);
            if (voxel.kind == Kind.CHEST) {
                BlockEntity entity = level.getBlockEntity(pos);
                if (entity instanceof RandomizableContainerBlockEntity chest) {
                    chest.setLootTable(LOOT, random.nextLong());
                }
            } else if (voxel.kind == Kind.SPAWNER) {
                BlockEntity entity = level.getBlockEntity(pos);
                if (entity instanceof SpawnerBlockEntity spawner) {
                    spawner.setEntityId(ModEntities.LUCKY_PUP.get(), random);
                }
            }
        }
        return true;
    }

    private static BlockState stateFor(Kind kind) {
        switch (kind) {
            case PINK:
                return Blocks.PINK_WOOL.defaultBlockState();
            case BLACK:
                return Blocks.BLACK_WOOL.defaultBlockState();
            case RED:
                return Blocks.RED_WOOL.defaultBlockState();
            case YELLOW:
                return Blocks.YELLOW_WOOL.defaultBlockState();
            case STONE:
                return Blocks.STONE_BRICKS.defaultBlockState();
            case CHEST:
                return Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
            case SPAWNER:
                return Blocks.SPAWNER.defaultBlockState();
            case WHITE:
            default:
                return Blocks.WHITE_WOOL.defaultBlockState();
        }
    }

    private static void clearFoliage(WorldGenLevel level, BlockPos ground) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = -14; x <= 14; x++) {
            for (int y = 2; y <= 30; y++) {
                for (int z = -15; z <= 15; z++) {
                    cursor.setWithOffset(ground, x, y, z);
                    BlockState state = level.getBlockState(cursor);
                    if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.is(BlockTags.SAPLINGS)
                            || state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)
                            || state.is(Blocks.LARGE_FERN) || state.is(Blocks.SNOW) || state.is(Blocks.VINE)
                            || state.is(Blocks.DEAD_BUSH)) {
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
    }
}
