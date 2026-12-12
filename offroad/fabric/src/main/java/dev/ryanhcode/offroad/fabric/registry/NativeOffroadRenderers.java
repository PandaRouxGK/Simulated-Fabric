package dev.ryanhcode.offroad.fabric.registry;

import com.simibubi.create.content.contraptions.render.ContraptionEntityRenderer;
import com.simibubi.create.content.contraptions.render.ActorRenderer;
import dev.ryanhcode.offroad.index.OffroadBlocks;
import dev.ryanhcode.offroad.content.blocks.rock_cutting_wheel.RockCuttingWheelBlock;
import dev.ryanhcode.offroad.content.blocks.borehead_bearing.BoreheadBearingRenderer;
import dev.ryanhcode.offroad.content.blocks.rock_cutting_wheel.RockCuttingWheelRenderer;
import dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountRenderer;
import dev.ryanhcode.offroad.index.OffroadBlockEntityTypes;
import dev.ryanhcode.offroad.index.OffroadEntityTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Actual native BER and actor bindings, isolated from the common entity registrations. */
public final class NativeOffroadRenderers {
    /** Non-registry bindings: declared tire models and contraption actor geometry. */
    public static void init() {
        // Native item defaults bind after client entrypoints. Register the declared tire models
        // now; server-provided component models are baked by exact ID when first extracted.
        NativeTireModels.init(java.util.List.of(
                dev.ryanhcode.offroad.content.components.TireLike.ROCKCUTTING_WHEEL,
                dev.ryanhcode.offroad.content.components.TireLike.MECHANICAL_ROLLER).stream()
                .flatMap(tire -> tire.model().stream()).toList());
        ActorRenderer.REGISTRY.register(OffroadBlocks.ROCK_CUTTER_BLOCK,
                new NativeRockCuttingWheelGeometry.Actor(RockCuttingWheelBlock.AXIS_ALONG_FIRST_COORDINATE));
    }

    /** 26.4 builds block entity renderers from a client registry. */
    public static void registerBlockEntityRenderers(final WritableRegistry<BlockEntityRendererProvider<?, ?>> registry) {
        register(registry, OffroadBlockEntityTypes.WHEEL_MOUNT, WheelMountRenderer::new);
        register(registry, OffroadBlockEntityTypes.BOREHEAD_BEARING, BoreheadBearingRenderer::new);
        register(registry, OffroadBlockEntityTypes.ROCKCUTTING_WHEEL_BLOCK_ENTITY, RockCuttingWheelRenderer::new);
    }

    /** 26.4 builds entity renderers from a client registry. */
    public static void registerEntityRenderers(final WritableRegistry<EntityRendererProvider<?>> registry) {
        Registry.register(registry, ResourceKey.create(ClientRegistries.ENTITY_RENDERER,
                        BuiltInRegistries.ENTITY_TYPE.getKey(OffroadEntityTypes.BOREHEAD_CONTRAPTION_ENTITY)),
                (EntityRendererProvider) ContraptionEntityRenderer::new);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void register(
            final WritableRegistry<BlockEntityRendererProvider<?, ?>> registry,
            final BlockEntityType<? extends T> type, final BlockEntityRendererProvider<T, S> provider) {
        Registry.register(registry, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER,
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)), provider);
    }

    private NativeOffroadRenderers() {
    }
}
