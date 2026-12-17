package dk.nydt.mecraftplus.shared.friends;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/**
 * Tegner som en normal spiller, men rykker alle dybder lige langt frem, så modellen kommer foran
 * væggen. Delenes indbyrdes rækkefølge og lyset er derfor uændret.
 */
public final class SeeThroughTypes {
  private static final Map<Identifier, RenderType> TYPES = new HashMap<>();
  private static RenderPipeline pipeline;

  /** Bestillingen og resultatet, som MixinRenderTypeFactory bruger. */
  public static RenderSetup pending;
  public static RenderType created;
  private static boolean failed;

  private SeeThroughTypes() {}

  /** Null, hvis tegnemåden ikke kan laves; så tegnes spilleren bare som normalt. */
  public static RenderType of(Identifier texture) {
    RenderType type = TYPES.get(texture);
    if (type != null || failed) return type;
    try {
      created = null;
      pending = RenderSetup.builder(pipeline())
          .withTexture("Sampler0", texture)
          .useLightmap()
          .useOverlay()
          .createRenderSetup();
      RenderTypes.lines().toString();
      type = created;
    } catch (Throwable error) {
      error.printStackTrace();
    }
    pending = null;
    if (type == null) failed = true;
    else TYPES.put(texture, type);
    return type;
  }

  private static RenderPipeline pipeline() {
    if (pipeline == null) {
      // Samme opsætning som spillets ENTITY_CUTOUT_NO_CULL plus dybdeforskydningen.
      pipeline = RenderPipeline.builder()
          .withLocation("pipeline/mecraftplus_see_through")
          .withVertexShader("core/entity")
          .withFragmentShader("core/entity")
          .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
          .withUniform("Projection", UniformType.UNIFORM_BUFFER)
          .withUniform("Fog", UniformType.UNIFORM_BUFFER)
          .withUniform("Lighting", UniformType.UNIFORM_BUFFER)
          .withSampler("Sampler0")
          .withSampler("Sampler2")
          .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS)
          .withShaderDefine("ALPHA_CUTOUT", 0.1f)
          .withShaderDefine("PER_FACE_LIGHTING")
          .withSampler("Sampler1")
          .withCull(false)
          .withDepthBias(-1.0f, -3_000_000.0f)
          .build();
    }
    return pipeline;
  }
}
