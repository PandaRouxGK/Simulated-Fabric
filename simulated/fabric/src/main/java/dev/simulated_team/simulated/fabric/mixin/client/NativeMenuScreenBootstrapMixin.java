package dev.simulated_team.simulated.fabric.mixin.client;

import dev.simulated_team.simulated.fabric.client.NativeSimMenuScreens;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.4 builds menu screens from a client registry; Simulated adds its screens to that registry. */
@Mixin(MenuScreens.class)
abstract class NativeMenuScreenBootstrapMixin {
    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void simulated$registerScreens(final WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> registry,
                                                  final CallbackInfo ci) {
        NativeSimMenuScreens.register(registry);
    }
}
