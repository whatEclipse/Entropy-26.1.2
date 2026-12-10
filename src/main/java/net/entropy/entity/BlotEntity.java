package net.entropy.entity;

import net.entropy.Entropy;
import net.entropy.blocks.InkBlock;
import net.entropy.registry.EntropyEntities;
import net.entropy.registry.EntropyItems;
import net.entropy.sounds.EntropySounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class BlotEntity extends TamableAnimal {
    private static final EntityDataAccessor<Boolean> BEHEADED = SynchedEntityData.defineId(BlotEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(BlotEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> LAST_STATE_CHANGE = SynchedEntityData.defineId(BlotEntity.class, EntityDataSerializers.LONG);
    private static final Identifier FLYING_DAMAGE_ID = Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "flying_damage");

    private BlotBehavior behavior = null;
    private UUID helpingUuid = null;
    private BlotSpreadGoal spreadGoal;

    public float flyingPitch;
    public float prevFlyingPitch;
    public int animationRestartAge;

    public final AnimationState idleState = new AnimationState();
    public final AnimationState hostileState = new AnimationState();
    public final AnimationState holdingState = new AnimationState();
    public final AnimationState heldState = new AnimationState();
    public final AnimationState throwingState = new AnimationState();
    public final AnimationState castSpellState = new AnimationState();
    public final AnimationState flyingState = new AnimationState();
    public final AnimationState spawnState = new AnimationState();
    public final AnimationState attackState = new AnimationState();
    public final AnimationState deathState = new AnimationState();

    public BlotEntity(EntityType<? extends BlotEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0);
    }

    @Override
    protected void registerGoals() {
        spreadGoal = new BlotSpreadGoal(1.25);
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new BlotReviveGoal());
        goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.0, 10.0F, 2.0F));
        goalSelector.addGoal(4, new BlotMeleeAttackGoal(1.0, false));
        goalSelector.addGoal(5, new BlotCancelThrowGoal());
        goalSelector.addGoal(6, spreadGoal);
        goalSelector.addGoal(7, new BlotDismountGoal());
        goalSelector.addGoal(8, new BlotPairUpGoal());
        goalSelector.addGoal(9, new BlotThrowGoal());
        goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, 1.0));
        goalSelector.addGoal(11, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(11, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new BlotShareTargetGoal());
        targetSelector.addGoal(4, new HurtByTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BEHEADED, false);
        builder.define(STATE, BlotState.NORMAL.ordinal());
        builder.define(LAST_STATE_CHANGE, 0L);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("beheaded", isBeheaded());
        output.putString("state", getBlotState().getSerializedName());
        output.putLong("last_state_change", getLastStateChange());
        if (behavior != null) output.putString("behavior", behavior.getSerializedName());
        if (helpingUuid != null) output.store("helping", UUIDUtil.CODEC, helpingUuid);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        setBeheaded(input.getBooleanOr("beheaded", false));
        String state = input.getStringOr("state", "normal");
        for (BlotState candidate : BlotState.values()) {
            if (candidate.getSerializedName().equals(state)) setBlotState(candidate);
        }
        setLastStateChange(input.getLongOr("last_state_change", 0L));
        input.getString("behavior").ifPresent(name -> setBehavior(BlotBehavior.fromString(name)));
        input.read("helping", UUIDUtil.CODEC).ifPresent(this::setHelpingUuid);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return false;
    }


    public boolean isBeheaded() {
        return entityData.get(BEHEADED);
    }

    public void setBeheaded(boolean beheaded) {
        entityData.set(BEHEADED, beheaded);
    }

    public BlotState getBlotState() {
        return BlotState.byId(entityData.get(STATE));
    }

    public void setBlotState(BlotState state) {
        entityData.set(STATE, state.ordinal());
    }

    public boolean isSpawning() {
        return getBlotState() == BlotState.SPAWN;
    }

    public long getLastStateChange() {
        return entityData.get(LAST_STATE_CHANGE);
    }

    public void setLastStateChange(long time) {
        entityData.set(LAST_STATE_CHANGE, time);
    }

    public void updateState(BlotState state) {
        BlotState previous = getBlotState();
        setBlotState(state);
        setLastStateChange(level().getGameTime());
        if (previous != BlotState.FLYING && state == BlotState.FLYING) addFlyingDamage();
        if (previous == BlotState.FLYING && state != BlotState.FLYING) removeFlyingDamage();
    }

    protected void addFlyingDamage() {
        AttributeInstance damage = getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null && !damage.hasModifier(FLYING_DAMAGE_ID)) {
            damage.addTransientModifier(new AttributeModifier(FLYING_DAMAGE_ID, 3.0, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    protected void removeFlyingDamage() {
        AttributeInstance damage = getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null && damage.hasModifier(FLYING_DAMAGE_ID)) {
            damage.removeModifier(FLYING_DAMAGE_ID);
        }
    }

    public BlotBehavior getBehavior() {
        return behavior;
    }

    public void setBehavior(BlotBehavior behavior) {
        this.behavior = behavior;
    }

    public void updateBehavior(BlotBehavior newBehavior) {
        if (getBehavior() == BlotBehavior.SPREADER && newBehavior != BlotBehavior.SPREADER && spreadGoal != null) {
            spreadGoal.spreadCount = 0;
        }
        setBehavior(newBehavior);
    }

    public UUID getHelpingUuid() {
        return helpingUuid;
    }

    public void setHelpingUuid(UUID uuid) {
        this.helpingUuid = uuid;
    }

    public Entity getHelpingEntity() {
        if (helpingUuid != null && level() instanceof ServerLevel serverLevel) {
            return serverLevel.getEntity(helpingUuid);
        }
        return null;
    }

    public void setHelpingEntity(Entity entity) {
        setHelpingUuid(entity == null ? null : entity.getUUID());
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions dimensions = super.getDefaultDimensions(pose);
        if (isSpawning() || getBlotState() == BlotState.FLYING || isPassenger()) {
            return EntityDimensions.scalable(dimensions.width(), 0.75F);
        }
        return dimensions;
    }

    @Override
    public boolean startRiding(Entity vehicle, boolean force, boolean emitEvent) {
        boolean result = super.startRiding(vehicle, force, emitEvent);
        if (result) refreshDimensions();
        return result;
    }

    @Override
    public void stopRiding() {
        super.stopRiding();
        if (!isPassenger()) refreshDimensions();
    }

    @Override
    public boolean isPushable() {
        return !isSpawning() && super.isPushable();
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (STATE.equals(accessor)) {
            refreshDimensions();
            animationRestartAge = tickCount;
            if (level().isClientSide()) {
                BlotState current = getBlotState();
                animateIf(spawnState, isSpawning());
                animateIf(flyingState, current == BlotState.FLYING);
                animateIf(castSpellState, current == BlotState.CAST_SPELL);
                animateIf(throwingState, current == BlotState.THROW);
            }
        }
    }

    private boolean animateIf(AnimationState animation, boolean condition) {
        if (condition) {
            animation.startIfStopped(tickCount);
            return true;
        }
        animation.stop();
        return false;
    }

    private boolean shouldAnimateIdle() {
        return !holdingState.isStarted() && !spawnState.isStarted() && !flyingState.isStarted()
                && !throwingState.isStarted() && !deathState.isStarted() && !heldState.isStarted();
    }

    private void updateClientAnimations() {
        if (animateIf(holdingState, isVehicle())) {
            heldState.stop();
        } else {
            animateIf(heldState, isPassenger());
        }
        animateIf(attackState, swinging);
        animateIf(hostileState, isAggressive() && !swinging);
        animateIf(deathState, deathTime > 0);
        animateIf(idleState, shouldAnimateIdle());
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide() && source.getEntity() instanceof LivingEntity killer
                && killer.getMainHandItem().is(EntropyItems.CURSED_CLEAVER)) {
            setBeheaded(true);
            BlotHeadEntity head = EntropyEntities.BLOT_HEAD.create(level(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            if (head != null) {
                head.setPos(getX(), getY() + 1.0, getZ());
                level().addFreshEntity(head);
            }
        }
        super.die(source);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            updateClientAnimations();
            updateFlyingPitch();
            return;
        }
        BlotState state = getBlotState();
        int length = state.getAnimationLength();
        if (length > 0 && getLastStateChange() + length < level().getGameTime()) {
            updateState(BlotState.NORMAL);
        }
        if (state == BlotState.FLYING) {
            if (onGround() || isInWall() || isInWater()) {
                updateState(BlotState.NORMAL);
            }
            LivingEntity target = getTarget();
            if (target != null && getBoundingBox().inflate(0.3).intersects(target.getBoundingBox())
                    && level() instanceof ServerLevel serverLevel) {
                doHurtTarget(serverLevel, target);
                updateState(BlotState.NORMAL);
            }
        }
        if (behavior == null && getTarget() == null && isTame() && random.nextInt(1200) == 0) {
            updateBehavior(BlotBehavior.SPREADER);
        }
    }

    private void updateFlyingPitch() {
        prevFlyingPitch = flyingPitch;
        if (getBlotState() == BlotState.FLYING) {
            Vec3 motion = getDeltaMovement();
            double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            float target = (float) (Mth.atan2(motion.y, horizontal) * (180.0F / Math.PI));
            flyingPitch += (target - flyingPitch) * 0.3F;
        } else {
            flyingPitch *= 0.7F;
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return EntropySounds.ENTITY_BLOT_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return EntropySounds.ENTITY_BLOT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return EntropySounds.ENTITY_BLOT_DEATH;
    }

    private boolean mobGriefing() {
        return level() instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING);
    }

    class BlotSpreadGoal extends RandomStrollGoal {
        int spreadCount = 0;
        private BlockPos lastPos = BlockPos.ZERO;

        BlotSpreadGoal(double speed) {
            super(BlotEntity.this, speed);
        }

        @Override
        public boolean canUse() {
            if (getBehavior() != BlotBehavior.SPREADER) return false;
            if (spreadCount < 32) return super.canUse();
            spreadCount = 0;
            updateBehavior(null);
            return false;
        }

        @Override
        protected Vec3 getPosition() {
            Vec3 pos = LandRandomPos.getPos(BlotEntity.this, 5, 4);
            LivingEntity owner = getOwner();
            if (pos == null || (owner != null && owner.position().distanceTo(pos) > 32.0)) {
                return owner != null ? owner.position() : pos;
            }
            return pos;
        }

        @Override
        public void start() {
            super.start();
            spread();
        }

        @Override
        public void tick() {
            super.tick();
            spread();
        }

        private void spread() {
            BlockPos pos = BlockPos.containing(getX(), getY() + 0.5, getZ());
            if (!pos.equals(lastPos)) {
                lastPos = pos;
                if (mobGriefing() && !FallingBlock.isFree(level().getBlockState(pos.below()))) {
                    InkBlock.incrementInk(level(), pos);
                    spreadCount++;
                    if (spreadCount >= 32) updateBehavior(null);
                }
            }
        }
    }
    class BlotReviveGoal extends Goal {
        private BlotHeadEntity head;
        private int castTicks;

        BlotReviveGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!isTame() || getTarget() != null || getOwner() == null || getBlotState() != BlotState.NORMAL) return false;
            List<BlotHeadEntity> heads = level().getEntitiesOfClass(BlotHeadEntity.class,
                    getBoundingBox().inflate(16.0), candidate -> !candidate.isIgnited());
            head = heads.isEmpty() ? null : heads.get(0);
            return head != null;
        }

        @Override
        public boolean canContinueToUse() {
            return head != null && head.isAlive() && !head.isIgnited() && getTarget() == null;
        }

        @Override
        public void start() {
            castTicks = 0;
        }

        @Override
        public void tick() {
            if (head == null) return;
            getLookControl().setLookAt(head);
            if (distanceToSqr(head) > 4.0) {
                getNavigation().moveTo(head, 1.1);
                castTicks = 0;
                return;
            }
            getNavigation().stop();
            if (castTicks == 0) {
                updateState(BlotState.CAST_SPELL);
                playSound(EntropySounds.ENTITY_BLOT_CAST_SPELL, 1.0F, 1.0F);
            }
            if (++castTicks >= 40) {
                if (getOwner() instanceof Player player) head.ignite(player);
                head = null;
            }
        }

        @Override
        public void stop() {
            head = null;
            getNavigation().stop();
        }
    }

    class BlotMeleeAttackGoal extends MeleeAttackGoal {
        BlotMeleeAttackGoal(double speed, boolean followingTargetEvenIfNotSeen) {
            super(BlotEntity.this, speed, followingTargetEvenIfNotSeen);
        }

        @Override
        public boolean canUse() {
            BlotBehavior b = getBehavior();
            return (b == null || b == BlotBehavior.MELEE) && !isPassenger() && super.canUse();
        }
    }

    class BlotCancelThrowGoal extends Goal {
        @Override
        public boolean canUse() {
            return getBehavior() == BlotBehavior.THROWER && getTarget() == null;
        }

        @Override
        public void start() {
            if (getFirstPassenger() instanceof BlotEntity carried) {
                carried.stopRiding();
                carried.updateBehavior(null);
                carried.setHelpingUuid(null);
            }
            updateBehavior(null);
            setHelpingUuid(null);
        }
    }
    class BlotDismountGoal extends Goal {
        @Override
        public boolean canUse() {
            if (!isPassenger() || getBehavior() != BlotBehavior.THROWN) return false;
            Entity vehicle = getVehicle();
            return !(vehicle instanceof BlotEntity carrier) || !carrier.isAlive() || carrier.getBehavior() != BlotBehavior.THROWER;
        }

        @Override
        public void start() {
            stopRiding();
            updateBehavior(null);
            setHelpingUuid(null);
        }
    }

    class BlotPairUpGoal extends Goal {
        private BlotEntity partner;

        BlotPairUpGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (isPassenger() || getTarget() == null || getBehavior() == BlotBehavior.SPREADER) return false;
            if (getBehavior() == BlotBehavior.THROWER && !getPassengers().isEmpty()) return false;
            List<BlotEntity> blots = level().getEntitiesOfClass(BlotEntity.class, getBoundingBox().inflate(12.0),
                    other -> other != BlotEntity.this && other.isAlive() && other.getTarget() != null && other.getOwner() == getOwner()
                            && !other.isPassenger() && other.getPassengers().isEmpty());
            if (blots.isEmpty()) return false;
            partner = blots.get(0);
            return partner.getBehavior() != BlotBehavior.SPREADER;
        }

        @Override
        public void start() {
            if (partner.getBehavior() != BlotBehavior.THROWER && getBehavior() != BlotBehavior.THROWER) {
                partner.updateBehavior(BlotBehavior.THROWER);
            }
            if (getBehavior() != BlotBehavior.THROWER) {
                updateBehavior(BlotBehavior.THROWN);
                setHelpingEntity(partner);
            }
            partner.setHelpingEntity(BlotEntity.this);
        }

        @Override
        public void tick() {
            if (getBehavior() == BlotBehavior.THROWN && partner != null) {
                getNavigation().moveTo(partner, 1.1);
                if (distanceToSqr(partner) < 2.25) {
                    startRiding(partner, true, true);
                    playSound(EntropySounds.ENTITY_BLOT_PICKUP, 1.0F, 1.0F);
                }
            }
        }

        @Override
        public boolean canContinueToUse() {
            return partner != null && partner.isAlive() && !isPassenger();
        }
    }

    class BlotThrowGoal extends Goal {
        BlotThrowGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean carrying() {
            return getFirstPassenger() instanceof BlotEntity carried && carried.getBehavior() == BlotBehavior.THROWN;
        }

        @Override
        public boolean canUse() {
            return getTarget() != null && getBehavior() == BlotBehavior.THROWER && carrying();
        }

        @Override
        public boolean canContinueToUse() {
            return carrying() && getTarget() != null && distanceTo(getTarget()) > 24.0F ? false : carrying() && getTarget() != null;
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target == null) return;
            getNavigation().moveTo(target, 1.125);
            if (distanceTo(target) <= 12.0F && hasLineOfSight(target)) {
                throwPassenger(target);
            }
        }

        private void throwPassenger(LivingEntity target) {
            getNavigation().stop();
            updateBehavior(null);
            setHelpingUuid(null);
            updateState(BlotState.THROW);
            playSound(EntropySounds.ENTITY_BLOT_PREPARE_THROW, 1.0F, 1.0F);
            if (getFirstPassenger() instanceof BlotEntity carried) {
                carried.stopRiding();
                carried.updateBehavior(null);
                carried.setHelpingUuid(null);
                carried.updateState(BlotState.FLYING);
                carried.setTarget(target);
                double dx = target.getX() - carried.getX();
                double dz = target.getZ() - carried.getZ();
                double horizontal = Math.sqrt(dx * dx + dz * dz);
                double dy = target.getY(0.33333) - carried.getEyeY();
                carried.setDeltaMovement(new Vec3(dx, horizontal * 0.2 + dy, dz).normalize().scale(3.0));
            }
        }
    }

    class BlotShareTargetGoal extends Goal {
        @Override
        public boolean canUse() {
            return getTarget() != null && tickCount % 20 == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            LivingEntity target = getTarget();
            for (BlotEntity other : level().getEntitiesOfClass(BlotEntity.class, getBoundingBox().inflate(16.0))) {
                if (other != BlotEntity.this && other.getTarget() == null && other.getOwner() == getOwner()) {
                    other.setTarget(target);
                }
            }
        }
    }
}