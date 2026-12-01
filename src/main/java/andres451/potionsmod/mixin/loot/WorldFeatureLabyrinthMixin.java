package andres451.potionsmod.mixin.loot;

import andres451.potionsmod.effect.MortalityLoot;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.generate.feature.WorldFeatureLabyrinth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(value = WorldFeatureLabyrinth.class, remap = false)
public abstract class WorldFeatureLabyrinthMixin {

	@Inject(method = "pickCheckLootItem", at = @At("RETURN"), cancellable = true)
	private void potions$mortality(Random random, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack potion = MortalityLoot.roll();
		if (potion != null) cir.setReturnValue(potion);
	}
}
