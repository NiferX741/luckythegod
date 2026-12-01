package fr.niferx.lucky.item;

import fr.niferx.lucky.LuckyProgress;
import fr.niferx.lucky.entity.LuckyCompanionEntity;
import fr.niferx.lucky.entity.LuckyEntity;
import fr.niferx.lucky.registry.ModEntities;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

public class LuckyWhistleItem extends Item {
    private static final String COMPANION_KEY = LuckyCompanionEntity.COMPANION_KEY;

    public LuckyWhistleItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return ActionResult.success(stack);
        }
        if (!(level instanceof ServerWorld) || !(player instanceof ServerPlayerEntity)) {
            return ActionResult.fail(stack);
        }
        ServerWorld server = (ServerWorld) level;
        ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;

        boolean defeated = LuckyProgress.hasDefeated(serverPlayer);
        if (defeated && player.isShiftKeyDown()) {
            return summonBoss(server, serverPlayer, stack, false);
        }
        if (defeated) {
            return callCompanion(server, serverPlayer, stack);
        }
        return summonBoss(server, serverPlayer, stack, true);
    }

    private ActionResult<ItemStack> summonBoss(ServerWorld level, ServerPlayerEntity player, ItemStack stack, boolean consume) {
        if (level.getLevelData().getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) {
            tell(player, "item.lucky.whistle.peaceful");
            return ActionResult.fail(stack);
        }
        if (!level.getEntitiesOfClass(LuckyEntity.class, player.getBoundingBox().inflate(64.0D)).isEmpty()) {
            tell(player, "item.lucky.whistle.already");
            player.getCooldowns().addCooldown(this, 20);
            return ActionResult.fail(stack);
        }

        double[] spot = placeNear(level, player);
        BlockPos pos = new BlockPos(spot[0], spot[1], spot[2]);
        LuckyEntity lucky = ModEntities.LUCKY.get().create(level);
        if (lucky == null) {
            return ActionResult.fail(stack);
        }
        lucky.moveTo(spot[0], spot[1], spot[2], player.yRot + 180.0F, 0.0F);
        lucky.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), SpawnReason.MOB_SUMMONED, null, null);
        level.addFreshEntity(lucky);
        lucky.setTarget(player);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.NOTE_BLOCK_FLUTE, SoundCategory.PLAYERS, 1.0F, 1.7F);
        lucky.playSound(SoundEvents.WOLF_AMBIENT, 1.4F, 1.35F);

        if (consume && !player.abilities.instabuild) {
            stack.shrink(1);
        }
        player.getCooldowns().addCooldown(this, 40);
        tell(player, consume ? "item.lucky.whistle.summon" : "item.lucky.whistle.rematch");
        return ActionResult.consume(stack);
    }

    private ActionResult<ItemStack> callCompanion(ServerWorld level, ServerPlayerEntity player, ItemStack stack) {
        LuckyCompanionEntity existing = findCompanion(level, player);
        if (existing != null) {
            recall(level, player, existing);
        } else {
            LuckyCompanionEntity dog = summonCompanion(level, player);
            if (dog == null) {
                return ActionResult.fail(stack);
            }
            remember(player, dog);
            level.sendParticles(ParticleTypes.HEART, dog.getX(), dog.getY() + 0.7D, dog.getZ(),
                    7, 0.35D, 0.3D, 0.35D, 0.0D);
            tell(player, "item.lucky.whistle.companion");
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.NOTE_BLOCK_FLUTE, SoundCategory.PLAYERS, 1.0F, 1.85F);
        player.getCooldowns().addCooldown(this, 20);
        return ActionResult.consume(stack);
    }

    @Nullable
    private static LuckyCompanionEntity findCompanion(ServerWorld level, ServerPlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        if (!data.hasUUID(COMPANION_KEY)) {
            return null;
        }
        UUID id = data.getUUID(COMPANION_KEY);
        for (ServerWorld world : level.getServer().getAllLevels()) {
            Entity entity = world.getEntity(id);
            if (entity instanceof LuckyCompanionEntity && entity.isAlive()
                    && ((LuckyCompanionEntity) entity).isOwnedBy(player)) {
                return (LuckyCompanionEntity) entity;
            }
        }
        return null;
    }

    private static void remember(ServerPlayerEntity player, LuckyCompanionEntity dog) {
        player.getPersistentData().putUUID(COMPANION_KEY, dog.getUUID());
    }

    private static void recall(ServerWorld level, ServerPlayerEntity player, LuckyCompanionEntity dog) {
        boolean here = dog.level == level && dog.distanceToSqr(player) < 8.0D * 8.0D;
        if (dog.level != level) {
            float health = dog.getHealth();
            dog.remove();
            LuckyCompanionEntity fresh = summonCompanion(level, player);
            if (fresh != null) {
                fresh.setHealth(Math.min(fresh.getMaxHealth(), Math.max(health, 8.0F)));
                remember(player, fresh);
                level.sendParticles(ParticleTypes.HEART, fresh.getX(), fresh.getY() + 0.7D, fresh.getZ(),
                        6, 0.3D, 0.25D, 0.3D, 0.0D);
            }
            tell(player, "item.lucky.whistle.recall");
            return;
        }
        dog.setOrderedToSit(false);
        dog.setTarget(null);
        if (!here) {
            double[] spot = placeNear(level, player);
            dog.teleportTo(spot[0], spot[1], spot[2]);
            dog.moveTo(spot[0], spot[1], spot[2], player.yRot + 180.0F, 0.0F);
            dog.setDeltaMovement(Vector3d.ZERO);
            dog.fallDistance = 0.0F;
            dog.getNavigation().stop();
            level.sendParticles(ParticleTypes.HEART, spot[0], spot[1] + 0.7D, spot[2], 5, 0.3D, 0.25D, 0.3D, 0.0D);
            tell(player, "item.lucky.whistle.recall");
        } else {
            tell(player, "item.lucky.whistle.here");
        }
    }

    @Nullable
    private static LuckyCompanionEntity summonCompanion(ServerWorld level, ServerPlayerEntity player) {
        double[] spot = placeNear(level, player);
        BlockPos pos = new BlockPos(spot[0], spot[1], spot[2]);
        LuckyCompanionEntity dog = ModEntities.LUCKY_COMPANION.get().create(level);
        if (dog == null) {
            return null;
        }
        dog.moveTo(spot[0], spot[1], spot[2], player.yRot + 180.0F, 0.0F);
        dog.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), SpawnReason.MOB_SUMMONED, null, null);
        dog.tame(player);
        level.addFreshEntity(dog);
        dog.playSound(SoundEvents.WOLF_AMBIENT, 1.1F, 1.5F);
        return dog;
    }

    private static double[] placeNear(World level, PlayerEntity player) {
        Vector3d look = player.getLookAngle();
        double x = player.getX() + look.x * 2.2D;
        double y = player.getY();
        double z = player.getZ() + look.z * 2.2D;
        BlockPos pos = new BlockPos(x, y, z);
        if (level.getBlockState(pos).getMaterial().blocksMotion()
                || level.getBlockState(pos.above()).getMaterial().blocksMotion()) {
            return new double[]{player.getX(), player.getY(), player.getZ()};
        }
        return new double[]{x, y, z};
    }

    private static void tell(PlayerEntity player, String key) {
        player.displayClientMessage(new TranslationTextComponent(key), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> tooltip, ITooltipFlag flag) {
        tooltip.add(new TranslationTextComponent("item.lucky.whistle.tooltip").withStyle(TextFormatting.GRAY));
        tooltip.add(new TranslationTextComponent("item.lucky.whistle.tooltip.companion").withStyle(TextFormatting.GRAY));
    }
}
