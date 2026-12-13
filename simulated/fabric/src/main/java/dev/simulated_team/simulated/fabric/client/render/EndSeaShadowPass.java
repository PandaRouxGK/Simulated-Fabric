package dev.simulated_team.simulated.fabric.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.pipeline.*;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import foundry.veil.api.client.render.gpu.*;
import foundry.veil.api.client.render.vertex.VertexArray;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * Depth and cutout strength of the extracted plot terrain into the End Sea shadow map.
 * Mirrors Sable's own sky shadow pass: one offscreen pass, no {@code RenderBuffers.endFrame} fences.
 */
public final class EndSeaShadowPass implements AutoCloseable {
    private static final String TRANSFORMS = "EndSeaShadowTransforms";
    private final GpuShaderProgram program;

    public EndSeaShadowPass(final GpuDevice device, final GpuShaderSource sources) {
        final var shader = Identifier.fromNamespaceAndPath("simulated", "native/end_sea_shadow");
        final var pipeline = RenderPipeline.builder()
                .withLocation(Identifier.fromNamespaceAndPath("simulated", "pipeline/end_sea_shadow"))
                .withVertexShader(shader).withFragmentShader(shader)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR).withPrimitiveTopology(PrimitiveTopology.QUADS)
                // Reversed depth: the clear is 0 (far), so nearer fragments must pass with GREATER.
                .withCull(false).withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
                .withBindGroupLayout(BindGroupLayout.builder().withUniform(TRANSFORMS, UniformType.UNIFORM_BUFFER)
                        .withUniform("Sampler0", UniformType.COMBINED_IMAGE_SAMPLER).build())
                .withColorTargetState(new ColorTargetState(java.util.Optional.empty(), ColorTargetState.WRITE_ALL)).build();
        this.program = new GpuShaderProgram(device, pipeline, sources, Runnable::run);
        this.program.createUniformBlock(TRANSFORMS, GpuUniformBuffer.layoutBuilder()
                .field("ProjMat", GpuUniformBuffer.ValueType.MAT4)
                .field("ModelViewMat", GpuUniformBuffer.ValueType.MAT4)
                .field("Range", GpuUniformBuffer.ValueType.FLOAT).build());
    }

    public record Input(VertexArray.Draw mesh, Matrix4fc modelView) {
        public Input { modelView = new Matrix4f(modelView); }
    }

    /** The caller keeps the lease and meshes alive through {@code encoder.submit()}. */
    public GpuShaderProgram.Lease render(final CommandEncoder encoder, final GpuFramebuffer target,
                                         final Matrix4fc projection, final float range, final List<Input> inputs,
                                         final GpuTextureView atlas, final GpuSampler sampler) {
        final var lease = this.program.retain();
        try {
            this.program.setTexture("Sampler0", atlas, sampler);
            final var textures = this.program.snapshotTextures();
            final List<Map<String, com.mojang.renderpearl.api.buffers.GpuBufferSlice>> bindings = new ArrayList<>();
            final var transforms = this.program.getUniformBlock(TRANSFORMS);
            transforms.setMatrix("ProjMat", projection);
            transforms.setFloat("Range", range);
            for (final var input : inputs) {
                input.mesh.validatePipeline(this.program.definition());
                transforms.setMatrix("ModelViewMat", input.modelView);
                bindings.add(this.program.prepareUniformSnapshots(encoder, this.program.snapshotOwnedUniforms()));
            }
            try (final var pass = target.beginPass(encoder, List.of(java.util.Optional.of(new org.joml.Vector4f(0))), OptionalDouble.of(0))) {
                for (int i = 0; i < inputs.size(); i++) {
                    this.program.bind(pass, bindings.get(i), textures);
                    inputs.get(i).mesh.draw(pass);
                }
            }
            return lease;
        } catch (final RuntimeException | Error failure) { lease.close(); throw failure; }
    }

    @Override public void close() { this.program.close(); }
}
