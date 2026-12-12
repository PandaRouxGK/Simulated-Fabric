package dev.simulated_team.simulated.fabric.mixin.client;

import dev.simulated_team.simulated.fabric.registry.NativeBlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.4 builds block entity renderers from a client registry; Simulated adds its renderers to that registry. */
@Mixin(BlockEntityRenderers.class)
abstract class NativeBlockEntityRendererBootstrapMixin {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void simulated$registerRenderers(final WritableRegistry<BlockEntityRendererProvider<?, ?>> registry,
                                                    final CallbackInfo ci) {
        NativeBlockEntityRenderers.register(registry);
    }
}
