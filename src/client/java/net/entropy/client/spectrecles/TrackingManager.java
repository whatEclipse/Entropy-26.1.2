package net.entropy.client.spectrecles;

import it.unimi.dsi.fastutil.ints.Int2LongMap;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.entropy.particles.EntropyParticles;
import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class TrackingManager {
    private static final int MAX_FOOTSTEP_AGE = 600;
    private static final int MAX_TARGET_TIME = 1200;

    public record FootstepData(long spawnedTime, boolean invisible, Vec3 pos) {}

    private static final List<FootstepData> FOOTSTEPS = new ArrayList<>();
    private static final Int2LongMap TRACKED = new Int2LongOpenHashMap();
    private static long ticks;
    private static boolean wasUsingLens;

    private TrackingManager() {}

    public static void init() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && !player.isSpectator() && entity.isAttackable()
                    && (player.getAbilities().invulnerable || !entity.isInvulnerable())) {
                TRACKED.put(entity.getId(), ticks);
            }
            return InteractionResult.PASS;
        });
    }

    public static void tick(Minecraft mc) {
        if (mc.isPaused()) return;
        ticks++;
        if (mc.level == null) {
            FOOTSTEPS.clear();
            TRACKED.clear();
            wasUsingLens = false;
            return;
        }
        FOOTSTEPS.removeIf(f -> ticks - f.spawnedTime() >= MAX_FOOTSTEP_AGE);

        IntList toRemove = new IntArrayList();
        TRACKED.int2LongEntrySet().forEach(e -> {
            int id = e.getIntKey();
            if (ticks - e.getLongValue() >= MAX_TARGET_TIME) {
                toRemove.add(id);
                return;
            }
            Entity entity = mc.level.getEntity(id);
            if (entity == null || !entity.isAlive() || entity.isSpectator()) {
                toRemove.add(id);
            } else if (!entity.isInvisible()) {
                addFootstep(mc, entity);
            }
        });
        toRemove.forEach(TRACKED::remove);

        boolean using = SpectreclesHelper.isPlayerUsingLens(EntropyItems.TRACKING_LENS);
        if (using && !wasUsingLens) {
            FOOTSTEPS.forEach(f -> displayParticle(mc, f));
        }
        wasUsingLens = using;
    }

    private static void addFootstep(Minecraft mc, Entity entity) {
        if (!entity.onGround() || entity.tickCount % 6 != 0
                || entity.getDeltaMovement().horizontalDistanceSqr() <= 0.001) return;
        double yaw = Math.toRadians(entity.getYRot());
        double offsetX = Math.cos(yaw) * 0.4 * entity.getBbWidth();
        double offsetZ = Math.sin(yaw) * 0.4 * entity.getBbWidth();
        if (entity.tickCount % 12 == 0) {
            offsetX = -offsetX;
            offsetZ = -offsetZ;
        }
        FootstepData data = new FootstepData(ticks, entity.isInvisible(),
                entity.position().add(offsetX, 0.025, offsetZ));
        FOOTSTEPS.add(data);
        if (SpectreclesHelper.isPlayerUsingLens(EntropyItems.TRACKING_LENS)) {
            displayParticle(mc, data);
        }
    }

    private static void displayParticle(Minecraft mc, FootstepData data) {
        int maxAge = (int) (MAX_FOOTSTEP_AGE - ticks + data.spawnedTime());
        if (maxAge <= 0) return;
        mc.level.addParticle(data.invisible() ? EntropyParticles.TRACKING_FOOTSTEP_INVISIBLE
                        : EntropyParticles.TRACKING_FOOTSTEP_TARGET,
                data.pos().x, data.pos().y, data.pos().z, maxAge, 0.0, 0.0);
    }
}
