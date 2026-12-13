package net.entropy.entity;

import net.entropy.blocks.CushionBlock;
import net.entropy.registry.EntropyEffects;
import net.entropy.sounds.EntropySounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class SeatEntity extends Entity {
    private BlockPos cushionPos;

    public SeatEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    public BlockPos getCushionPos() {
        return cushionPos;
    }

    public void setCushionPos(BlockPos pos) {
        this.cushionPos = pos;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        input.read("cushion_pos", BlockPos.CODEC).ifPresent(pos -> cushionPos = pos);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        if (cushionPos != null) output.store("cushion_pos", BlockPos.CODEC, cushionPos);
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger) {
        return super.getPassengerRidingPosition(passenger).add(0.0, 0.3, 0.0);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isInvisible() {
        return true;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty();
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        level().playSound(null, blockPosition(), EntropySounds.CUSHION_SEAT, SoundSource.BLOCKS, 1.0F, 0.9F);
        setOccupied(false);
        delete();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;

        Entity rider = getFirstPassenger();
        if (rider instanceof Mob mob && mob.getTarget() != null) {
            delete();
            return;
        }
        if (rider instanceof LivingEntity living && living.hasEffect(EntropyEffects.FOULNESS)) {
            delete();
            return;
        }
        if (cushionPos != null) {
            var state = level().getBlockState(cushionPos);
            if (!(state.getBlock() instanceof CushionBlock)) {
                delete();
            } else if (!state.getValue(CushionBlock.OCCUPIED)) {
                level().setBlock(cushionPos, state.setValue(CushionBlock.OCCUPIED, true), 2);
            }
        }
        if (getPassengers().isEmpty()) delete();
    }

    private void setOccupied(boolean occupied) {
        if (cushionPos != null && level().getBlockState(cushionPos).getBlock() instanceof CushionBlock) {
            level().setBlock(cushionPos, level().getBlockState(cushionPos).setValue(CushionBlock.OCCUPIED, occupied), 2);
        }
    }

    public void delete() {
        ejectPassengers();
        if (!level().isClientSide()) discard();
    }
}
