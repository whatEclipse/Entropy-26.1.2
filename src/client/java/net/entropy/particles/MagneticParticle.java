package net.entropy.particles;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Quaternionf;

public class MagneticParticle extends SingleQuadParticle {
    private final SpriteSet sprites;
    private final float yRot;
    private final float xRot;
    private final float targetScale;
    private final float initialScale;
    private final boolean isReversed;
    private float scale;
    private float prevScale;
    private float tickAlpha;
    private float prevAlpha;

    public MagneticParticle(ClientLevel level, SpriteSet sprites, float yRot, float xRot, double x, double y, double z,
                            boolean isReversed, float initialScale, float targetScale, int lifetime) {
        super(level, x, y, z, 0.0, 0.0, 0.0, sprites.first());
        this.sprites = sprites;
        this.yRot = yRot;
        this.xRot = xRot;
        this.targetScale = targetScale;
        this.initialScale = initialScale;
        this.isReversed = isReversed;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.friction = 1.0F;
        this.lifetime = Math.max(1, lifetime);
        this.scale = isReversed ? targetScale : initialScale;
        this.prevScale = this.scale;
        this.tickAlpha = isReversed ? 0.0F : 1.0F;
        this.prevAlpha = this.tickAlpha;
        this.alpha = this.tickAlpha;
        this.setSpriteFromAge(sprites);
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);
        this.prevAlpha = this.tickAlpha;
        this.prevScale = this.scale;
        float delta = this.getDelta();
        this.scale = Mth.lerp(1.0F - delta, this.initialScale, this.targetScale);
        this.tickAlpha = delta;
    }

    private float getDelta() {
        float t = this.isReversed ? this.lifetime - this.age : this.age;
        return (float) (1.0 - Math.pow(t, 3.0) / Math.pow(this.lifetime, 3.0));
    }

    @Override
    public float getQuadSize(float partialTick) {
        return Mth.lerp(partialTick, this.prevScale, this.scale) * this.targetScale;
    }

    @Override
    protected int getLightCoords(float partialTick) {
        return 15728880;
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
        this.alpha = Mth.clamp(Mth.lerp(partialTick, this.prevAlpha, this.tickAlpha), 0.0F, 1.0F);
        this.extractRotatedQuad(state, camera, new Quaternionf().rotateY(this.yRot).rotateX(this.xRot), partialTick);
        this.extractRotatedQuad(state, camera, new Quaternionf().rotateY(this.yRot - (float) Math.PI).rotateX(-this.xRot), partialTick);
    }

    private static float yaw(double xs, double zs) {
        return (float) Mth.atan2(xs, zs);
    }

    private static float pitch(double xs, double ys, double zs) {
        return (float) Mth.atan2(ys, -Math.sqrt(xs * xs + zs * zs));
    }

    public record WaveProvider(SpriteSet sprites) implements ParticleProvider<MagneticWaveParticleOption> {
        @Override
        public Particle createParticle(MagneticWaveParticleOption options, ClientLevel level, double x, double y, double z,
                                       double xs, double ys, double zs, RandomSource random) {
            double speed = Math.sqrt(xs * xs + ys * ys + zs * zs);
            int lifetime = speed < 1.0E-6 ? 20 : (int) Math.ceil(options.distance() / speed);
            MagneticParticle particle = new MagneticParticle(level, sprites, yaw(xs, zs), pitch(xs, ys, zs), x, y, z,
                    options.isReversed(), 0.5F, options.widthScale(), lifetime);
            particle.setParticleSpeed(xs, ys, zs);
            return particle;
        }
    }

    public record PulseProvider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                                       double xs, double ys, double zs, RandomSource random) {
            MagneticParticle particle = new MagneticParticle(level, sprites, yaw(xs, zs), pitch(xs, ys, zs), x, y, z,
                    false, 0.5F, 1.75F, 25);
            particle.setParticleSpeed(xs, ys, zs);
            return particle;
        }
    }
}