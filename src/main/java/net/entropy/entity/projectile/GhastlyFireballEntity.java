package net.entropy.entity.projectile;

import net.entropy.registry.EntropyDamageTypes;
import net.entropy.registry.EntropyEntities;
import net.entropy.registry.EntropyItems;
import net.entropy.sounds.EntropySounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class GhastlyFireballEntity extends Fireball {
    private static final float DIRECT_HIT_DAMAGE = 16.0F;

    private int explosionPower = 1;

    public GhastlyFireballEntity(EntityType<? extends GhastlyFireballEntity> type, Level level) {
        super(type, level);
    }

    public GhastlyFireballEntity(Level level, LivingEntity owner, Vec3 movement, int explosionPower) {
        super(EntropyEntities.GHASTLY_FIREBALL, owner, movement, level);
        this.explosionPower = explosionPower;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel level) {
            level.explode(null, this.getX(), this.getY(), this.getZ(), (float) this.explosionPower, Level.ExplosionInteraction.NONE);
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

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isInvulnerableToBase(source)) {
            return false;
        }
        this.markHurt();
        Entity attacker = source.getEntity();
        if (attacker != null && this.distanceToSqr(attacker.getEyePosition()) < 9.0) {
            Vec3 look = attacker.getLookAngle();
            if (attacker instanceof ServerPlayer) {
                level.playSound(null, this.getX(), this.getY(), this.getZ(), EntropySounds.GHASTLY_FIREBALL_PARRY, SoundSource.NEUTRAL, 2.0F, 1.0F);
                level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 8, 0.2, 0.2, 0.2, 0.1);
            }
            this.setDeltaMovement(look.scale(4.0));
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
