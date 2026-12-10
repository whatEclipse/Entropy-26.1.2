package net.entropy.client.blot;

import java.util.function.Function;
import net.entropy.Entropy;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import com.mojang.blaze3d.pipeline.RenderPipeline;

/** Render pipeline and render type for the blot's ink dither shader (assets/entropy/shaders/core/blot.fsh). */
public final class BlotRenderTypes {
    /** Vanilla entity_cutout with the dither fragment shader; the time comes from the Globals uniform. */
    public static final RenderPipeline BLOT_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET, RenderPipelines.GLOBALS_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "pipeline/blot"))
                    .withFragmentShader(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "core/blot"))
                    .withShaderDefine("PER_FACE_LIGHTING")
                    .withSampler("Sampler1")
                    .withCull(false)
                    .build());

    private static final Function<Identifier, RenderType> BLOT = Util.memoize(texture ->
            RenderType.create("entropy_blot", RenderSetup.builder(BLOT_PIPELINE)
                    .withTexture("Sampler0", texture)
                    .useLightmap()
                    .useOverlay()
                    .createRenderSetup()));

    public static RenderType blot(Identifier texture) {
        return BLOT.apply(texture);
    }

    private BlotRenderTypes() {}
}
