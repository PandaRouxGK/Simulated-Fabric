package dev.simulated_team.simulated.fabric.mixin.client;

import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import dev.simulated_team.simulated.content.end_sea.EndSeaShadowRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps one tail hook for the End Sea passes; both are disabled on 26.4, see EndSeaShadowRenderer. */
@Mixin(LevelRenderer.class)
public class NativeEndSeaTailMixin {
    @Inject(method = "render", at = @At("RETURN"))
    private void simulated$endSeaShadowTail(final GraphicsResourceAllocator allocator, final boolean renderBlockOutline,
                                           final CameraRenderState camera, final GpuBufferSlice fog,
                                           final boolean shouldRenderBlockOutline, final CallbackInfo ci) {
        dev.simulated_team.simulated.content.end_sea.EndSeaRenderer.renderPending();
        EndSeaShadowRenderer.renderPendingShadowMap();
    }
}
