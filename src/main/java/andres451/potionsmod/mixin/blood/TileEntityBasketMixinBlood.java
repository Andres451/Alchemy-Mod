package andres451.potionsmod.mixin.blood;

import andres451.potionsmod.registry.ModItems;
import net.minecraft.core.block.entity.TileEntityBasket;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TileEntityBasket.class, remap = false)
public abstract class TileEntityBasketMixinBlood {
	@Inject(method = "importItemStack", at = @At("HEAD"), cancellable = true)
	private void potions$noBloodInBasket(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (ModItems.blood != null && stack != null && stack.itemID == ModItems.blood.id) {
			cir.setReturnValue(false);
		}
	}
}
