package net.george.milk.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.george.milk.api.DrippableFluid;
import net.george.milk.api.DrippableFluidManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SpeleothemBlock;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SpeleothemBlock.class)
public abstract class SpeleothemBlockMixin {
    /**
     * Get particle effect for other fluids
     * @author Tropheus Jay
     */
    @WrapOperation(
            method = "spawnDripParticle",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/SpeleothemBlock;getDripParticle(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/particles/ParticleOptions;")
    )
    private static ParticleOptions milkLib$spawnDripParticle(SpeleothemBlock instance, Level level, Fluid fluidAbove, BlockPos posAbove, Operation<ParticleOptions> original) {
        if (fluidAbove instanceof DrippableFluid drippableFluid) {
            return DrippableFluidManager.getInstance().getSet(drippableFluid).hang();
        }
        return original.call(instance, level, fluidAbove, posAbove);
    }
}
