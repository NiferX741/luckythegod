package fr.niferx.lucky.world;

import fr.niferx.lucky.LuckyMod;
import fr.niferx.lucky.registry.ModEntities;
import fr.niferx.lucky.world.LuckyStatuePlan.Kind;
import fr.niferx.lucky.world.LuckyStatuePlan.Voxel;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.tileentity.MobSpawnerTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;

public class LuckyStatueFeature extends Feature<NoFeatureConfig> {
    /** One statue per disk of dry land with a radius of 50,000 blocks. A chunk covers 256 blocks. */
    private static final double SPAWN_CHANCE = 256.0 / (Math.PI * 50_000.0 * 50_000.0);
    private static final ResourceLocation LOOT = new ResourceLocation(LuckyMod.MOD_ID, "chests/lucky_statue");

    public LuckyStatueFeature() {
        super(NoFeatureConfig.CODEC);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random random, BlockPos origin, NoFeatureConfig config) {
        if (!world.getFluidState(origin).isEmpty()) {
            return false;
        }
        BlockPos ground = origin.below();
        BlockState below = world.getBlockState(ground);
        if (below.isAir() || !below.getFluidState().isEmpty() || !below.isFaceSturdy(world, ground, Direction.UP)) {
            return false;
        }
        if (ground.getY() < 4 || ground.getY() > 220) {
            return false;
        }
        if (random.nextDouble() >= SPAWN_CHANCE) {
            return false;
        }
        clearFoliage(world, ground);
        for (Voxel voxel : LuckyStatuePlan.voxels()) {
            BlockPos pos = ground.offset(voxel.x, voxel.y, voxel.z);
            world.setBlock(pos, stateFor(voxel.kind), 2);
            if (voxel.kind == Kind.CHEST) {
                TileEntity entity = world.getBlockEntity(pos);
                if (entity instanceof ChestTileEntity) {
                    ((ChestTileEntity) entity).setLootTable(LOOT, random.nextLong());
                }
            } else if (voxel.kind == Kind.SPAWNER) {
                TileEntity entity = world.getBlockEntity(pos);
                if (entity instanceof MobSpawnerTileEntity) {
                    ((MobSpawnerTileEntity) entity).getSpawner().setEntityId(ModEntities.LUCKY_PUP.get());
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

    private static void clearFoliage(ISeedReader world, BlockPos ground) {
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (int x = -14; x <= 14; x++) {
            for (int y = 2; y <= 30; y++) {
                for (int z = -15; z <= 15; z++) {
                    cursor.setWithOffset(ground, x, y, z);
                    BlockState state = world.getBlockState(cursor);
                    if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.is(BlockTags.SAPLINGS)
                            || state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)
                            || state.is(Blocks.LARGE_FERN) || state.is(Blocks.SNOW) || state.is(Blocks.VINE)
                            || state.is(Blocks.DEAD_BUSH)) {
                        world.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
    }
}
