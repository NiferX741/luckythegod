package fr.niferx.lucky.entity;

import fr.niferx.lucky.LuckySounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.UUID;

public class LuckyPupEntity extends Monster {
    /** Ticks left. Negative means this pup stays until killed. */
    private int life = -1;
    @Nullable
    private UUID ownerId;

    public LuckyPupEntity(EntityType<? extends LuckyPupEntity> type, Level level) {
        super(type, level);
        this.xpReward = 3;
        this.setPersistenceRequired();
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        if (reason == EntitySpawnReason.SPAWNER) {
            return level.getDifficulty() != Difficulty.PEACEFUL;
        }
        return super.checkSpawnRules(level, reason);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.35D, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.1D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(LuckyEntity.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public void summonedBy(LuckyEntity lucky, int lifeTicks) {
        this.ownerId = lucky.getUUID();
        this.life = lifeTicks;
        this.setPersistenceRequired();
    }

    @Nullable
    public UUID getOwnerId() {
        return this.ownerId;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        if (this.life > 0) {
            this.life--;
            if (this.life == 0) {
                this.poof();
                return;
            }
        }
        if (this.ownerId != null && this.tickCount % 20 == 0 && this.level() instanceof ServerLevel server) {
            Entity owner = server.getEntity(this.ownerId);
            if (owner == null || !owner.isAlive()) {
                this.poof();
                return;
            }
            if (owner instanceof Mob mob && mob.getTarget() != null) {
                this.setTarget(mob.getTarget());
            }
            if (this.distanceToSqr(owner) > 24.0D * 24.0D) {
                this.teleportTo(owner.getX(), owner.getY(), owner.getZ());
            }
        }
    }

    public void poof() {
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3D, this.getZ(),
                    8, 0.2D, 0.2D, 0.2D, 0.02D);
        }
        this.playSound(SoundEvents.WOOL_BREAK, 0.5F, 1.6F);
        this.discard();
    }

    @Override
    public void checkDespawn() {
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return LuckySounds.ambient();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return LuckySounds.hurt();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return LuckySounds.death();
    }

    @Override
    public float getVoicePitch() {
        return 1.7F;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Life", this.life);
        if (this.ownerId != null) {
            output.store("Owner", UUIDUtil.CODEC, this.ownerId);
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.life = input.getIntOr("Life", -1);
        this.ownerId = input.read("Owner", UUIDUtil.CODEC).orElse(null);
    }

}
