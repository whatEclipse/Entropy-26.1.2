package net.entropy.blockentities;

import net.entropy.blocks.machine.BeaconPowered;
import net.entropy.particles.MagneticWaveParticleOption;
import net.entropy.registry.EntropyBlockEntities;
import net.entropy.registry.EntropyBlockExtras;
import net.entropy.registry.EntropyBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class GravitatorBlockEntity extends BlockEntity implements BeaconPowered {
    private static final double[] STRENGTH_BY_POWER = {0.0, 0.04, 0.08, 0.16, 0.2};
    private static final int[] REACH_BY_POWER = {0, 5, 10, 12, 16};
    private static final int[] WIDTH_BY_POWER = {0, 1, 1, 3, 4};
    private static final float[] PARTICLE_WIDTH_BY_POWER = {0.0F, 1.0F, 1.0F, 1.5F, 2.5F};

    private int beaconPower;

    public GravitatorBlockEntity(BlockPos pos, BlockState state) {
        super(EntropyBlockEntities.GRAVITATOR, pos, state);
    }

    @Override
    public int getBeaconPower() {
        return beaconPower;
    }

    @Override
    public void setBeaconPower(int power) {
        this.beaconPower = power;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GravitatorBlockEntity be, boolean pushesOutwards) {
        state = ElysiumMachineBlock.refreshPower(level, pos, state, be);
        int power = state.getValue(ElysiumMachineBlock.ELYSIUM_POWER);
        if (power < 1) return;

        Direction facing = state.getValue(ElysiumMachineBlock.FACING);
        Vec3 dir = new Vec3(facing.getStepX(), facing.getStepY(), facing.getStepZ());

        if (level.isClientSide()) {
            if (level.getGameTime() % 12 == 0) {
                Vec3 particlePos = Vec3.atCenterOf(pos).add(dir.scale(pushesOutwards ? 0.5 : REACH_BY_POWER[power]));
                Vec3 particleVel = dir.scale((pushesOutwards ? 1.0 : -1.0) * 0.3 * (power * 0.5));
                level.addParticle(new MagneticWaveParticleOption(!pushesOutwards, REACH_BY_POWER[power] - 0.5F, PARTICLE_WIDTH_BY_POWER[power]),
                        particlePos.x, particlePos.y, particlePos.z, particleVel.x, particleVel.y, particleVel.z);
            }
            return;
        }

        Vec3 targetVel = dir.scale(pushesOutwards ? STRENGTH_BY_POWER[power] : -STRENGTH_BY_POWER[power]);
        double reachSq = (double) REACH_BY_POWER[power] * REACH_BY_POWER[power];
        Vec3 centre = Vec3.atCenterOf(pos);
        for (Entity entity : level.getEntities((Entity) null, getAABB(pos, facing, power), e -> !isImmune(e))) {
            double falloff = Math.max(0.0, 1.0 - entity.distanceToSqr(centre) / reachSq);
            pushEntity(targetVel.scale(falloff), entity);
        }
    }

    public static void pushEntity(Vec3 targetVel, Entity entity) {
        if (entity.isPassenger()) return;
        double mass = getMass(entity);
        double magnetism = getMagnetism(entity);
        Vec3 scaled = targetVel.scale(mass == 0.0 ? magnetism : magnetism / mass);
        entity.push(scaled.x, scaled.y, scaled.z);
        if (targetVel.y >= 0.0) {
            entity.resetFallDistance();
        }
        if (entity instanceof ServerPlayer player) {
            player.connection.send(new ClientboundSetEntityMotionPacket(player));
        }
    }

    private static boolean isImmune(Entity entity) {
        return entity.isSpectator()
                || entity instanceof Player player && player.getAbilities().instabuild
                || entity instanceof HangingEntity;
    }

    private static double getMass(Entity entity) {
        double passengerMass = 0.0;
        for (Entity passenger : entity.getPassengers()) {
            passengerMass += getMass(passenger);
        }
        return passengerMass + Math.max(entity.getBbHeight(), 1.0) * Math.max(entity.getBbWidth(), 1.0)
                / (EntityType.PLAYER.getHeight() * EntityType.PLAYER.getWidth());
    }

    private static double getMagnetism(Entity entity) {
        double passengerMagnetism = 0.0;
        for (Entity passenger : entity.getPassengers()) {
            passengerMagnetism += getMagnetism(passenger);
        }
        double entityMagnetism = EntropyBlockExtras.entityMagnetism(entity.getType());
        double itemMagnetism = EntropyBlockExtras.getItemForEntity(entity).map(EntropyBlockExtras::itemMagnetism).orElse(0.0);
        double armourMagnetism = entity instanceof LivingEntity living ? EntropyBlockExtras.armourMagnetism(living) : 0.0;
        return passengerMagnetism + entityMagnetism + itemMagnetism + armourMagnetism;
    }

    private static AABB getAABB(BlockPos pos, Direction pointing, int power) {
        int width = WIDTH_BY_POWER[power];
        int length = REACH_BY_POWER[power];
        double[] dims = {
                pointing.getStepX() == 0 ? width : length,
                pointing.getStepY() == 0 ? width : length,
                pointing.getStepZ() == 0 ? width : length};
        double shift = length / 2.0 + 0.5;
        Vec3 centre = Vec3.atCenterOf(pos).add(pointing.getStepX() * shift, pointing.getStepY() * shift, pointing.getStepZ() * shift);
        return AABB.ofSize(centre, dims[0], dims[1], dims[2]);
    }
}
