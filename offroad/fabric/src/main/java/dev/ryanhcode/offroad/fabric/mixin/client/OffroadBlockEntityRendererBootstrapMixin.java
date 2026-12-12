package dev.ryanhcode.offroad.fabric.mixin.client;

import dev.ryanhcode.offroad.fabric.registry.NativeOffroadRenderers;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.4 builds block entity renderers from a client registry; Offroad adds its renderers there. */
@Mixin(BlockEntityRenderers.class)
abstract class OffroadBlockEntityRendererBootstrapMixin {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void offroad$registerRenderers(final WritableRegistry<BlockEntityRendererProvider<?, ?>> registry,
                                                  final CallbackInfo ci) {
        NativeOffroadRenderers.registerBlockEntityRenderers(registry);
    }
}
