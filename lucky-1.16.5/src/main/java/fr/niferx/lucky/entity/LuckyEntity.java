package fr.niferx.lucky.entity;

import fr.niferx.lucky.LuckyProgress;
import fr.niferx.lucky.config.LuckyConfig;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.nbt.INBT;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BossInfo;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.fml.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class LuckyEntity extends MonsterEntity {
    public static final int MODE_IDLE = 0;
    public static final int MODE_BARK = 1;
    public static final int MODE_LUNGE = 2;
    public static final int MODE_SPIN = 3;
    public static final int MODE_ZOOMIES = 4;
    public static final int MODE_THROW = 5;
    public static final int MODE_LIGHTNING = 6;

    private static final DataParameter<Integer> DATA_MODE =
            EntityDataManager.defineId(LuckyEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DATA_PHASE =
            EntityDataManager.defineId(LuckyEntity.class, DataSerializers.INT);

    private static final ITextComponent NAME = new TranslationTextComponent("entity.lucky.lucky");
    private static final ITextComponent NAME_ENRAGED = new TranslationTextComponent("entity.lucky.lucky.enraged");
    private static final ITextComponent NAME_ZOOMIES = new TranslationTextComponent("entity.lucky.lucky.zoomies");

    private final ServerBossInfo bossEvent =
            new ServerBossInfo(NAME, BossInfo.Color.WHITE, BossInfo.Overlay.PROGRESS);

    private int attackTicks;
    private int cooldown = 30;
    private boolean barkReleased;
    private boolean lungeHit;
    private boolean strikeReleased;
    private boolean secondStrike;
    private double strikeX;
    private double strikeY;
    private double strikeZ;
    private double strike2X;
    private double strike2Z;
    private int blinkCooldown;
    private int blinkUrge = 25;
    private int lightningTimer = 20;
    private boolean enraged;
    private boolean finalPhase;
    private final Set<UUID> fighters = new HashSet<>();
    @Nullable
    private Vector3d specialMotion;

    @SuppressWarnings("deprecation")
    public LuckyEntity(EntityType<? extends LuckyEntity> type, World level) {
        super(type, level);
        this.xpReward = 50;
        this.setPersistenceRequired();
        // The field is the 1.18 way to let him hop onto a full block.
        this.maxUpStep = 1.05F;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, LuckyConfig.MAX_HEALTH.get())
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, LuckyConfig.ATTACK_DAMAGE.get())
                .add(Attributes.ARMOR, LuckyConfig.ARMOR.get())
                .add(Attributes.ARMOR_TOUGHNESS, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new ChaseGoal(this));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomWalkingGoal(this, 0.9D));
        this.goalSelector.addGoal(3, new LookAtGoal(this, PlayerEntity.class, 12.0F));
        this.goalSelector.addGoal(4, new LookRandomlyGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(LuckyPupEntity.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_MODE, MODE_IDLE);
        this.entityData.define(DATA_PHASE, 0);
    }

    public int getAttackMode() {
        return this.entityData.get(DATA_MODE);
    }

    public int getPhase() {
        return this.entityData.get(DATA_PHASE);
    }

    public boolean isSpecialMoving() {
        int mode = this.getAttackMode();
        return mode == MODE_BARK || mode == MODE_LUNGE || mode == MODE_SPIN || mode == MODE_ZOOMIES
                || mode == MODE_THROW || mode == MODE_LIGHTNING;
    }

    private void setAttackMode(int mode) {
        this.entityData.set(DATA_MODE, mode);
    }

    private void setPhase(int phase) {
        this.entityData.set(DATA_PHASE, phase);
    }

    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason,
                                        @Nullable ILivingEntityData spawnData, @Nullable CompoundNBT tag) {
        spawnData = super.finalizeSpawn(level, difficulty, reason, spawnData, tag);
        net.minecraft.world.Difficulty worldDifficulty = level.getLevel().getLevelData().getDifficulty();
        float healthScale = worldDifficulty == net.minecraft.world.Difficulty.EASY ? 0.8F
                : worldDifficulty == net.minecraft.world.Difficulty.HARD ? 1.25F : 1.0F;
        float damageScale = worldDifficulty == net.minecraft.world.Difficulty.EASY ? 0.85F
                : worldDifficulty == net.minecraft.world.Difficulty.HARD ? 1.15F : 1.0F;
        ModifiableAttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        ModifiableAttributeInstance damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (health != null) {
            health.setBaseValue(LuckyConfig.MAX_HEALTH.get() * healthScale);
            this.setHealth(this.getMaxHealth());
        }
        if (damage != null) {
            damage.setBaseValue(LuckyConfig.ATTACK_DAMAGE.get() * damageScale);
        }
        this.setPersistenceRequired();
        return spawnData;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level.isClientSide && this.tickCount % 4 == 0) {
            int mode = this.getAttackMode();
            if (mode == MODE_SPIN || mode == MODE_ZOOMIES || this.getPhase() >= 1) {
                this.level.addParticle(ParticleTypes.END_ROD,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 0.8D,
                        this.getY() + 0.4D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 0.8D,
                        0.0D, 0.02D, 0.0D);
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.blinkCooldown > 0) {
            this.blinkCooldown--;
        }
        this.tickUnprovokedBlink();
        this.updateBossBar();
        this.updatePhases();
        this.tickAttacks();
    }

    private void updateBossBar() {
        float ratio = this.getMaxHealth() <= 0.0F ? 0.0F : this.getHealth() / this.getMaxHealth();
        this.bossEvent.setPercent(MathHelper.clamp(ratio, 0.0F, 1.0F));
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getCustomName());
            return;
        }
        int phase = this.getPhase();
        if (phase >= 2) {
            this.bossEvent.setName(NAME_ZOOMIES);
            this.bossEvent.setColor(BossInfo.Color.RED);
        } else if (phase >= 1) {
            this.bossEvent.setName(NAME_ENRAGED);
            this.bossEvent.setColor(BossInfo.Color.PINK);
        } else {
            this.bossEvent.setName(NAME);
            this.bossEvent.setColor(BossInfo.Color.WHITE);
        }
    }

    private void updatePhases() {
        float ratio = this.getMaxHealth() <= 0.0F ? 1.0F : this.getHealth() / this.getMaxHealth();
        if (!this.enraged && ratio <= 0.5F && this.isAlive()) {
            this.triggerEnrage();
        }
        if (!this.finalPhase && ratio <= 0.25F && this.isAlive()) {
            this.triggerFinal();
        }
    }

    private void triggerEnrage() {
        this.enraged = true;
        this.setPhase(Math.max(this.getPhase(), 1));
        ModifiableAttributeInstance damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (damage != null) {
            damage.setBaseValue(damage.getBaseValue() * 1.45D);
        }
        if (speed != null) {
            speed.setBaseValue(0.46D);
        }
        ModifiableAttributeInstance armor = this.getAttribute(Attributes.ARMOR);
        ModifiableAttributeInstance toughness = this.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (armor != null) {
            armor.setBaseValue(armor.getBaseValue() + 6.0D);
        }
        if (toughness != null) {
            toughness.setBaseValue(toughness.getBaseValue() + 4.0D);
        }
        this.playSound(SoundEvents.WOLF_GROWL, 1.6F, 0.75F);
        this.burst(ParticleTypes.CLOUD, 24);
        this.summonPups(LuckyConfig.PUP_COUNT.get());
        this.announce(new TranslationTextComponent("message.lucky.enrage"));
        this.beginBark();
    }

    private void triggerFinal() {
        this.finalPhase = true;
        this.enraged = true;
        this.setPhase(2);
        this.playSound(SoundEvents.WOLF_GROWL, 1.8F, 1.15F);
        this.burst(ParticleTypes.END_ROD, 30);
        int extra = Math.max(1, LuckyConfig.PUP_COUNT.get() - 1);
        this.summonPups(extra);
        this.announce(new TranslationTextComponent("message.lucky.final"));
        this.beginZoomies();
    }

    private void tickAttacks() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            if (this.getAttackMode() != MODE_IDLE) {
                this.setAttackMode(MODE_IDLE);
            }
            return;
        }

        if (this.getAttackMode() != MODE_LIGHTNING && this.lightningTimer > 0) {
            this.lightningTimer--;
        }

        if (this.attackTicks > 0) {
            this.attackTicks--;
            this.tickActiveAttack(target);
            if (this.attackTicks == 0) {
                this.setAttackMode(MODE_IDLE);
                Vector3d motion = this.getDeltaMovement();
                this.setDeltaMovement(motion.x * 0.25D, motion.y, motion.z * 0.25D);
            }
            return;
        }

        // He stays in biting range, so lightning cannot wait for a ranged roll.
        if (this.lightningTimer <= 0 && this.distanceTo(target) < 32.0D) {
            this.beginLightning(target);
            return;
        }

        if (this.cooldown > 0) {
            this.cooldown--;
            return;
        }
        this.pickAttack(target);
    }

    private void tickActiveAttack(LivingEntity target) {
        int mode = this.getAttackMode();
        switch (mode) {
            case MODE_BARK:
                this.tickBark(target);
                break;
            case MODE_LUNGE:
                this.tickLunge(target);
                break;
            case MODE_SPIN:
                this.tickSpin(target);
                break;
            case MODE_ZOOMIES:
                this.tickZoomies(target);
                break;
            case MODE_THROW:
                this.face(target);
                break;
            case MODE_LIGHTNING:
                this.tickLightning();
                break;
            default:
                break;
        }
    }

    private void pickAttack(LivingEntity target) {
        double distance = this.distanceTo(target);
        boolean mad = this.getPhase() >= 1;
        int roll = this.random.nextInt(12);
        if (distance < 28.0D && roll < (mad ? 5 : 3)) {
            this.beginLightning(target);
        } else if (distance < 6.5D && roll < (mad ? 6 : 4)) {
            this.beginBark();
        } else if (distance > 3.0D && distance < 14.0D && roll < 8) {
            this.beginLunge(target);
        } else if (distance < 5.5D && (mad ? roll < 10 : roll == 8)) {
            this.beginSpin();
        } else if (mad && distance < 10.0D && roll >= 10) {
            this.beginZoomies();
        } else if (distance > 4.0D) {
            this.beginThrow(target);
        } else {
            this.beginBark();
        }
    }

    private void beginBark() {
        this.setAttackMode(MODE_BARK);
        this.attackTicks = 16;
        this.barkReleased = false;
        this.cooldown = this.getPhase() >= 1 ? 26 : 46;
        this.getNavigation().stop();
        this.playSound(SoundEvents.WOLF_AMBIENT, 1.3F, 1.5F);
    }

    private void tickBark(LivingEntity target) {
        this.face(target);
        this.getNavigation().stop();
        if (!this.barkReleased && this.attackTicks == 8) {
            this.barkReleased = true;
            this.shockwave();
        }
    }

    private void shockwave() {
        boolean mad = this.getPhase() >= 1;
        double radius = mad ? 8.2D : 6.2D;
        float baseDamage = mad ? 14.0F : 9.0F;
        this.playSound(SoundEvents.WOLF_GROWL, 1.8F, mad ? 0.8F : 1.25F);
        if (this.level instanceof ServerWorld) {
            ServerWorld server = (ServerWorld) this.level;
            int points = 20;
            for (int i = 0; i < points; i++) {
                double angle = (Math.PI * 2.0D * i) / points;
                server.sendParticles(ParticleTypes.CLOUD,
                        this.getX() + Math.cos(angle) * 1.4D,
                        this.getY() + 0.45D,
                        this.getZ() + Math.sin(angle) * 1.4D,
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        for (LivingEntity living : this.victims(radius)) {
            if (!this.canSee(living)) {
                continue;
            }
            double distance = this.distanceTo(living);
            float damage = baseDamage * (float) (1.0D - distance / (radius + 0.5D));
            living.hurt(DamageSource.mobAttack(this), Math.max(2.0F, damage));
            living.knockback(mad ? 1.6F : 1.05F, this.getX() - living.getX(), this.getZ() - living.getZ());
            Vector3d motion = living.getDeltaMovement().add(0.0D, 0.28D, 0.0D);
            living.setDeltaMovement(motion);
            living.hurtMarked = true;
            living.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, mad ? 70 : 40, mad ? 2 : 1));
        }
    }

    private void beginLunge(LivingEntity target) {
        Vector3d dir = this.horizontalToward(target);
        if (dir == null) {
            this.beginBark();
            return;
        }
        this.setAttackMode(MODE_LUNGE);
        this.attackTicks = 12;
        this.lungeHit = false;
        this.cooldown = this.getPhase() >= 1 ? 16 : 28;
        this.getNavigation().stop();
        this.specialMotion = new Vector3d(dir.x * 1.28D, 0.52D, dir.z * 1.28D);
        this.faceDirection(dir);
        this.playSound(SoundEvents.WOLF_GROWL, 1.0F, 1.45F);
    }

    private void tickLunge(LivingEntity target) {
        if (this.lungeHit) {
            return;
        }
        AxisAlignedBB box = this.getBoundingBox().inflate(0.7D);
        for (LivingEntity living : this.level.getEntitiesOfClass(LivingEntity.class, box, this::isVictim)) {
            float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5F;
            if (living.hurt(DamageSource.mobAttack(this), damage)) {
                living.knockback(0.7F, this.getX() - living.getX(), this.getZ() - living.getZ());
                this.playSound(SoundEvents.FOX_BITE, 0.8F, 1.2F);
                this.lungeHit = true;
                break;
            }
        }
    }

    private void beginSpin() {
        this.setAttackMode(MODE_SPIN);
        this.attackTicks = this.getPhase() >= 1 ? 46 : 34;
        this.cooldown = this.getPhase() >= 1 ? 36 : 64;
        this.getNavigation().stop();
        this.playSound(SoundEvents.WOLF_AMBIENT, 1.2F, 1.6F);
    }

    private void tickSpin(LivingEntity target) {
        this.yRot = (this.yRot + (this.getPhase() >= 1 ? 46.0F : 34.0F));
        this.yBodyRot = this.yRot;
        this.yHeadRot = this.yRot;
        Vector3d dir = this.horizontalToward(target);
        Vector3d current = this.getDeltaMovement();
        if (dir != null) {
            this.specialMotion = new Vector3d(dir.x * 0.18D, current.y, dir.z * 0.18D);
        }
        if (this.attackTicks % 8 == 0) {
            float damage = this.getPhase() >= 1 ? 10.0F : 6.0F;
            for (LivingEntity living : this.victims(2.6D)) {
                living.hurt(DamageSource.mobAttack(this), damage);
                living.knockback(0.45F, this.getX() - living.getX(), this.getZ() - living.getZ());
                if (this.getPhase() >= 2) {
                    living.addEffect(new EffectInstance(Effects.BLINDNESS, 15, 0, false, false));
                }
            }
            this.burst(ParticleTypes.CLOUD, 10);
        }
    }

    private void beginZoomies() {
        this.setAttackMode(MODE_ZOOMIES);
        this.attackTicks = 64;
        this.cooldown = 70;
        this.getNavigation().stop();
        this.playSound(SoundEvents.WOLF_AMBIENT, 1.4F, 1.7F);
    }

    private void tickZoomies(LivingEntity target) {
        Vector3d to = this.horizontalToward(target);
        if (to == null) {
            to = new Vector3d(1.0D, 0.0D, 0.0D);
        }
        Vector3d side = new Vector3d(-to.z, 0.0D, to.x);
        double flip = ((this.tickCount / 12) % 2 == 0) ? 1.0D : -1.0D;
        double forward = this.distanceTo(target) > 2.8D ? 0.55D : 0.12D;
        Vector3d current = this.getDeltaMovement();
        Vector3d velocity = to.scale(forward).add(side.scale(0.48D * flip));
        this.specialMotion = new Vector3d(velocity.x, Math.max(current.y, this.onGround ? 0.12D : current.y), velocity.z);
        this.faceDirection(velocity);
        if (this.distanceToSqr(target) < 3.4D && this.attackTicks % 8 == 0) {
            this.doHurtTarget(target);
        }
        if (this.tickCount % 2 == 0) {
            this.burst(ParticleTypes.CLOUD, 1);
        }
    }

    private void beginLightning(LivingEntity target) {
        this.setAttackMode(MODE_LIGHTNING);
        this.attackTicks = 22;
        this.strikeReleased = false;
        this.cooldown = 10;
        this.lightningTimer = this.getPhase() >= 2 ? 45 : this.getPhase() >= 1 ? 60 : 80;
        this.strikeX = target.getX();
        this.strikeY = target.getY();
        this.strikeZ = target.getZ();
        this.secondStrike = this.getPhase() >= 1;
        if (this.secondStrike) {
            Vector3d look = target.getLookAngle();
            this.strike2X = target.getX() + look.x * 3.2D;
            this.strike2Z = target.getZ() + look.z * 3.2D;
        }
        this.getNavigation().stop();
        this.face(target);
        this.playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.15F, 1.45F);
        this.announce(new TranslationTextComponent("message.lucky.lightning"));
    }

    private void tickLightning() {
        if (!(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld server = (ServerWorld) this.level;
        this.markStrike(server, this.strikeX, this.strikeY, this.strikeZ);
        if (this.secondStrike) {
            this.markStrike(server, this.strike2X, this.strikeY, this.strike2Z);
        }
        if (!this.strikeReleased && this.attackTicks <= 6) {
            this.strikeReleased = true;
            this.spawnBolt(server, this.strikeX, this.strikeY, this.strikeZ);
            if (this.secondStrike) {
                this.spawnBolt(server, this.strike2X, this.strikeY, this.strike2Z);
            }
        }
    }

    private void markStrike(ServerWorld server, double x, double y, double z) {
        server.sendParticles(ParticleTypes.CRIT, x, y + 0.2D, z, 16, 0.7D, 0.25D, 0.7D, 0.04D);
        server.sendParticles(ParticleTypes.END_ROD, x, y + 0.1D, z, 4, 0.45D, 0.05D, 0.45D, 0.0D);
    }

    private void spawnBolt(ServerWorld server, double x, double y, double z) {
        LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(server);
        if (bolt == null) {
            return;
        }
        bolt.moveTo(x, y, z);
        bolt.setVisualOnly(true);
        server.addFreshEntity(bolt);
        server.playSound(null, x, y, z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 2.0F, 1.0F);
        float shock = this.getPhase() >= 1 ? 12.0F : 8.0F;
        AxisAlignedBB area = new AxisAlignedBB(x, y, z, x, y, z).inflate(2.3D, 2.0D, 2.3D);
        for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class, area)) {
            if (living == this || living instanceof LuckyPupEntity || living instanceof LuckyCompanionEntity || !living.isAlive()) {
                continue;
            }
            living.hurt(DamageSource.indirectMagic(this, this), shock);
            living.setSecondsOnFire(3);
            living.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 50, 1));
        }
    }

    private void beginThrow(LivingEntity target) {
        this.setAttackMode(MODE_THROW);
        this.attackTicks = 8;
        this.cooldown = this.getPhase() >= 1 ? 20 : 36;
        this.getNavigation().stop();
        this.face(target);
        int count = this.getPhase() >= 1 ? 3 : 1;
        float inaccuracy = this.getPhase() >= 1 ? 7.0F : 3.0F;
        float damage = this.getPhase() >= 2 ? 12.0F : 8.0F;
        for (int i = 0; i < count; i++) {
            SqueakyBallEntity ball = new SqueakyBallEntity(this.level, this);
            ball.setPos(this.getX(), this.getEyeY() - 0.1D, this.getZ());
            double dx = target.getX() - this.getX();
            double dy = target.getEyeY() - ball.getY();
            double dz = target.getZ() - this.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            ball.shoot(dx, dy + horizontal * 0.12D, dz, 1.15F, inaccuracy);
            ball.setDamage(damage);
            this.level.addFreshEntity(ball);
        }
        this.playSound(SoundEvents.SLIME_SQUISH_SMALL, 1.0F, 1.8F);
    }

    private void summonPups(int count) {
        if (count <= 0 || !(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld server = (ServerWorld) this.level;
        for (int i = 0; i < count; i++) {
            LuckyPupEntity pup = fr.niferx.lucky.registry.ModEntities.LUCKY_PUP.get().create(server);
            if (pup == null) {
                continue;
            }
            double angle = (Math.PI * 2.0D * i) / count + this.random.nextDouble();
            double x = this.getX() + Math.cos(angle) * 1.3D;
            double z = this.getZ() + Math.sin(angle) * 1.3D;
            pup.moveTo(x, this.getY(), z, this.random.nextFloat() * 360.0F, 0.0F);
            pup.summonedBy(this, 20 * 45);
            if (this.getTarget() != null) {
                pup.setTarget(this.getTarget());
            }
            server.addFreshEntity(pup);
            server.sendParticles(ParticleTypes.CLOUD, x, this.getY() + 0.3D, z, 8, 0.2D, 0.15D, 0.2D, 0.02D);
        }
    }

    private List<LivingEntity> victims(double radius) {
        return this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius), this::isVictim);
    }

    private boolean isVictim(LivingEntity living) {
        if (living == this || !living.isAlive() || living.isSpectator()) {
            return false;
        }
        if (living instanceof LuckyEntity || living instanceof LuckyPupEntity) {
            return false;
        }
        if (living instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) living;
            return !player.isCreative() && !player.isSpectator();
        }
        return living instanceof net.minecraft.entity.monster.IMob;
    }

    @Nullable
    private Vector3d horizontalToward(LivingEntity target) {
        Vector3d dir = new Vector3d(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
        if (dir.lengthSqr() < 1.0E-4D) {
            return null;
        }
        return dir.normalize();
    }

    private void face(LivingEntity target) {
        Vector3d dir = this.horizontalToward(target);
        if (dir != null) {
            this.faceDirection(dir);
        }
        this.getLookControl().setLookAt(target, 40.0F, 40.0F);
    }

    private void faceDirection(Vector3d dir) {
        float yaw = (float) (MathHelper.atan2(dir.z, dir.x) * (180.0D / Math.PI)) - 90.0F;
        this.yRot = (yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    private void burst(IParticleData particle, int count) {
        if (this.level instanceof ServerWorld) {
            ServerWorld server = (ServerWorld) this.level;
            server.sendParticles(particle, this.getX(), this.getY() + this.getBbHeight() * 0.5D, this.getZ(),
                    count, 0.35D, 0.25D, 0.35D, 0.02D);
        }
    }

    private void creditFighters(ServerWorld server) {
        ServerPlayerEntity credited = null;
        for (UUID id : this.fighters) {
            ServerPlayerEntity player = server.getServer().getPlayerList().getPlayer(id);
            if (player == null || player.distanceToSqr(this) > 128.0D * 128.0D) {
                continue;
            }
            LuckyProgress.grantDefeat(player);
            if (credited == null || player.distanceToSqr(this) < credited.distanceToSqr(this)) {
                credited = player;
            }
        }
        if (credited == null && this.getTarget() instanceof ServerPlayerEntity
                && this.getTarget().distanceToSqr(this) < 64.0D * 64.0D) {
            ServerPlayerEntity target = (ServerPlayerEntity) this.getTarget();
            LuckyProgress.grantDefeat(target);
            credited = target;
        }
        if (credited != null) {
            this.lastHurtByPlayer = credited;
            this.lastHurtByPlayerTime = 200;
        }
    }

    private void announce(ITextComponent message) {
        if (!(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld server = (ServerWorld) this.level;
        for (ServerPlayerEntity player : server.players()) {
            if (player.distanceToSqr(this) < 48.0D * 48.0D) {
                player.displayClientMessage(message, false);
            }
        }
    }

    @Override
    public void travel(Vector3d input) {
        int mode = this.getAttackMode();
        if (this.specialMotion != null) {
            this.setDeltaMovement(this.specialMotion);
            this.specialMotion = null;
            this.setSpeed(0.0F);
            super.travel(Vector3d.ZERO);
            return;
        }
        if (mode == MODE_BARK || mode == MODE_THROW || mode == MODE_LUNGE || mode == MODE_LIGHTNING) {
            this.setSpeed(0.0F);
            super.travel(Vector3d.ZERO);
            return;
        }
        super.travel(input);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (target instanceof LuckyEntity || target instanceof LuckyPupEntity) {
            return false;
        }
        boolean hurt = super.doHurtTarget(target);
        if (hurt) {
            this.playSound(SoundEvents.FOX_BITE, 0.7F, 1.25F);
        }
        return hurt;
    }

    @Override
    public void thunderHit(ServerWorld level, LightningBoltEntity bolt) {
        // 1.16 bolts have no readable cause. Lucky's own strikes are visual-only,
        // and ignoring every bolt keeps him from shocking himself.
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source == DamageSource.FALL) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker instanceof PlayerEntity) {
            this.fighters.add(attacker.getUUID());
        } else if (attacker instanceof LuckyCompanionEntity
                && ((LuckyCompanionEntity) attacker).getOwner() instanceof PlayerEntity) {
            this.fighters.add(((LuckyCompanionEntity) attacker).getOwner().getUUID());
        }
        if (this.invulnerableTime <= 10 && this.tryBlink(source)) {
            return false;
        }
        if (this.getAttackMode() == MODE_SPIN && !source.isBypassArmor()) {
            amount *= this.getPhase() >= 1 ? 0.4F : 0.6F;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt) {
            this.invulnerableTime = 10;
            if (this.getAttackMode() == MODE_IDLE) {
                this.cooldown = Math.min(this.cooldown, 8);
            }
        }
        return hurt;
    }

    private boolean tryBlink(DamageSource source) {
        if (this.blinkCooldown > 0 || this.level.isClientSide) {
            return false;
        }
        if (this.getAttackMode() == MODE_SPIN || this.getAttackMode() == MODE_LIGHTNING || source.isBypassInvul()) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker == null || attacker == this) {
            return false;
        }
        float chance = this.getPhase() >= 2 ? 0.9F : this.getPhase() >= 1 ? 0.75F : 0.6F;
        if (this.random.nextFloat() >= chance) {
            return false;
        }
        return this.blinkAway(attacker);
    }

    private void tickUnprovokedBlink() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.blinkCooldown > 0) {
            return;
        }
        int mode = this.getAttackMode();
        if (mode == MODE_SPIN || mode == MODE_LIGHTNING) {
            return;
        }
        if (this.blinkUrge > 0) {
            this.blinkUrge--;
            return;
        }
        this.blinkUrge = 20;
        this.blinkAway(target);
    }

    private boolean blinkAway(Entity attacker) {
        Vector3d away = new Vector3d(this.getX() - attacker.getX(), 0.0D, this.getZ() - attacker.getZ());
        if (away.lengthSqr() < 0.04D) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            away = new Vector3d(Math.cos(angle), 0.0D, Math.sin(angle));
        } else {
            away = away.normalize();
        }
        if (this.tryBlinkSpot(away, 4.5D, 8.0D, true)) {
            return true;
        }
        return this.tryBlinkSpot(away, 3.0D, 6.0D, false);
    }

    private boolean tryBlinkSpot(Vector3d away, double minDistance, double maxDistance, boolean needGround) {
        for (int attempt = 0; attempt < 12; attempt++) {
            double distance = minDistance + this.random.nextDouble() * (maxDistance - minDistance);
            double turn = (this.random.nextDouble() - 0.5D) * 2.2D;
            double cos = Math.cos(turn);
            double sin = Math.sin(turn);
            double dx = away.x * cos - away.z * sin;
            double dz = away.x * sin + away.z * cos;
            double x = this.getX() + dx * distance;
            double z = this.getZ() + dz * distance;
            double y = needGround ? this.findStandY(x, this.getY(), z) : this.getY();
            if (Double.isNaN(y)) {
                continue;
            }
            if (!needGround && (!this.standClear(new BlockPos(x, y, z)) || !this.standClear(new BlockPos(x, y + 1.0D, z)))) {
                continue;
            }
            this.finishBlink(x, y, z);
            return true;
        }
        return false;
    }

    private void finishBlink(double x, double y, double z) {
        double oldX = this.getX();
        double oldY = this.getY();
        double oldZ = this.getZ();
        this.teleportTo(x, y, z);
        this.getNavigation().stop();
        this.specialMotion = null;
        this.blinkCooldown = this.getPhase() >= 1 ? 16 : 24;
        this.blinkUrge = 35;
        this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.4F);
        this.playSound(SoundEvents.FOX_TELEPORT, 0.55F, 1.25F);
        this.blinkPoof(oldX, oldY, oldZ);
        this.blinkPoof(x, y, z);
    }

    private double findStandY(double x, double y, double z) {
        int base = MathHelper.floor(y);
        for (int offset = 3; offset >= -6; offset--) {
            BlockPos feet = new BlockPos(x, base + offset, z);
            if (this.canStandAt(feet)) {
                return feet.getY();
            }
        }
        return Double.NaN;
    }

    private boolean canStandAt(BlockPos feet) {
        return this.standClear(feet) && this.standClear(feet.above())
                && this.level.getBlockState(feet.below()).getMaterial().blocksMotion();
    }

    private boolean standClear(BlockPos pos) {
        BlockState state = this.level.getBlockState(pos);
        return !state.getMaterial().blocksMotion() && !state.getMaterial().isLiquid();
    }

    private void blinkPoof(double x, double y, double z) {
        if (this.level instanceof ServerWorld) {
            ServerWorld server = (ServerWorld) this.level;
            server.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y + 0.6D, z, 18, 0.35D, 0.4D, 0.35D, 0.04D);
            server.sendParticles(ParticleTypes.CLOUD, x, y + 0.3D, z, 6, 0.2D, 0.15D, 0.2D, 0.01D);
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        return false;
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    public void checkDespawn() {
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canBeLeashed(PlayerEntity player) {
        return false;
    }

    @Override
    public void die(DamageSource source) {
        if (this.level instanceof ServerWorld) {
            ServerWorld server = (ServerWorld) this.level;
            this.creditFighters(server);
            for (LuckyPupEntity pup : server.getEntitiesOfClass(LuckyPupEntity.class, this.getBoundingBox().inflate(48.0D))) {
                if (this.getUUID().equals(pup.getOwnerId())) {
                    pup.poof();
                }
            }
            server.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.4D, this.getZ(), 30, 0.4D, 0.3D, 0.4D, 0.04D);
            server.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.6D, this.getZ(), 6, 0.3D, 0.3D, 0.3D, 0.0D);
        }
        super.die(source);
    }

    @Override
    public void remove() {
        this.bossEvent.removeAllPlayers();
        super.remove();
    }

    @Override
    public void startSeenByPlayer(ServerPlayerEntity player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayerEntity player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void setCustomName(@Nullable ITextComponent name) {
        super.setCustomName(name);
        if (name != null) {
            this.bossEvent.setName(name);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getPhase() >= 1 ? SoundEvents.WOLF_GROWL : SoundEvents.WOLF_AMBIENT;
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
    protected void playStepSound(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(SoundEvents.WOLF_STEP, 0.3F, 1.45F);
    }

    @Override
    public float getVoicePitch() {
        return this.getPhase() >= 1 ? 1.05F : 1.35F;
    }

    @Override
    public int getAmbientSoundInterval() {
        return this.getPhase() >= 1 ? 45 : 90;
    }

    @Override
    protected float getStandingEyeHeight(net.minecraft.entity.Pose pose, net.minecraft.entity.EntitySize size) {
        return size.height * 0.78F;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Enraged", this.enraged);
        tag.putBoolean("FinalPhase", this.finalPhase);
        tag.putInt("AttackCooldown", this.cooldown);
        ListNBT fightersTag = new ListNBT();
        for (UUID id : this.fighters) {
            fightersTag.add(NBTUtil.createUUID(id));
        }
        tag.put("Fighters", fightersTag);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.enraged = tag.getBoolean("Enraged");
        this.finalPhase = tag.getBoolean("FinalPhase");
        this.cooldown = tag.getInt("AttackCooldown");
        this.fighters.clear();
        ListNBT fightersTag = tag.getList("Fighters", 11);
        for (int i = 0; i < fightersTag.size(); i++) {
            this.fighters.add(NBTUtil.loadUUID(fightersTag.get(i)));
        }
        this.setPhase(this.finalPhase ? 2 : this.enraged ? 1 : 0);
        this.setAttackMode(MODE_IDLE);
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getCustomName());
        }
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    /**
     * Walks up to a target and bites. Special attacks take the controls instead.
     */
    static class ChaseGoal extends Goal {
        private final LuckyEntity dog;
        private int biteCooldown;

        ChaseGoal(LuckyEntity dog) {
            this.dog = dog;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.dog.getTarget();
            return target != null && target.isAlive() && !this.dog.isSpecialMoving();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void tick() {
            LivingEntity target = this.dog.getTarget();
            if (target == null) {
                return;
            }
            this.dog.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double speed = this.dog.getPhase() >= 1 ? 1.35D : 1.15D;
            this.dog.getNavigation().moveTo(target, speed);
            if (this.biteCooldown > 0) {
                this.biteCooldown--;
            }
            if (this.dog.distanceToSqr(target) < 3.3D && this.biteCooldown == 0) {
                this.dog.doHurtTarget(target);
                this.biteCooldown = this.dog.getPhase() >= 1 ? 10 : 14;
            }
        }

        @Override
        public void stop() {
            this.dog.getNavigation().stop();
        }
    }
}
