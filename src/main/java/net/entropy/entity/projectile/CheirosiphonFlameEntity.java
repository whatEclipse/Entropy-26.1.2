package net.entropy.entity.projectile;

import net.entropy.registry.EntropyDamageTypes;
import net.entropy.registry.EntropyParticles;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class CheirosiphonFlameEntity extends Projectile {
    private static final int LIFETIME = 30;
    private static final int CONCENTRATED_LIFETIME = 20;
    private static final EntityDataAccessor<Boolean> CONCENTRATED =
            SynchedEntityData.defineId(CheirosiphonFlameEntity.class, EntityDataSerializers.BOOLEAN);

    public CheirosiphonFlameEntity(EntityType<? extends CheirosiphonFlameEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public void shoot(Entity user, float divergence, float speed) {
        float xRot = user.getXRot();
        float yRot = user.getYRot() + (this.random.nextFloat() - 0.5F) * divergence;
        Vec3 direction = this.calculateViewVector(xRot, yRot).normalize();
        this.setDeltaMovement(direction.scale(speed));
        this.setXRot(xRot);
        this.setYRot(yRot);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(CONCENTRATED, false);
    }

    public void setConcentrated(boolean concentrated) {
        this.entityData.set(CONCENTRATED, concentrated);
    }

    public boolean isConcentrated() {
        return this.entityData.get(CONCENTRATED);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 from = this.position();
        Vec3 velocity = this.getDeltaMovement();
        Vec3 to = from.add(velocity);

        if (this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) {
            this.discard();
            return;
        }

        this.setPos(to);
        this.setDeltaMovement(velocity.scale(this.isInWater() ? 0.8 : 0.99));

        if (this.tickCount > (this.isConcentrated() ? CONCENTRATED_LIFETIME : LIFETIME)) {
            this.discard();
            return;
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            Entity owner = this.getOwner();
            for (Entity e : serverLevel.getEntities(this, this.getBoundingBox().inflate(0.25), c -> c != owner && c instanceof LivingEntity)) {
                float damage = Math.max(1.5F, 6.0F - this.tickCount * 0.15F);
                e.hurtServer(serverLevel, EntropyDamageTypes.source(serverLevel, EntropyDamageTypes.CHEIROSIPHON, this, owner), damage);
                if (!this.isInWater()) {
                    e.igniteForSeconds(2.0F);
                }
            }
        } else {
            double conc = this.isConcentrated() ? 0.2 : 1.0;
            Vec3 speed = this.getDeltaMovement().scale(this.random.nextDouble() * conc).add(
                    this.random.nextDouble() * conc * 0.1, this.random.nextDouble() * conc * 0.1, this.random.nextDouble() * conc * 0.1);
            this.level().addParticle(EntropyParticles.ELYSIUM_FLAME,
                    this.getRandomX(1.0), this.getRandomY(), this.getRandomZ(1.0), speed.x, speed.y, speed.z);
            if (this.isInWaterOrBubble()) {
                this.level().addParticle(ParticleTypes.BUBBLE,
                        this.getRandomX(1.0), this.getRandomY(), this.getRandomZ(1.0),
                        velocityScaled(0), velocityScaled(1), velocityScaled(2));
            }
        }
    }

    private boolean isInWaterOrBubble() { return false;}

    private double velocityScaled(int axis) {
        Vec3 v = this.getDeltaMovement();
        return (axis == 0 ? v.x : axis == 1 ? v.y : v.z) * this.random.nextDouble();
    }
}
