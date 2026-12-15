package net.entropy.entity.projectile;

import net.entropy.blockentities.GravitatorBlockEntity;
import net.entropy.registry.EntropyDamageTypes;
import net.entropy.registry.EntropyEntities;
import net.entropy.registry.EntropyItems;
import net.entropy.registry.EntropyParticles;
import net.entropy.sounds.EntropySounds;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class GhastlyFireballEntity extends Fireball {
    private static final float DIRECT_HIT_DAMAGE = 16.0F;
    private static final float EXPLOSION_DAMAGE_PER_POWER = 6.0F;

    private int explosionPower = 1;

    public GhastlyFireballEntity(EntityType<? extends GhastlyFireballEntity> type, Level level) {
        super(type, level);
    }

    public GhastlyFireballEntity(Level level, LivingEntity owner, Vec3 movement, int explosionPower) {
        super(EntropyEntities.GHASTLY_FIREBALL, owner, movement, level);
        this.explosionPower = explosionPower;
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(EntropyItems.GHASTLY_FIREBALL);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel level) {
            detonate(level);
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level() instanceof ServerLevel level) {
            Entity target = result.getEntity();
            Entity owner = this.getOwner();
            target.hurtServer(level, EntropyDamageTypes.source(level, EntropyDamageTypes.GHASTLY_FIREBALL, this, owner), DIRECT_HIT_DAMAGE);
        }
    }

    private void detonate(ServerLevel level) {
        double x = this.getX(), y = this.getY(), z = this.getZ();
        float radius = 1.5F + this.explosionPower;
        float maxDamage = EXPLOSION_DAMAGE_PER_POWER * this.explosionPower;
        Entity owner = this.getOwner();
        DamageSource source = EntropyDamageTypes.source(level, EntropyDamageTypes.GHASTLY_FIREBALL, this, owner);
        Vec3 center = new Vec3(x, y, z);

        AABB box = new AABB(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius);
        for (Entity e : level.getEntities(this, box)) {
            if (e instanceof GhastlyFireballEntity || e instanceof HangingEntity) continue;
            Vec3 offset = e.position().add(0.0, e.getBbHeight() * 0.5, 0.0).subtract(center);
            double dist = offset.length();
            if (dist > radius) continue;
            double falloff = 1.0 - dist / radius;

            if (e != owner) {
                e.hurtServer(level, source, (float) (maxDamage * falloff));
                e.igniteForSeconds(2.0F + 2.0F * (float) falloff);
            }
            Vec3 dir = dist < 1.0E-4 ? new Vec3(0.0, 1.0, 0.0) : offset.normalize();
            double push = 1.2 * falloff * (e == owner ? 0.5 : 1.0);
            GravitatorBlockEntity.pushEntity(new Vec3(dir.x * push, Math.max(dir.y, 0.25) * push, dir.z * push), e);
        }

        level.playSound(null, x, y, z, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.NEUTRAL, 2.0F, 0.9F);
        level.playSound(null, x, y, z, SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 1.5F, 0.6F);

        int power = this.explosionPower;
        level.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(EntropyParticles.ELYSIUM_FLAME, x, y, z, 30 * power, radius * 0.35, radius * 0.35, radius * 0.35, 0.08);
        level.sendParticles(ParticleTypes.FLAME, x, y, z, 20 * power, radius * 0.3, radius * 0.3, radius * 0.3, 0.12);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 10 * power, radius * 0.3, radius * 0.3, radius * 0.3, 0.04);
        if (power >= 3) {
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isInvulnerableToBase(source)) {
            return false;
        }
        this.markHurt();
        Entity attacker = source.getEntity();
        if (attacker != null && this.getBoundingBox().getCenter().distanceToSqr(attacker.getEyePosition()) < 36.0) {
            Vec3 velocity = attacker.getLookAngle().scale(4.0);
            if (attacker instanceof ServerPlayer) {
                level.playSound(null, this.getX(), this.getY(), this.getZ(), EntropySounds.GHASTLY_FIREBALL_PARRY, SoundSource.NEUTRAL, 2.0F, 1.0F);
                level.sendParticles(ColorParticleOption.create(ParticleTypes.FLASH, -1), this.getX(), this.getY(), this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            }
            this.setDeltaMovement(velocity);
            this.accelerationPower = velocity.length() * 0.1;
            this.setOwner(attacker);
            this.explosionPower = 3;
            return true;
        }
        return false;
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }
}
