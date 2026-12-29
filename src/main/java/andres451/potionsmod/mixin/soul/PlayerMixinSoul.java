package andres451.potionsmod.mixin.soul;

import andres451.potionsmod.effect.SoulHelper;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.DamageType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerMixinSoul {
	@Inject(method = "hurt", at = @At("RETURN"))
	private void potions$soulAlert(Entity attacker, int damage, DamageType type, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValue()) return;
		SoulHelper.alertMinions((Player) (Object) this, attacker);
	}
}
