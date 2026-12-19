package net.george.milk;

import net.george.milk.api.DrippableFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.references.ItemIds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MilkFluid extends FlowingFluid implements DrippableFluid {
    public MilkFluid() {
        super(Properties.of()
                .bucketItem(ItemIds.MILK_BUCKET)
                .soundEvent(SoundEvents.BUCKET_FILL)
                .explosionResistance(100)
                .drag(0.8F)
                .dripstoneTransferProbability(WATER_DRIP_CHANCE)
                .pathfindable()
                .canDrownIn()
                .allowMovingDown()
                .supportsBoats());
    }

    @Override
    protected int getSlopeFindDistance(@NotNull LevelReader world) {
        return 2;
    }

    @Override
    protected boolean canBeReplacedWith(@NotNull FluidState state,
                                        @NotNull BlockGetter world,
                                        @NotNull BlockPos pos,
                                        @NotNull FluidState other,
                                        @NotNull Direction direction) {
        return false;
    }

    @Override
    public int getTickDelay(@NotNull LevelReader worldView) {
        return 5;
    }

    @Override
    protected int getDropOff(@NotNull LevelReader worldView) {
        return 1;
    }

    @Override
    protected void beforeDestroyingBlock(@NotNull LevelAccessor world, @NotNull BlockPos pos, BlockState state) {
        final BlockEntity blockEntity = state.hasBlockEntity() ? world.getBlockEntity(pos) : null;
        Block.dropResources(state, world, pos, blockEntity);
    }

    @Override
    protected boolean canConvertToSource(@NotNull ServerLevel world) {
        return false;
    }

    @NotNull
    @Override
    protected BlockState createLegacyBlock(@NotNull FluidState fluidState) {
        return MilkLib.MILK_FLUID_BLOCK.defaultBlockState().setValue(BlockStateProperties.LEVEL, getLegacyLevel(fluidState));
    }

    @Override
    public int getParticleColor(Level world, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
        return 0xFFFFFFFF;
    }

    @Override
    public boolean growsDripstone(FluidState state) {
        return true;
    }

    @Override
    public boolean fillsCauldrons(BlockState state, Level world, BlockPos cauldronPos) {
        return MilkLib.MILK_CAULDRON != null;
    }

    @Nullable
    @Override
    public BlockState getCauldronBlockState(BlockState state, Level world, BlockPos cauldronPos) {
        return MilkLib.MILK_CAULDRON.defaultBlockState();
    }
}
