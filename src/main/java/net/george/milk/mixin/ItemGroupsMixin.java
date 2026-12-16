package net.george.milk.mixin;

import net.george.milk.MilkLib;
import net.minecraft.core.Holder;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.alchemy.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(CreativeModeTabs.class)
public abstract class ItemGroupsMixin {
    @ModifyArg(method = "generatePotionEffectTypes", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;filter(Ljava/util/function/Predicate;)Ljava/util/stream/Stream;"))
    private static Predicate<Holder.Reference<Potion>> milkLib$excludeRandomPurgeTippedArrow(Predicate<Holder.Reference<Potion>> predicate) {
        return predicate.and(potion -> !potion.is(MilkLib.RANDOM_PURGE_POTION));
    }
}
