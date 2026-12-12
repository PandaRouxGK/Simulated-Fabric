package dev.simulated_team.simulated.mixin.creative_tab_sections;

import dev.simulated_team.simulated.registrate.simulated_tab.SimulatedCreativeTab;
import dev.simulated_team.simulated.service.SimTabService;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public class CreativeModeInventoryScreenMixin {
	@Shadow private static CreativeModeTab selectedTab;

	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void simulated$render(final GuiGraphicsExtractor guiGraphics, final CallbackInfo ci) {
		if (selectedTab == SimTabService.INSTANCE.getCreativeTab()) {
			SimulatedCreativeTab.renderBanners((CreativeModeInventoryScreen) (Object) this, guiGraphics,
					guiGraphics.mouseX(), guiGraphics.mouseY());
		}
	}

}
