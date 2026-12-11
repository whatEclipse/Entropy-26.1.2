package net.entropy.particles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ArcParticle extends NoRenderParticle {
    private static final int LIFETIME = 20;
    private static final double SPARK_SPACING = 0.1;

    private final TextureAtlasSprite sprite;
    private final double targetX, targetY, targetZ;
    private final float arcScale;
    @Nullable
    private final Entity follow;
    private final Vec3 followStart;
    private final long seed;

    protected ArcParticle(ClientLevel level, TextureAtlasSprite sprite, double x, double y, double z,
                          double targetX, double targetY, double targetZ, float scale, @Nullable Entity follow) {
        super(level, x, y, z);
        this.sprite = sprite;
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
        this.arcScale = scale;
        this.follow = follow;
        this.followStart = follow == null ? Vec3.ZERO : follow.position();
        this.seed = level.getGameTime();
        this.lifetime = LIFETIME;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.removed || this.age % 4 == 0) return;

        Vec3 origin = new Vec3(this.x, this.y, this.z);
        if (this.follow != null) {
            origin = origin.add(this.follow.position().subtract(this.followStart));
        }
        Vec3 targetVec = new Vec3(this.targetX - this.x, this.targetY - this.y, this.targetZ - this.z).scale(1.0 / this.arcScale);
        RandomSource random = RandomSource.create(this.seed + this.age / 9);
        float[][] nodes = generateNodePositions(random, targetVec);
        int max = (int) Math.min(5.0F, this.age * 1.3F);
        int min = (int) Math.max(0.0F, 0.65F * this.age - 5.0F);
        drawLightning(origin, this.arcScale, nodes, random, 0, 0, min, max);
    }

    private void drawLightning(Vec3 base, float scale, float[][] nodes, RandomSource random, int recursiveDepth, int treeDepth, int min, int max) {
        if (recursiveDepth > 2) return;
        for (int i = 0; i < nodes.length - 1; i++) {
            float[] pos = nodes[i];
            float[] next = nodes[i + 1];
            if (treeDepth <= max && treeDepth >= min) {
                spawnSegment(base, scale, pos, next, recursiveDepth);
            }
            treeDepth++;
            if (i > 0 && i < nodes.length - 2 && random.nextFloat() < 0.4F) {
                Vec3 newTarget = new Vec3(pos[0] * 0.5 + random.nextFloat(), pos[1] * 0.5 + random.nextFloat(), pos[2] * 0.5 + random.nextFloat()).scale(5.0);
                float[][] branch = generateNodePositions(random, newTarget);
                Vec3 branchBase = base.add(pos[0] * scale, pos[1] * scale, pos[2] * scale);
                drawLightning(branchBase, scale * 0.5F, branch, random, recursiveDepth + 1, treeDepth, min, max);
            }
        }
    }

    private void spawnSegment(Vec3 base, float scale, float[] a, float[] b, int depth) {
        Vec3 from = base.add(a[0] * scale, a[1] * scale, a[2] * scale);
        Vec3 to = base.add(b[0] * scale, b[1] * scale, b[2] * scale);
        double length = from.distanceTo(to);
        int count = Math.max(1, (int) Math.ceil(length / SPARK_SPACING));
        float size = 0.09F * scale;
        for (int k = 0; k <= count; k++) {
            Vec3 p = from.lerp(to, k / (double) count);
            Minecraft.getInstance().particleEngine.add(new ArcSparkParticle(this.level, this.sprite, p.x, p.y, p.z, Math.max(0.03F, size)));
        }
    }

    private static float[][] generateNodePositions(RandomSource random, Vec3 target) {
        Vec3 perp1 = target.cross(new Vec3(1.0, 0.0, 0.0)).normalize();
        Vec3 perp2 = target.cross(perp1).normalize();
        float[][] nodes = new float[random.nextIntBetweenInclusive(6, 7)][];
        for (int i = 0; i < nodes.length; i++) {
            float progress = (float) i / nodes.length;
            float maxMovement = 1.0F / nodes.length;
            if (i == 0) {
                nodes[i] = new float[]{0.0F, 0.0F, 0.0F};
            } else if (i == nodes.length - 1) {
                nodes[i] = new float[]{(float) target.x, (float) target.y, (float) target.z};
            } else {
                Vec3 offset = perp1.scale(random.nextFloat())
                        .add(perp2.scale(random.nextFloat()))
                        .add(target.scale(progress + random.nextFloat() * maxMovement));
                nodes[i] = new float[]{(float) offset.x, (float) offset.y, (float) offset.z};
            }
        }
        return nodes;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<ArcParticleOption> {
        @Override
        public Particle createParticle(ArcParticleOption options, ClientLevel level, double x, double y, double z,
                                       double xs, double ys, double zs, RandomSource random) {
            Entity follow = options.entityId() == 0 ? null : level.getEntity(options.entityId());
            return new ArcParticle(level, sprites.first(), x, y, z, options.targetX(), options.targetY(), options.targetZ(),
                    options.scale(), follow);
        }
    }
}