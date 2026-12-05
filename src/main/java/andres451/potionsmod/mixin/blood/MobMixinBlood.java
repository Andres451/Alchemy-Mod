package andres451.potionsmod.mixin.blood;

import andres451.potionsmod.effect.BloodHelper;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.DamageType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Mob.class, remap = false)
public abstract class MobMixinBlood {
	@Unique private int potions$hpBefore;

	@Inject(method = "hurt", at = @At("HEAD"))
	private void potions$bloodBefore(Entity attacker, int damage, DamageType type, CallbackInfoReturnable<Boolean> cir) {
		this.potions$hpBefore = ((Mob) (Object) this).getHealth();
	}

	@Inject(method = "hurt", at = @At("RETURN"))
	private void potions$bloodAfter(Entity attacker, int damage, DamageType type, CallbackInfoReturnable<Boolean> cir) {
		Mob self = (Mob) (Object) this;
		if (self.world.isClientSide || !(attacker instanceof Player p)) return;
		int dealt = this.potions$hpBefore - self.getHealth();
		if (dealt > 0) BloodHelper.onHit(p, self, dealt);
	}
}
