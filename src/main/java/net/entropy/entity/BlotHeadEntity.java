package net.entropy.entity;

import net.entropy.blocks.InkBlock;
import net.entropy.registry.EntropyEntities;
import net.entropy.registry.EntropyItems;
import net.entropy.sounds.EntropySounds;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class BlotHeadEntity extends Entity {
    private static final EntityDataAccessor<Boolean> IGNITED = SynchedEntityData.defineId(BlotHeadEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int SPAWN_DELAY = 60;

    private int spawnTimer = SPAWN_DELAY;
    private UUID summonerUuid;

    public BlotHeadEntity(EntityType<? extends BlotHeadEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(IGNITED, false);
    }

    public boolean isIgnited() {
        return entityData.get(IGNITED);
    }

    public void ignite(Player player) {
        if (isIgnited()) return;
        entityData.set(IGNITED, true);
        summonerUuid = player != null ? player.getUUID() : null; // null = dispenser
        spawnTimer = SPAWN_DELAY;
        level().playSound(null, blockPosition(), EntropySounds.BLOCK_SKULL_SUMMON, SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isSecondaryUseActive() && stack.is(Items.FLINT_AND_STEEL) && !isIgnited()) {
            if (!level().isClientSide()) {
                ignite(player);
                stack.hurtAndBreak(1, player, hand);
            }
            return InteractionResult.SUCCESS;
        }
        return super.interact(player, hand, location);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith(Entity other) {
        return isAlive();
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(EntropyItems.BLOT_HEAD);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (isInvulnerableToBase(source) || isRemoved()) return false;
        if (level.getGameRules().get(GameRules.MOB_GRIEFING)) {
            burst(level);
        }
        discard();
        return true;
    }

    private void burst(ServerLevel level) {
        level.playSound(null, blockPosition(), EntropySounds.ENTITY_BLOT_BURST, SoundSource.NEUTRAL, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.SQUID_INK, getX(), getY() + 0.2, getZ(), 48, 0.3, 0.2, 0.3, 0.1);
        InkBlock.incrementInk(level, blockPosition());
    }

    @Override
    public void tick() {
        super.tick();
        if (!isNoGravity()) {
            setDeltaMovement(getDeltaMovement().add(0.0, -0.04, 0.0));
        }
        move(MoverType.SELF, getDeltaMovement());
        double friction = onGround() ? 0.6 : 0.98;
        setDeltaMovement(getDeltaMovement().multiply(friction, 0.98, friction));
        if (onGround() && getDeltaMovement().y < 0.0) {
            setDeltaMovement(getDeltaMovement().multiply(1.0, -0.5, 1.0));
        }

        if (isIgnited() && level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SQUID_INK, getX(), getY() + 0.4, getZ(), 2, 0.15, 0.15, 0.15, 0.01);
            if (--spawnTimer <= 0) {
                spawnBlot(serverLevel);
            }
        }
    }

    private void spawnBlot(ServerLevel level) {
        BlotEntity blot = EntropyEntities.BLOT.create(level, EntitySpawnReason.TRIGGERED);
        if (blot != null) {
            blot.setPos(getX(), getY(), getZ());
            blot.setYRot(getYRot());
            ServerPlayer summoner = summonerUuid == null ? null : level.getServer().getPlayerList().getPlayer(summonerUuid);
            if (summoner != null) blot.tame(summoner);
            blot.updateState(BlotState.SPAWN);
            level.addFreshEntity(blot);
            level.playSound(null, blockPosition(), EntropySounds.ENTITY_BLOT_CONVERT, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        discard();
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        entityData.set(IGNITED, input.getBooleanOr("ignited", false));
        spawnTimer = input.getIntOr("spawn_timer", SPAWN_DELAY);
        input.read("summoner", UUIDUtil.CODEC).ifPresent(uuid -> summonerUuid = uuid);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putBoolean("ignited", isIgnited());
        output.putInt("spawn_timer", spawnTimer);
        if (summonerUuid != null) output.store("summoner", UUIDUtil.CODEC, summonerUuid);
    }
}
