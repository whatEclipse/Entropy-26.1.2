package net.entropy.particles;

import net.entropy.Entropy;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

public class EntropyParticles {

    public static final Map<SimpleParticleType, Identifier> PARTICLES = new LinkedHashMap<>();

    public static final SimpleParticleType BLOOD_BUBBLE = create("blood_bubble", FabricParticleTypes.simple(true));

    public static final SimpleParticleType BLOOD_BUBBLE_SPLATTER = create("blood_bubble_splatter", FabricParticleTypes.simple(true));

    public static final SimpleParticleType WARDING_FLAME = create("warding_flame", FabricParticleTypes.simple());
    public static final SimpleParticleType CURSED_FLAME = create("cursed_flame", FabricParticleTypes.simple());
    public static final SimpleParticleType MOTH = create("moth", FabricParticleTypes.simple());
    public static final SimpleParticleType LUNAR_MOTH = create("lunar_moth", FabricParticleTypes.simple());
    public static final SimpleParticleType LUMEN_LIGHT_SPECK = create("lumen_light_speck", FabricParticleTypes.simple());

    public static final SimpleParticleType FALLING_INK = create("falling_ink", FabricParticleTypes.simple());
    public static final SimpleParticleType INK_SPLAT = create("ink_splat", FabricParticleTypes.simple());

    public static final SimpleParticleType HOTSPOT_RING_FOREBODING = create("foreboding_hotspot_ring", FabricParticleTypes.simple());
    public static final SimpleParticleType HOTSPOT_RING_BEHAVIOURAL = create("behavioural_hotspot_ring", FabricParticleTypes.simple());
    public static final SimpleParticleType HOTSPOT_BUBBLE_FOREBODING = create("foreboding_hotspot_bubble", FabricParticleTypes.simple());
    public static final SimpleParticleType HOTSPOT_BUBBLE_BEHAVIOURAL = create("behavioural_hotspot_bubble", FabricParticleTypes.simple());
    public static final SimpleParticleType TRACKING_FOOTSTEP_TARGET = create("tracking_footstep_target", FabricParticleTypes.simple());
    public static final SimpleParticleType TRACKING_FOOTSTEP_INVISIBLE = create("tracking_footstep_invisible", FabricParticleTypes.simple());

    public static final SimpleParticleType STUN = FabricParticleTypes.simple();

    private static SimpleParticleType create(String name, SimpleParticleType particle) {
        PARTICLES.put(particle, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name));
        return particle;
    }

    public static void initialize() {
        PARTICLES.forEach((particle, id) -> Registry.register(BuiltInRegistries.PARTICLE_TYPE, id, particle));
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "stun"), STUN);
    }
}