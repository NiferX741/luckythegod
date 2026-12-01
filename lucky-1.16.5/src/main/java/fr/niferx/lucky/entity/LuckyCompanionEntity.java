package fr.niferx.lucky.entity;

import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.OwnerHurtByTargetGoal;
import net.minecraft.entity.ai.goal.OwnerHurtTargetGoal;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.monster.GhastEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.fml.network.NetworkHooks;

import javax.annotation.Nullable;

/**
 * The same spitz, after the fight. He follows, sits, and bites whatever is rude to his person.
 */
public class LuckyCompanionEntity extends TameableEntity {
    public static final String COMPANION_KEY = "LuckyCompanion";

    private static final DataParameter<Boolean> DATA_BARKING =
            EntityDataManager.defineId(LuckyCompanionEntity.class, DataSerializers.BOOLEAN);

    private int barkCooldown = 30;
    private int barkAnim;

    @SuppressWarnings("deprecation")
    public LuckyCompanionEntity(EntityType<? extends LuckyCompanionEntity> type, World level) {
        super(type, level);
        this.xpReward = 0;
        this.setPersistenceRequired();
        this.maxUpStep = 1.05F;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return TameableEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_BARKING, false);
    }

    public boolean isBarking() {
        return this.entityData.get(DATA_BARKING);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, new SitGoal(this));
        this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.42F));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.25D, true));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.2D, 7.0F, 2.0F, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomWalkingGoal(this, 0.9D));
        this.goalSelector.addGoal(7, new LookAtGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                LuckyCompanionEntity::isHuntTarget));
    }

    private static boolean isHuntTarget(LivingEntity living) {
        if (!(living instanceof IMob) || !living.isAlive() || living.isSpectator()) {
            return false;
        }
        if (living instanceof CreeperEntity || living instanceof GhastEntity || living instanceof LuckyCompanionEntity) {
            return false;
        }
        return !(living instanceof TameableEntity && ((TameableEntity) living).isTame());
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        if (target == owner || this.isOwnedBy(target)) {
            return false;
        }
        if (target instanceof CreeperEntity || target instanceof GhastEntity || target instanceof LuckyCompanionEntity) {
            return false;
        }
        if (target instanceof TameableEntity && ((TameableEntity) target).isTame()
                && ((TameableEntity) target).getOwner() == owner) {
            return false;
        }
        if (target instanceof PlayerEntity && owner instanceof PlayerEntity
                && !((PlayerEntity) owner).canHarmPlayer((PlayerEntity) target)) {
            return false;
        }
        return true;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (this.isOwnedBy(target)) {
            return false;
        }
        return super.canAttack(target) && this.wantsToAttack(target, this.getOwner() == null ? this : this.getOwner());
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level.isClientSide) {
            if (this.isBarking() && this.tickCount % 2 == 0) {
                this.level.addParticle(ParticleTypes.CLOUD,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 0.4D,
                        this.getY() + 0.5D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 0.4D,
                        0.0D, 0.02D, 0.0D);
            }
            return;
        }
        if (this.barkAnim > 0) {
            this.barkAnim--;
            if (this.barkAnim == 0) {
                this.entityData.set(DATA_BARKING, false);
            }
        }
        if (this.tickCount % 40 == 0 && this.getTarget() == null && this.getHealth() < this.getMaxHealth()) {
            this.heal(1.0F);
        }
        if (this.tickCount % 100 == 0 && this.isTame() && this.getOwner() instanceof ServerPlayerEntity) {
            ServerPlayerEntity owner = (ServerPlayerEntity) this.getOwner();
            CompoundNBT data = owner.getPersistentData();
            if (data.hasUUID(COMPANION_KEY) && !this.getUUID().equals(data.getUUID(COMPANION_KEY))) {
                this.remove();
                return;
            }
        }
        this.tickBark();
    }

    private void tickBark() {
        if (this.barkCooldown > 0) {
            this.barkCooldown--;
        }
        if (this.isOrderedToSit() || this.barkCooldown > 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.distanceToSqr(target) > 36.0D) {
            return;
        }
        this.bark(target);
        this.barkCooldown = 80;
        this.barkAnim = 12;
        this.entityData.set(DATA_BARKING, true);
    }

    private void bark(LivingEntity target) {
        this.getLookControl().setLookAt(target, 40.0F, 40.0F);
        this.playSound(SoundEvents.WOLF_AMBIENT, 1.1F, 1.55F);
        if (this.level instanceof ServerWorld) {
            ServerWorld server = (ServerWorld) this.level;
            server.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.45D, this.getZ(),
                    10, 0.4D, 0.15D, 0.4D, 0.02D);
        }
        for (LivingEntity living : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.2D), this::isFoe)) {
            living.hurt(DamageSource.mobAttack(this), 6.0F);
            living.knockback(0.55F, this.getX() - living.getX(), this.getZ() - living.getZ());
            living.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 30, 0));
        }
    }

    private boolean isFoe(LivingEntity living) {
        if (living == this || !living.isAlive() || living.isSpectator() || this.isOwnedBy(living)) {
            return false;
        }
        LivingEntity owner = this.getOwner();
        if (owner != null && !this.wantsToAttack(living, owner)) {
            return false;
        }
        return living instanceof IMob || living == this.getTarget();
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        if (this.isOwnedBy(player)) {
            if (!this.level.isClientSide) {
                this.setOrderedToSit(!this.isOrderedToSit());
                this.setTarget(null);
                this.getNavigation().stop();
                this.setDeltaMovement(Vector3d.ZERO);
            }
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void tame(PlayerEntity player) {
        super.tame(player);
        this.setPersistenceRequired();
        this.setOrderedToSit(false);
        this.setHealth(this.getMaxHealth());
    }

    @Override
    public boolean doHurtTarget(net.minecraft.entity.Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt) {
            this.playSound(SoundEvents.FOX_BITE, 0.65F, 1.4F);
        }
        return hurt;
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld level, AgeableEntity partner) {
        return null;
    }

    @Override
    public boolean canBeLeashed(PlayerEntity player) {
        return this.isOwnedBy(player);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void checkDespawn() {
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isOrderedToSit() ? null : SoundEvents.WOLF_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOLF_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOLF_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.45F;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.setPersistenceRequired();
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
