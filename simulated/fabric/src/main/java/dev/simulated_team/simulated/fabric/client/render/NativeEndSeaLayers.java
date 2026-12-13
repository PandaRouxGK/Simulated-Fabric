package dev.simulated_team.simulated.fabric.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendOp;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.textures.*;
import dev.ryanhcode.sable.sublevel.render.vanilla.PlotSectionMesh;
import dev.simulated_team.simulated.content.end_sea.EndSeaPhysicsData;
import dev.simulated_team.simulated.content.end_sea.EndSeaShadowRenderer;
import foundry.veil.api.client.render.gpu.GpuFramebuffer;
import foundry.veil.api.client.render.gpu.GpuUniformBuffer;
import foundry.veil.api.client.render.rendertype.VeilRenderType;
import foundry.veil.api.client.render.rendertype.VeilRenderTypeBuilder;
import foundry.veil.api.client.render.rendertype.layer.CullLayer;
import foundry.veil.api.client.render.shader.NativePipelineBridge;
import foundry.veil.api.client.render.shader.processor.ShaderPreProcessor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.resources.Identifier;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * The End Sea layers as ordinary level geometry: one RenderType submitted through the level's
 * submit nodes, with its shadow and sky textures bound by a native pipeline bridge.
 */
public final class NativeEndSeaLayers {
    private static final String PARAMS = "EndSeaLayerParams";
    private static final GpuUniformBuffer.Layout LAYOUT = GpuUniformBuffer.layoutBuilder()
            .field("CameraY", GpuUniformBuffer.ValueType.FLOAT)
            .field("ShadowVolumeSize", GpuUniformBuffer.ValueType.FLOAT)
            .field("StartY", GpuUniformBuffer.ValueType.FLOAT)
            .field("OriginOffsetX", GpuUniformBuffer.ValueType.FLOAT)
            .field("OriginOffsetZ", GpuUniformBuffer.ValueType.FLOAT).build();
    private static final BlendFunction ADDITIVE = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendOp.ADD,
            BlendFactor.ONE, BlendFactor.ONE, BlendOp.ADD);
    private static GpuUniformBuffer params;
    private static GpuSampler clamp, repeat;
    private static RenderType type;
    private static GpuTextureView skyView;
    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        NativePipelineBridge.register(path("end_sea_layers"), NativeEndSeaLayers::usesLayerShader,
                Map.of(PARAMS, UniformType.UNIFORM_BUFFER,
                        "Sampler0", UniformType.COMBINED_IMAGE_SAMPLER,
                        "Sampler1", UniformType.COMBINED_IMAGE_SAMPLER,
                        "Sampler2", UniformType.COMBINED_IMAGE_SAMPLER),
                () -> ShaderPreProcessor.NOOP, NativeEndSeaLayers::bindings);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> close());
    }

    private static boolean usesLayerShader(RenderPipeline pipeline) {
        return pipeline.getShaders().values().stream().anyMatch(id -> id.equals(path("native/end_sea_layers")));
    }

    public static RenderType type() {
        if (type == null) {
            type = VeilRenderType.create("simulated:end_sea_layers", DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
                    PrimitiveTopology.QUADS, RenderType.TRANSIENT_BUFFER_SIZE, false, false, false,
                    new VeilRenderTypeBuilder().shaderState(path("native/end_sea_layers"), false)
                            .depthTestState(CompareOp.GREATER_THAN_OR_EQUAL).outputState(null)
                            .transparencyState(Optional.of(ADDITIVE)).cullState(CullLayer.CullFace.NONE)
                            .writeMaskState(true, false).create());
        }
        return type;
    }

    /** Uploads the layer parameters; runs at {@code LevelRenderer.render} HEAD, outside any frame pass. */
    public static void prepare(LevelRenderState state) {
        if (!registered) return;
        if (params == null) params = new GpuUniformBuffer(RenderSystem.getDevice(), "End Sea layer params", LAYOUT);
        var level = Minecraft.getInstance().level;
        var physics = level == null ? null : EndSeaPhysicsData.of(level);
        var camera = state.cameraRenderState;
        params.setFloat("CameraY", camera == null ? 0 : (float) camera.pos.y);
        params.setFloat("ShadowVolumeSize", EndSeaShadowRenderer.SHADOW_VOLUME_RADIUS);
        params.setFloat("StartY", physics == null ? 0 : (float) physics.startY());
        // The shadow map is centred on the floor of the camera position; the layer vertices are camera relative.
        params.setFloat("OriginOffsetX", camera == null ? 0 : (float) (camera.pos.x - Math.floor(camera.pos.x)));
        params.setFloat("OriginOffsetZ", camera == null ? 0 : (float) (camera.pos.z - Math.floor(camera.pos.z)));
        var encoder = RenderSystem.getDevice().createCommandEncoder();
        params.upload(encoder);
        encoder.submit();
        // Loading the portal texture needs a command too, so it happens here and never inside the pass.
        skyView = Minecraft.getInstance().getTextureManager()
                .getTexture(AbstractEndPortalRenderer.END_PORTAL_LOCATION).textureView();
    }

    private static NativePipelineBridge.Bindings bindings(RenderPipeline pipeline) {
        final GpuFramebuffer shadows = EndSeaShadowRenderer.getShadowsFramebuffer();
        if (shadows == null || params == null || skyView == null) return new NativePipelineBridge.Bindings(Map.of(), Map.of());
        if (clamp == null) {
            final var device = RenderSystem.getDevice();
            clamp = device.createSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE,
                    FilterMode.NEAREST, FilterMode.NEAREST, 1, OptionalDouble.empty());
            repeat = device.createSampler(AddressMode.REPEAT, AddressMode.REPEAT,
                    FilterMode.NEAREST, FilterMode.NEAREST, 1, OptionalDouble.empty());
        }
        final GpuBufferSlice slice = params.buffer().slice();
        return new NativePipelineBridge.Bindings(Map.of(PARAMS, slice), Map.of(
                "Sampler0", new NativePipelineBridge.Texture(skyView, repeat),
                "Sampler1", new NativePipelineBridge.Texture(shadows.depth().view(), clamp),
                "Sampler2", new NativePipelineBridge.Texture(shadows.color(0).view(), clamp)));
    }


    public static void close() {
        if (params != null) { params.close(); params = null; }
        if (clamp != null) { clamp.close(); clamp = null; }
        if (repeat != null) { repeat.close(); repeat = null; }
    }

    private static Identifier path(String name) { return Identifier.fromNamespaceAndPath("simulated", name); }
    private NativeEndSeaLayers() {}
}
