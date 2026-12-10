package net.entropy.particles;

import net.entropy.registry.EntropyBlocks;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class MothParticle extends SingleQuadParticle {
    private record Part(float cx, float cz, boolean wing, float side, float areaX, float areaY, float winX, float winY, float win) {}

    private static final float PX = 0.5F / 16.0F;
    private static final int MOTH_TEX = 16;
    private static final Part[] MOTH_PARTS = {
            new Part(0, 0, false, 0, 1.5F, 3.5F, 0, 0, 7),
            new Part(-2.5F, 0, true, -1, 2.0F, 10.5F, 0, 7, 7),
            new Part(2.5F, 0, true, 1, 10.0F, 10.5F, 8, 7, 7),
    };
    private static final int LUNAR_TEX = 32;
    private static final Part[] LUNAR_PARTS = {
            new Part(0, -3.0F, false, 0, 1.5F, 3.0F, 0, 0, 6),
            new Part(0, 3.0F, false, 0, 1.5F, 9.0F, 0, 6, 6),
            new Part(-3.5F, 0, true, -1, 9.0F, 6.0F, 3, 0, 12),
            new Part(3.5F, 0, true, 1, 21.0F, 6.0F, 15, 0, 12),
    };

    private final Part[] parts;
    private final int texSize;
    private final int timeOffset;
    private final float orbitSpeed;
    private final float flapSpeed;
    private final float distance;
    private final boolean spawnedInLight;
    private final BlockPos blockPos;
    private boolean markedForRemoval;

    public MothParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite, boolean lunar) {
        super(level, x, y, z, sprite);
        this.parts = lunar ? LUNAR_PARTS : MOTH_PARTS;
        this.texSize = lunar ? LUNAR_TEX : MOTH_TEX;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.lifetime = this.random.nextIntBetweenInclusive(800, 1200);
        this.timeOffset = this.random.nextInt(10000);
        this.orbitSpeed = 6.0F + 4.0F * this.random.nextFloat();
        this.flapSpeed = 0.05F + 0.3F * this.random.nextFloat();
        this.distance = 1.0F + 0.6F * this.random.nextFloat();
        this.blockPos = BlockPos.containing(x, y, z);
        BlockState state = level.getBlockState(this.blockPos);
        this.spawnedInLight = state.is(EntropyBlocks.LUMEN_LIGHT) || state.is(EntropyBlocks.MOTH_SOURCE);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.spawnedInLight && !this.markedForRemoval) {
            BlockState state = this.level.getBlockState(this.blockPos);
            if (!state.is(EntropyBlocks.LUMEN_LIGHT) && !state.is(EntropyBlocks.MOTH_SOURCE)) {
                this.markForRemoval();
                return;
            }
        }
        if (!this.markedForRemoval && !this.level.getFluidState(this.blockPos).isEmpty()) {
            this.markForRemoval();
        }
    }

    private void markForRemoval() {
        this.markedForRemoval = true;
        this.lifetime = Math.min(this.lifetime, this.age + 100);
    }

    @Override
    public void extract(QuadParticleRenderState state, Camera camera, float partialTick) {
        Vec3 cam = camera.position();
        float baseX = (float) (Mth.lerp(partialTick, this.xo, this.x) - cam.x());
        float baseY = (float) (Mth.lerp(partialTick, this.yo, this.y) - cam.y());
        float baseZ = (float) (Mth.lerp(partialTick, this.zo, this.z) - cam.z());

        float time = this.timeOffset + this.age + partialTick;
        float bob = (float) Math.sin(time * this.flapSpeed) * 45.0F * Mth.DEG_TO_RAD;
        float orbit = time * this.orbitSpeed * Mth.DEG_TO_RAD;
        Vector3f orbitPos = new Vector3f(this.distance, 0, 0).rotateZ(bob).rotateY(-orbit);
        float cx = baseX + orbitPos.x;
        float cy = baseY + orbitPos.y;
        float cz = baseZ + orbitPos.z;

        float fade = Math.min(1.0F, Math.min(this.age + partialTick, this.lifetime - this.age - partialTick) * 0.01F);
        int color = ARGB.colorFromFloat(Math.max(fade, 0.0F), 1.0F, 1.0F, 1.0F);
        int light = this.getLightCoords(partialTick);

        float yaw = -orbit + Mth.HALF_PI;
        float flap = (float) Math.sin(time * 0.9F) * 50.0F * Mth.DEG_TO_RAD;
        Quaternionf yawQ = new Quaternionf().rotationY(yaw);

        float u0 = this.sprite.getU0();
        float v0 = this.sprite.getV0();
        float du = this.sprite.getU1() - u0;
        float dv = this.sprite.getV1() - v0;

        for (Part part : this.parts) {
            float f = part.wing ? flap * part.side : 0.0F;
            float shiftX = part.winX + part.win / 2.0F - part.areaX;
            float shiftZ = part.winY + part.win / 2.0F - part.areaY;
            Vector3f local;
            if (part.wing) {
                float hinge = 0.5F * part.side;
                local = new Vector3f(part.cx - hinge + shiftX, 0, part.cz + shiftZ).rotateZ(f).add(hinge, 0, 0);
            } else {
                local = new Vector3f(part.cx + shiftX, 0, part.cz + shiftZ);
            }
            local.mul(PX);
            yawQ.transform(local);

            Quaternionf rot = new Quaternionf(yawQ).rotateZ(f).rotateX(-Mth.HALF_PI);
            float half = part.win / 2.0F * PX;
            float pu0 = u0 + du * (part.winX / this.texSize);
            float pu1 = u0 + du * ((part.winX + part.win) / this.texSize);
            float pv0 = v0 + dv * (part.winY / this.texSize);
            float pv1 = v0 + dv * ((part.winY + part.win) / this.texSize);

            state.add(Layer.TRANSLUCENT, cx + local.x, cy + local.y, cz + local.z, rot.x, rot.y, rot.z, rot.w, half, pu0, pu1, pv0, pv1, color, light);
            Quaternionf back = new Quaternionf(yawQ).rotateZ(f).rotateX(Mth.HALF_PI);
            state.add(Layer.TRANSLUCENT, cx + local.x, cy + local.y, cz + local.z, back.x, back.y, back.z, back.w, half, pu0, pu1, pv0, pv1, color, light);
        }
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public record Factory(SpriteSet sprites, boolean lunar) implements ParticleProvider<SimpleParticleType> {
        public Factory(SpriteSet sprites) {
            this(sprites, false);
        }

        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                                       double xAux, double yAux, double zAux, RandomSource random) {
            return new MothParticle(level, x, y, z, sprites.get(random), lunar);
        }
    }
}
