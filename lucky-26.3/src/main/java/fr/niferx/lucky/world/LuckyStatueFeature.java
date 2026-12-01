package fr.niferx.lucky.world;

import com.mojang.serialization.MapCodec;
import fr.niferx.lucky.LuckyMod;
import fr.niferx.lucky.registry.ModEntities;
import fr.niferx.lucky.world.LuckyStatuePlan.Kind;
import fr.niferx.lucky.world.LuckyStatuePlan.Voxel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Giant wool Lucky, placed as a worldgen feature. The shape lives in {@link LuckyStatuePlan}.
 */
public final class LuckyStatueFeature implements Feature {
    public static final MapCodec<LuckyStatueFeature> CODEC = MapCodec.unit(LuckyStatueFeature::new);
    /** One statue per disk of dry land with a radius of 50,000 blocks. A chunk covers 256 blocks. */
    private static final double SPAWN_CHANCE = 256.0 / (Math.PI * 50_000.0 * 50_000.0);
    private static final ResourceKey<LootTable> LOOT = ResourceKey.create(
            Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(LuckyMod.MOD_ID, "chests/lucky_statue"));

    @Override
    public MapCodec<LuckyStatueFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        if (!level.getFluidState(origin).isEmpty()) {
            return false;
        }
        BlockPos ground = origin.below();
        BlockState below = level.getBlockState(ground);
        if (below.isAir() || !below.getFluidState().isEmpty() || !below.isFaceSturdy(level, ground, Direction.UP)) {
            return false;
        }
        if (ground.getY() < level.getMinY() + 2 || ground.getY() + 32 >= level.getMaxY()) {
            return false;
        }
        if (random.nextDouble() >= SPAWN_CHANCE) {
            return false;
        }
        clearFoliage(level, ground);
        for (Voxel voxel : LuckyStatuePlan.voxels()) {
            BlockPos pos = ground.offset(voxel.x, voxel.y, voxel.z);
            level.setBlock(pos, stateFor(voxel.kind), 2);
            if (voxel.kind == Kind.CHEST) {
                RandomizableContainer.setBlockEntityLootTable(level, random, pos, LOOT);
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
                return Blocks.WOOL.pink().defaultBlockState();
            case BLACK:
                return Blocks.WOOL.black().defaultBlockState();
            case RED:
                return Blocks.WOOL.red().defaultBlockState();
            case YELLOW:
                return Blocks.WOOL.yellow().defaultBlockState();
            case STONE:
                return Blocks.STONE_BRICKS.defaultBlockState();
            case CHEST:
                return Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
            case SPAWNER:
                return Blocks.SPAWNER.defaultBlockState();
            case WHITE:
            default:
                return Blocks.WOOL.white().defaultBlockState();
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
                            || state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)
                            || state.is(Blocks.LARGE_FERN) || state.is(Blocks.SNOW) || state.is(Blocks.VINE)
                            || state.is(Blocks.DEAD_BUSH)) {
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
    }
}
