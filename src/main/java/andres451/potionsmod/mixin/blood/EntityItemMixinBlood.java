package andres451.potionsmod.mixin.blood;

import andres451.potionsmod.effect.BloodHelper;
import andres451.potionsmod.registry.ModItems;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityItem.class, remap = false)
public abstract class EntityItemMixinBlood {
	@Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
	private void potions$bloodTouch(Player player, CallbackInfo ci) {
		EntityItem self = (EntityItem) (Object) this;
		if (ModItems.blood == null || self.item == null || self.item.itemID != ModItems.blood.id) return;
		ci.cancel();
		if (!self.world.isClientSide) BloodHelper.pickup(player, self);
	}
}
