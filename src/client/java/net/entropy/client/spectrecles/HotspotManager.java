package net.entropy.client.spectrecles;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.entropy.particles.EntropyParticles;
import net.entropy.registry.EntropyItems;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.item.Item;


public final class HotspotManager {
    private static final int MAX_AGE = 200;
    private static final Long2LongMap FOREBODING = new Long2LongOpenHashMap();
    private static final Long2LongMap BEHAVIOURAL = new Long2LongOpenHashMap();
    private static long ticks;

    private HotspotManager() {}

    public static void tick(Minecraft mc) {
        if (mc.isPaused()) return;
        ticks++;
        if (mc.level == null || mc.player == null) {
            FOREBODING.clear();
            BEHAVIOURAL.clear();
            return;
        }
        Item current = SpectreclesHelper.isFirstPerson() ? SpectreclesHelper.activeLensItem() : null;
        if (current != EntropyItems.FOREBODING_LENS) FOREBODING.clear();
        if (current != EntropyItems.BEHAVIOURAL_LENS) BEHAVIOURAL.clear();
        emit(mc, FOREBODING, EntropyParticles.HOTSPOT_RING_FOREBODING, EntropyParticles.HOTSPOT_BUBBLE_FOREBODING);
        emit(mc, BEHAVIOURAL, EntropyParticles.HOTSPOT_RING_BEHAVIOURAL, EntropyParticles.HOTSPOT_BUBBLE_BEHAVIOURAL);
    }

    private static void emit(Minecraft mc, Long2LongMap map, SimpleParticleType ring, SimpleParticleType bubble) {
        map.long2LongEntrySet().removeIf(e -> ticks - e.getLongValue() >= MAX_AGE);
        var random = mc.level.getRandom();
        for (Long2LongMap.Entry entry : map.long2LongEntrySet()) {
            long age = ticks - entry.getLongValue();
            BlockPos pos = BlockPos.of(entry.getLongKey());
            double x = pos.getX() + 0.5, y = pos.getY() + 0.025, z = pos.getZ() + 0.5;
            if (age % 12 == 0) {
                mc.level.addParticle(ring, x, y, z, 0.0, 0.0, 0.0);
            }
            if (random.nextFloat() < 0.25F) {
                mc.level.addParticle(bubble, x, y, z, random.nextGaussian() * 0.01, 0.05, random.nextGaussian() * 0.01);
            }
        }
    }

    public static void addHotspot(Minecraft mc, boolean foreboding, BlockPos pos) {
        if (mc.level == null || !SpectreclesHelper.isFirstPerson()) return;
        Long2LongMap map = foreboding ? FOREBODING : BEHAVIOURAL;
        long key = pos.asLong();
        if (map.containsKey(key)) return;
        map.put(key, ticks);
    }
}
