package dev.eriksonn.aeronautics.fabric.fluid;

import dev.eriksonn.aeronautics.api.levitite_blend_crystallization.LevititeBlendDummyInterface;
import dev.eriksonn.aeronautics.index.AeroSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

import java.util.Optional;

/**
 * Native levitite blend fluid with the original spread parameters. 26.4 keeps one flowing fluid
 * instance and separates source from flowing with the SOURCE property, so the former Source and
 * Flowing pair is a single type that owns both states.
 */
public class LevititeBlendFluid extends FlowingFluid implements LevititeBlendDummyInterface {
    public LevititeBlendFluid(final Fluid.Properties properties) {
        super(properties);
    }

    @Override protected boolean canConvertToSource(final ServerLevel level) { return false; }
    @Override public int getSlopeFindDistance(final LevelReader level) { return 3; }
    @Override public int getDropOff(final LevelReader level) { return 2; }
    @Override public int getTickDelay(final LevelReader level) { return 25; }
    @Override public boolean canBeReplacedWith(final FluidState state, final BlockGetter level, final BlockPos pos,
                                               final FluidState other, final Direction side) { return false; }
    @Override public BlockState createLegacyBlock(final FluidState state) {
        return NativeAeroFluids.BLOCK.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }
    @Override protected void beforeDestroyingBlock(final LevelAccessor level, final BlockPos pos, final BlockState state) {
        Block.dropResources(state, level, pos, state.hasBlockEntity() ? level.getBlockEntity(pos) : null);
    }
    @Override public Optional<SoundEvent> getPickupSound() { return Optional.of(AeroSoundEvents.LEVITITE_BLEND_FILL.event()); }
    @Override public boolean isSource(final FluidState state) { return state.getType() == this && state.getValue(SOURCE); }
    @Override public int getAmount(final FluidState state) { return state.getValue(LEVEL); }

    @Override
    public void tick(final ServerLevel level, final BlockPos pos, final BlockState block, final FluidState state) {
        super.tick(level, pos, block, state);
        // Only the original custom source fluid starts or propagates crystallization.
        if (state.getValue(SOURCE)) levititeBlendTick(level, pos, state);
    }

    /** Unused reference kept so the fluid still names water as its fallback for mod integrations. */
    static Fluid water() { return Fluids.WATER; }

    /** The block-level tick hook runs on the server only; the level argument stays the generic type. */
    private void levititeBlendTick(final ServerLevel level, final BlockPos pos, final FluidState state) {
        LevititeBlendDummyInterface.super.levititeBlendTick((Level) level, pos, state);
    }
}
