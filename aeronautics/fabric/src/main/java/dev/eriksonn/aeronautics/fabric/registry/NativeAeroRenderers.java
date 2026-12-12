package dev.eriksonn.aeronautics.fabric.registry;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.eriksonn.aeronautics.content.blocks.hot_air.hot_air_burner.HotAirBurnerRenderer;
import dev.eriksonn.aeronautics.content.blocks.hot_air.steam_vent.SteamVentRenderer;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.gyroscopic_propeller_bearing.GyroscopicPropellerBearingRenderer;
import dev.eriksonn.aeronautics.content.blocks.propeller.bearing.propeller_bearing.PropellerBearingRenderer;
import dev.eriksonn.aeronautics.content.blocks.propeller.small.andesite.AndesitePropellerRenderer;
import dev.eriksonn.aeronautics.content.blocks.propeller.small.smart_propeller.SmartPropellerRenderer;
import dev.eriksonn.aeronautics.content.blocks.propeller.small.wooden.WoodenPropellerRenderer;
import dev.eriksonn.aeronautics.content.blocks.mounted_potato_cannon.MountedPotatoCannonRenderer;
import dev.eriksonn.aeronautics.index.AeroBlockEntityTypes;
import dev.eriksonn.aeronautics.index.AeroEntityTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Native client bindings; the original moving BE parts use extracted native submissions. */
public final class NativeAeroRenderers {
    /** 26.4 builds block entity renderers from a client registry. */
    public static void registerBlockEntityRenderers(final WritableRegistry<BlockEntityRendererProvider<?, ?>> registry) {
        register(registry, AeroBlockEntityTypes.STEAM_VENT, SteamVentRenderer::new);
        register(registry, AeroBlockEntityTypes.HOT_AIR_BURNER, HotAirBurnerRenderer::new);
        register(registry, AeroBlockEntityTypes.PROPELLER_BEARING, PropellerBearingRenderer::new);
        register(registry, AeroBlockEntityTypes.GYROSCOPIC_PROPELLER_BEARING, GyroscopicPropellerBearingRenderer::new);
        register(registry, AeroBlockEntityTypes.ENVELOPE_ENCASED_SHAFT, KineticBlockEntityRenderer::new);
        register(registry, AeroBlockEntityTypes.ANDESITE_PROPELLER, AndesitePropellerRenderer::new);
        register(registry, AeroBlockEntityTypes.WOODEN_PROPELLER, WoodenPropellerRenderer::new);
        register(registry, AeroBlockEntityTypes.SMART_PROPELLER, SmartPropellerRenderer::new);
        register(registry, AeroBlockEntityTypes.MOUNTED_POTATO_CANNON, MountedPotatoCannonRenderer::new);
    }

    /** 26.4 builds entity renderers from a client registry. */
    public static void registerEntityRenderers(final WritableRegistry<EntityRendererProvider<?>> registry) {
        register(registry, AeroEntityTypes.PROPELLER_CONTROLLED_CONTRAPTION, NativePropellerContraptionRenderer::new);
        register(registry, AeroEntityTypes.GUST, NoopRenderer::new);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void register(
            final WritableRegistry<BlockEntityRendererProvider<?, ?>> registry,
            final BlockEntityType<? extends T> type, final BlockEntityRendererProvider<T, S> provider) {
        Registry.register(registry, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER,
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)), provider);
    }

    private static <T extends Entity> void register(final WritableRegistry<EntityRendererProvider<?>> registry,
                                                    final EntityType<? extends T> type,
                                                    final EntityRendererProvider<T> provider) {
        Registry.register(registry, ResourceKey.create(ClientRegistries.ENTITY_RENDERER,
                BuiltInRegistries.ENTITY_TYPE.getKey(type)), provider);
    }

    private NativeAeroRenderers() {
    }
}
