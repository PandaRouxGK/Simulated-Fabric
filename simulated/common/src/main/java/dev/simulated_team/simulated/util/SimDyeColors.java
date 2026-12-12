package dev.simulated_team.simulated.util;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.material.MapColor;

/**
 * 26.4 makes dye colors data driven and drops {@code DyeColor.getTextColor()}. The sign text palette
 * keeps the same sixteen values, so this table restores the exact colors the ported code relied on
 * without making server code load a client-only sign renderer.
 */
public final class SimDyeColors {
    /** Bright text colors, indexed by {@link DyeColor#getId()}. */
    private static final int[] TEXT_COLORS = {
            16777215, 16738335, 16711935, 10141901, 16755200, 8439583, 16738740, 8421504,
            12698049, 65535, 8388736, 255, 9127187, 65280, 16711680, 0
    };

    /** The vanilla default map color of each dye, in the same registry order as the dye ids. */
    public static MapColor mapColor(final DyeColor color) {
        return MapColor.DYE_TO_DEFAULT_COLOR.asList().get(color.getId());
    }

    public static int textColor(final DyeColor color) {
        return TEXT_COLORS[color.getId()];
    }

    private SimDyeColors() {
    }
}
