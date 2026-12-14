package einstein.subtle_effects.init;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.ParticleRenderPipelineVariant;

import java.util.function.Function;


public class ModPipelines {

    private static final BlendFunction ALPHA_BLEND = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);

    // 26.4: vanilla builds particle pipelines from a variant, one per OIT stage (a null stage means OIT is off).
    // Adding the variants to the vanilla list lets them be precompiled, as the 26.3 RenderPipelines.register calls did.
    private static final ParticleRenderPipelineVariant CUSTOM_TRANSLUCENT_PARTICLE = register(new ParticleRenderPipelineVariant(
            "subtle_effects_entity_particle_translucent",
            new ColorTargetState(BlendFunction.TRANSLUCENT),
            DepthStencilState.DEFAULT,
            true,
            false
    ));

    private static final ParticleRenderPipelineVariant BLENDED = register(new ParticleRenderPipelineVariant(
            "subtle_effects_alpha_blend",
            new ColorTargetState(ALPHA_BLEND),
            new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false),
            false,
            true
    ));

    public static final Function<OitStage, RenderPipeline> CUSTOM_TRANSLUCENT_PARTICLE_PIPELINE = stage ->
            RenderPipelines.particle(new RenderPipelines.ParticleParameters(CUSTOM_TRANSLUCENT_PARTICLE, stage));

    // With OIT on, 26.3 drew this layer with the same OIT pipelines as the custom translucent one (OIT_PARTICLE)
    public static final Function<OitStage, RenderPipeline> BLENDED_PIPELINE = stage -> stage == null
            ? RenderPipelines.particle(new RenderPipelines.ParticleParameters(BLENDED, null))
            : CUSTOM_TRANSLUCENT_PARTICLE_PIPELINE.apply(stage);

    public static void init() {
    }

    private static ParticleRenderPipelineVariant register(ParticleRenderPipelineVariant variant) {
        return ParticleRenderPipelineVariant.VALUES.add(variant);
    }
}
