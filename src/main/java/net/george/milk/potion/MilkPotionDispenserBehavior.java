package net.george.milk.potion;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.george.milk.MilkLib;
import net.george.milk.potion.bottle.PotionItemEntityExtensions;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypeIds;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class MilkPotionDispenserBehavior implements DispenseBehavior {
	public static final ResourceKey<List<DispenseBehavior>> SPLASH = ResourceKey
			.create(Registries.DISPENSE_BEHAVIOR, MilkLib.id("milk_potion_splash"));
	public static final ResourceKey<List<DispenseBehavior>> LINGERING = ResourceKey
			.create(Registries.DISPENSE_BEHAVIOR, MilkLib.id("milk_potion_lingering"));

	private static final MilkPotionDispenserBehavior SPLASH_BEHAVIOR = new MilkPotionDispenserBehavior(EntityTypeIds.SPLASH_POTION);
	private static final MilkPotionDispenserBehavior LINGERING_BEHAVIOR = new MilkPotionDispenserBehavior(EntityTypeIds.LINGERING_POTION);

	public static final MapCodec<MilkPotionDispenserBehavior> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			ResourceKey.codec(Registries.ENTITY_TYPE).fieldOf("potion").forGetter(behavior -> behavior.potionKey)
	).apply(instance, MilkPotionDispenserBehavior::new));
	private final ResourceKey<EntityType<?>> potionKey;

	MilkPotionDispenserBehavior(ResourceKey<EntityType<?>> key) {
		this.potionKey = key;
	}

	public static void bootstrap(BootstrapContext<List<DispenseBehavior>> context) {
		context.register(SPLASH, List.of(SPLASH_BEHAVIOR));
		context.register(LINGERING, List.of(LINGERING_BEHAVIOR));
	}

	public static void register() {
		Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, MilkLib.id("milk_potion"), CODEC);
	}

	@NotNull
	@Override
	public DispenseResult execute(@NotNull BlockSource pointer, @NotNull ItemStack dispensed) {
		Level world = pointer.level();

		Entity created = BuiltInRegistries.ENTITY_TYPE.get(this.potionKey).orElseThrow().value().create(world, EntitySpawnReason.DISPENSER);
		if (!(created instanceof AbstractThrownPotion potion)) {
			return DispenseResult.stoppingFailure();
		}

		Direction direction = pointer.state().getValue(DispenserBlock.FACING);
		Position position = DispenserBlock.getDispensePosition(pointer);
		float power = 0.88F;
		float uncertainty = 3F;
		Projectile projectileEntity = Util.make(potion, entity -> {
			entity.setPos(position.x(), position.y(), position.z());
			entity.setItem(dispensed);
			((PotionItemEntityExtensions) entity).setMilk(true);
		});
		projectileEntity.shoot(direction.getStepX(), direction.getStepY(), direction.getStepZ(), power, uncertainty);
		world.addFreshEntity(projectileEntity);
		dispensed.shrink(1);
		return DispenseResult.success(dispensed);
	}

	@NotNull
	@Override
	public MapCodec<MilkPotionDispenserBehavior> codec() {
		return CODEC;
	}
}
