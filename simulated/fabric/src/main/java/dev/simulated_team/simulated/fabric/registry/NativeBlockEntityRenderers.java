package dev.simulated_team.simulated.fabric.registry;

import dev.simulated_team.simulated.content.blocks.auger_shaft.AugerShaftRenderer;
import dev.simulated_team.simulated.content.blocks.altitude_sensor.AltitudeSensorRenderer;
import dev.simulated_team.simulated.content.blocks.analog_transmission.AnalogTransmissionRenderer;
import dev.simulated_team.simulated.content.blocks.directional_gearshift.DirectionalGearshiftRenderer;
import dev.simulated_team.simulated.content.blocks.docking_connector.DockingConnectorRenderer;
import dev.simulated_team.simulated.content.blocks.gimbal_sensor.GimbalSensorRenderer;
import dev.simulated_team.simulated.content.blocks.lasers.laser_pointer.LaserPointerRenderer;
import dev.simulated_team.simulated.content.blocks.lasers.optical_sensor.OpticalSensorRenderer;
import dev.simulated_team.simulated.content.blocks.merging_glue.MergingGlueRenderer;
import dev.simulated_team.simulated.content.blocks.nameplate.NameplateRenderer;
import dev.simulated_team.simulated.content.blocks.nav_table.NavTableRenderer;
import dev.simulated_team.simulated.content.blocks.physics_assembler.PhysicsAssemblerRenderer;
import dev.simulated_team.simulated.content.blocks.portable_engine.PortableEngineRenderer;
import dev.simulated_team.simulated.content.blocks.redstone.linked_typewriter.LinkedTypewriterRenderer;
import dev.simulated_team.simulated.content.blocks.redstone.modulating_receiver.ModulatingLinkedReceiverRenderer;
import dev.simulated_team.simulated.content.blocks.redstone.redstone_accumulator.RedstoneAccumulatorRenderer;
import dev.simulated_team.simulated.content.blocks.redstone.redstone_inductor.RedstoneInductorRenderer;
import dev.simulated_team.simulated.content.blocks.rope.rope_connector.RopeConnectorRenderer;
import dev.simulated_team.simulated.content.blocks.rope.rope_winch.RopeWinchRenderer;
import dev.simulated_team.simulated.content.blocks.spring.SpringRenderer;
import dev.simulated_team.simulated.content.blocks.steering_wheel.SteeringWheelRenderer;
import dev.simulated_team.simulated.content.blocks.swivel_bearing.SwivelBearingRenderer;
import dev.simulated_team.simulated.content.blocks.swivel_bearing.link_block.SwivelBearingPlateBlockRenderer;
import dev.simulated_team.simulated.content.blocks.throttle_lever.ThrottleLeverRenderer;
import dev.simulated_team.simulated.content.blocks.torsion_spring.TorsionSpringRenderer;
import dev.simulated_team.simulated.content.blocks.velocity_sensor.VelocitySensorRenderer;
import dev.simulated_team.simulated.index.SimBlockEntityTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;

/**
 * Explicit client registrations for every original BER. Former Flywheel visual-only paths must be
 * migrated into each renderer's native render-state submission; no instancing API is loaded on servers.
 * The original non-instanced animation implementations remain in their renderer source files.
 */
public final class NativeBlockEntityRenderers {
    /** 26.4 builds block entity renderers from a client registry, so every renderer is added to it. */
    public static void register(final WritableRegistry<BlockEntityRendererProvider<?, ?>> registry) {
        register(registry, SimBlockEntityTypes.SIMPLE_BE, AnalogTransmissionRenderer::new);
        register(registry, SimBlockEntityTypes.TORSION_SPRING, TorsionSpringRenderer::new);
        register(registry, SimBlockEntityTypes.PHYSICS_ASSEMBLER, PhysicsAssemblerRenderer::new);
        register(registry, SimBlockEntityTypes.ROPE_WINCH, RopeWinchRenderer::new);
        register(registry, SimBlockEntityTypes.ROPE_CONNECTOR, RopeConnectorRenderer::new);
        register(registry, SimBlockEntityTypes.DOCKING_CONNECTOR, DockingConnectorRenderer::new);
        register(registry, SimBlockEntityTypes.ALTITUDE_SENSOR, AltitudeSensorRenderer::new);
        register(registry, SimBlockEntityTypes.GIMBAL_SENSOR, GimbalSensorRenderer::new);
        register(registry, SimBlockEntityTypes.PORTABLE_ENGINE, PortableEngineRenderer::new);
        register(registry, SimBlockEntityTypes.SWIVEL_BEARING, SwivelBearingRenderer::new);
        register(registry, SimBlockEntityTypes.STEERING_WHEEL, SteeringWheelRenderer::new);
        register(registry, SimBlockEntityTypes.SPRING, SpringRenderer::new);
        register(registry, SimBlockEntityTypes.SWIVEL_BEARING_LINK_BLOCK, SwivelBearingPlateBlockRenderer::new);
        register(registry, SimBlockEntityTypes.LINKED_TYPEWRITER, LinkedTypewriterRenderer::new);
        register(registry, SimBlockEntityTypes.OPTICAL_SENSOR, OpticalSensorRenderer::new);
        register(registry, SimBlockEntityTypes.LASER_POINTER, LaserPointerRenderer::new);
        // LASER_SENSOR has no dynamic geometry; Create's native global behaviour renderer owns its filter/value boxes.
        register(registry, SimBlockEntityTypes.VELOCITY_SENSOR, VelocitySensorRenderer::new);
        // DIRECTIONAL_LINKED_RECEIVER likewise used only the now-global native behaviour renderer.
        register(registry, SimBlockEntityTypes.NAMEPLATE, NameplateRenderer::new);
        register(registry, SimBlockEntityTypes.MODULATING_LINKED_RECEIVER, ModulatingLinkedReceiverRenderer::new);
        register(registry, SimBlockEntityTypes.REDSTONE_ACCUMULATOR, RedstoneAccumulatorRenderer::new);
        register(registry, SimBlockEntityTypes.NAVIGATION_TABLE, NavTableRenderer::new);
        register(registry, SimBlockEntityTypes.REDSTONE_INDUCTOR, RedstoneInductorRenderer::new);
        register(registry, SimBlockEntityTypes.THROTTLE_LEVER, ThrottleLeverRenderer::new);
        register(registry, SimBlockEntityTypes.AUGER_SHAFT, AugerShaftRenderer::new);
        register(registry, SimBlockEntityTypes.MERGING_GLUE, MergingGlueRenderer::new);
        register(registry, SimBlockEntityTypes.DIRECTIONAL_GEARSHIFT, DirectionalGearshiftRenderer::new);
        com.simibubi.create.content.contraptions.render.ActorRenderer.REGISTRY.register(
                dev.simulated_team.simulated.index.SimBlocks.ALTITUDE_SENSOR,
                new dev.simulated_team.simulated.content.blocks.altitude_sensor.AltitudeSensorActorRenderer());
    }

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState>
    void register(final WritableRegistry<BlockEntityRendererProvider<?, ?>> registry,
                  final net.minecraft.world.level.block.entity.BlockEntityType<? extends T> type,
                  final BlockEntityRendererProvider<T, S> provider) {
        Registry.register(registry, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER,
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)), provider);
    }

    private NativeBlockEntityRenderers() {}
}
