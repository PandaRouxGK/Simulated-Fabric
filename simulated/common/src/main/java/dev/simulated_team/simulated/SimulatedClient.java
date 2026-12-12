package dev.simulated_team.simulated;

import dev.simulated_team.simulated.client.BlockPropertiesTooltip;
import dev.simulated_team.simulated.content.end_sea.EndSeaFadeTransformer;
import dev.simulated_team.simulated.content.end_sea.EndSeaShadowRenderer;
import dev.simulated_team.simulated.content.items.merging_glue.MergingGlueItemHandler;
import dev.simulated_team.simulated.content.items.plunger_launcher.PlungerLauncherItemRenderer;
import dev.simulated_team.simulated.content.physics_staff.PhysicsStaffClientHandler;
import dev.simulated_team.simulated.events.SimulatedCommonClientEvents;
import dev.simulated_team.simulated.index.SimPartialModels;
import dev.simulated_team.simulated.index.SimRenderTypes;
import dev.simulated_team.simulated.index.SimResourceManagers;
import dev.simulated_team.simulated.index.ponder.SimPonderPlugin;
import foundry.veil.api.event.VeilRenderLevelStageEvent;
import foundry.veil.platform.VeilEventPlatform;
import net.createmod.ponder.foundation.PonderIndex;

public class SimulatedClient {

    public static final PhysicsStaffClientHandler PHYSICS_STAFF_CLIENT_HANDLER = new PhysicsStaffClientHandler();
    public static PlungerLauncherItemRenderer.RenderHandler PLUNGER_LAUNCHER_RENDER_HANDLER = new PlungerLauncherItemRenderer.RenderHandler();
	public static final MergingGlueItemHandler MERGING_GLUE_ITEM_HANDLER = new MergingGlueItemHandler();

    public static void init() {
        // Entity renderers, block entity renderers and menu screens join the 26.4 client registries in
        // NativeEntityRendererBootstrapMixin, NativeBlockEntityRendererBootstrapMixin and NativeMenuScreenBootstrapMixin.
        dev.simulated_team.simulated.content.items.plunger_launcher.PlungerLauncherItem.CLIENT_SHOT =
                hand -> PLUNGER_LAUNCHER_RENDER_HANDLER.dontAnimateItem(hand);
        dev.simulated_team.simulated.fabric.client.NativeSimWorldShaderBindings.register();
        dev.simulated_team.simulated.util.SimpleSubLevelGroupRenderer.register();
        dev.simulated_team.simulated.fabric.client.render.NativeDiagramPass.register();
        dev.simulated_team.simulated.fabric.client.NativeSimClientEvents.register();
        dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.LinkedTypewriterItemBindHandler.register();
        dev.simulated_team.simulated.fabric.client.NativeAssistedPlacementClient.register();
        dev.simulated_team.simulated.fabric.client.NativeSimParticles.register();
        dev.simulated_team.simulated.index.SimSpriteShifts.init();
        SimPartialModels.init();
        dev.simulated_team.simulated.fabric.client.NativeSimAnimatedItems.register();
        dev.simulated_team.simulated.fabric.registry.NativeCatalogClient.register();
        BlockPropertiesTooltip.init();
        SimResourceManagers.init();

        PonderIndex.addPlugin(new SimPonderPlugin());

        EndSeaShadowRenderer.register();
        VeilEventPlatform.INSTANCE.onVeilRenderLevelStage(dev.simulated_team.simulated.content.end_sea.EndSeaRenderer::render);
        VeilEventPlatform.INSTANCE.onVeilRenderLevelStage(dev.simulated_team.simulated.content.end_sea.EndSeaRenderer::render);

        dev.simulated_team.simulated.fabric.client.NativeEndSeaShaders.register();
        VeilEventPlatform.INSTANCE.onVeilRenderLevelStage(SimulatedCommonClientEvents::onRenderLevelStage);

    }
}
