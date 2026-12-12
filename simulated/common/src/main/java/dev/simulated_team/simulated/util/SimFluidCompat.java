package dev.simulated_team.simulated.util;

import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;

/**
 * 26.4 removes {@code Fluid.isSame(Fluid)} because fluids no longer carry their own identity check.
 * Flowing and still fluids are separate singletons that share one source, so compare the source.
 */
public final class SimFluidCompat {
    public static boolean isSame(final Fluid first, final Fluid second) {
        return canonical(first) == canonical(second);
    }

    private static Fluid canonical(final Fluid fluid) {
        return fluid instanceof final FlowingFluid flowing ? flowing.getSource().getType() : fluid;
    }

    private SimFluidCompat() {
    }
}
