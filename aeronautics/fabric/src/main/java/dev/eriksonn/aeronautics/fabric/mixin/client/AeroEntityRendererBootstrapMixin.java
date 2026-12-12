package dev.eriksonn.aeronautics.fabric.mixin.client;

import dev.eriksonn.aeronautics.fabric.registry.NativeAeroRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.4 builds entity renderers from a client registry; Aeronautics adds its renderers there. */
@Mixin(EntityRenderers.class)
abstract class AeroEntityRendererBootstrapMixin {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void aeronautics$registerRenderers(final WritableRegistry<EntityRendererProvider<?>> registry,
                                                      final CallbackInfo ci) {
        NativeAeroRenderers.registerEntityRenderers(registry);
    }
}
