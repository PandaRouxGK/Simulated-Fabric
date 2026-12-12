package dev.simulated_team.simulated.mixin.creative_tab_sections;

import dev.simulated_team.simulated.fabric.registry.NativeItemCatalog;
import dev.simulated_team.simulated.index.SimResourceManagers;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 26.4 builds container tooltips in the shared {@link Screen#getTooltipFromItem} helper, so the
 * section banner is added there for the items that belong to a Simulated section.
 */
@Mixin(Screen.class)
public class ScreenTooltipMixin {
    @Inject(method = "getTooltipFromItem", at = @At("RETURN"), cancellable = true)
    private static void simulated$sectionTooltip(final Minecraft minecraft, final ItemStack stack,
                                                 final CallbackInfoReturnable<List<Component>> result) {
        final var sectionId = NativeItemCatalog.sectionOf(stack.getItem());
        if (sectionId == null) return;
        final var section = SimResourceManagers.SIMULATED_SECTION.get(sectionId);
        if (section == null) return;
        final var lines = new java.util.ArrayList<>(result.getReturnValue());
        lines.add(Math.min(1, lines.size()), section.title().text().copy().withStyle(ChatFormatting.BLUE));
        result.setReturnValue(lines);
    }
}
