package dev.simulated_team.simulated.fabric.client;

import dev.simulated_team.simulated.content.entities.diagram.DiagramEntityRenderer;
import dev.simulated_team.simulated.content.entities.honey_glue.HoneyGlueRenderer;
import dev.simulated_team.simulated.content.entities.launched_plunger.LaunchedPlungerEntityRenderer;
import dev.simulated_team.simulated.index.SimEntityTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/** 26.4 builds entity renderers from a client registry, so Simulated adds its three renderers there. */
public final class NativeSimEntityRenderers {
    public static void register(final WritableRegistry<EntityRendererProvider<?>> registry) {
        register(registry, SimEntityTypes.HONEY_GLUE, HoneyGlueRenderer::new);
        register(registry, SimEntityTypes.PLUNGER, LaunchedPlungerEntityRenderer::new);
        register(registry, SimEntityTypes.CONTRAPTION_DIAGRAM, DiagramEntityRenderer::new);
    }

    private static <T extends Entity> void register(final WritableRegistry<EntityRendererProvider<?>> registry,
                                                    final EntityType<? extends T> type,
                                                    final EntityRendererProvider<T> provider) {
        Registry.register(registry, ResourceKey.create(ClientRegistries.ENTITY_RENDERER,
                BuiltInRegistries.ENTITY_TYPE.getKey(type)), provider);
    }

    private NativeSimEntityRenderers() {
    }
}
