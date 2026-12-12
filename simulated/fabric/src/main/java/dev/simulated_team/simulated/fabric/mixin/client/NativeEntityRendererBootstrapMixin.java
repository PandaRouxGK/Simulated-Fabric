package dev.simulated_team.simulated.fabric.mixin.client;

import dev.simulated_team.simulated.fabric.client.NativeSimEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.4 builds entity renderers from a client registry; Simulated adds its renderers to that registry. */
@Mixin(EntityRenderers.class)
abstract class NativeEntityRendererBootstrapMixin {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void simulated$registerRenderers(final WritableRegistry<EntityRendererProvider<?>> registry,
                                                    final CallbackInfo ci) {
        NativeSimEntityRenderers.register(registry);
    }
}
