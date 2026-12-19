package net.george.milk.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.george.milk.api.DrippableFluid;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PointedDripstoneBlock.class)
public abstract class PointedDripstoneBlockMixin extends SpeleothemBlock {
    public PointedDripstoneBlockMixin(BlockState blockToGrowOn, Properties properties) {
        super(blockToGrowOn, properties);
    }

    /**
     * Allow fluids other than water to grow dripstone
     * @author Tropheus Jay
     */
    @ModifyReturnValue(method = "canGrow", at = @At(value = "RETURN"))
    private boolean milkLib$canGrow(boolean original, @Local(name = "fluidState") FluidState fluidState) {
        if (fluidState.getType() instanceof DrippableFluid drippableFluid) {
            return original && drippableFluid.growsDripstone(fluidState);
        }
        return original;
    }
}
