package dev.eriksonn.aeronautics.fabric.mixin;

import dev.eriksonn.aeronautics.fabric.fluid.LevititeFluidPhysics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(Entity.class)
abstract class LevititeEntityMixin {
    // 26.4 tracks every fluid the entity meets, so the blend needs no extra fluid tag registration.
    @Shadow @Final private EntityFluidInteraction fluidInteraction;
    @Inject(method = "updateFluidInteraction", at = @At("RETURN"))
    private void aeronautics$blendCurrent(CallbackInfoReturnable<Boolean> callback) {
        final var entity = (Entity) (Object) this;
        if (entity.isPushedByFluid()) fluidInteraction.applyCurrentsTo(entity);
    }
    @Inject(method = "isInLiquid", at = @At("RETURN"), cancellable = true)
    private void aeronautics$inBlend(CallbackInfoReturnable<Boolean> callback) {
        if (fluidInteraction.isInFluid(LevititeFluidPhysics.BLEND)) callback.setReturnValue(true);
    }
    @Inject(method = "updateSwimming", at = @At("HEAD"), cancellable = true)
    private void aeronautics$cannotSwimInBlend(CallbackInfo callback) {
        if (!fluidInteraction.isInFluid(LevititeFluidPhysics.BLEND)) return;
        ((Entity) (Object) this).setSwimming(false);
        callback.cancel();
    }
}
