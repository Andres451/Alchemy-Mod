package andres451.potionsmod.mixin;

import andres451.potionsmod.effect.MortalityHelper;
import andres451.potionsmod.effect.SomniaHelper;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.util.helper.DyeColor;
import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.effect.PotionEffects;
import andres451.potionsmod.registry.ModEffects;
import net.minecraft.core.block.Block;
import net.minecraft.core.data.gamerule.GameRule;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import static andres451.potionsmod.Constants.*;
import static andres451.potionsmod.Config.*;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerMixin {
	@ModifyArg(
		method = "attackTargetEntityWithCurrentItem",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/core/entity/Entity;hurt(Lnet/minecraft/core/entity/Entity;ILnet/minecraft/core/util/helper/DamageType;)Z"),
		index = 1)
	private int boostDamage(int damage) {
		Player self = (Player) (Object) this;
		if (!ModEffects.has(self, ModEffects.DAMAGE_BOOST)) return damage;
		return ModEffects.scale(damage, ModEffects.bonus(self, ModEffects.DAMAGE_BOOST, DAMAGE_BOOST_MULTIPLIER));
	}

	@ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private int reduceDamage(int damage) {
		Player self = (Player) (Object) this;
		if (damage > 0 && ModEffects.has(self, ModEffects.RESISTANCE)) {
			return ModEffects.scale(damage, ModEffects.bonus(self, ModEffects.RESISTANCE, INCOMING_DAMAGE_MULTIPLIER));
		}
		return damage;
	}

	@Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
	private void fireImmunity(Entity attacker, int damage, DamageType type, CallbackInfoReturnable<Boolean> cir) {
		if (type == DamageType.FIRE && ModEffects.has((Player) (Object) this, ModEffects.RESISTANCE)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
	private void blastImmunity(Entity attacker, int damage, DamageType type, CallbackInfoReturnable<Boolean> cir) {
		if (type == DamageType.BLAST && ModEffects.has((Player) (Object) this, ModEffects.RESISTANCE)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "acidTick", at = @At("HEAD"), cancellable = true)
	private void acidImmunity(CallbackInfo ci) {
		Player self = (Player) (Object) this;
		if (ModEffects.has(self, ModEffects.RESISTANCE)) {
			self.acidMeltTicks = 0;
			self.acidExitDelayLeft = 0;
			self.acidPostExitPeak = 0;
			self.acidPostExitDrainTicksLeft = 0;
			ci.cancel();
		}
	}

	@Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
	private void somniaImmunity(Entity attacker, int damage, DamageType type, CallbackInfoReturnable<Boolean> cir) {
		if (SomniaHelper.isImmune((Player) (Object) this) || MortalityHelper.isImmune((Player) (Object) this)) cir.setReturnValue(false);
	}

	@Inject(method = "canBreatheUnderwater", at = @At("HEAD"), cancellable = true)
	private void waterBreathing(CallbackInfoReturnable<Boolean> cir) {
		if (ModEffects.has((Player) (Object) this, ModEffects.RESISTANCE) || MortalityHelper.isImmune((Player) (Object) this)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "getCurrentPlayerStrVsBlock", at = @At("RETURN"), cancellable = true)
	private void digSpeed(Block<?> block, CallbackInfoReturnable<Float> cir) {
		Player self = (Player) (Object) this;
		if (ModEffects.has(self, ModEffects.DIG_SPEED)) {
			cir.setReturnValue(cir.getReturnValue() * (float) ModEffects.bonus(self, ModEffects.DIG_SPEED, DIG_SPEED_MULTIPLIER));
		}
	}

	@Shadow protected boolean isDwarf;
	@Inject(method = "setupScale", at = @At("TAIL"))
	private void shrink(CallbackInfo ci) {
		Player self = (Player) (Object) this;
		if (self.isPlayerSleeping()) return;
		if (ModEffects.has(self, ModEffects.SMALL)) {
			float height = SMALL_HEIGHT, sneak = SMALL_HEIGHT_SNEAKING;
			switch (ModEffects.variantOf(self, ModEffects.SMALL)) {
				case DILUTED -> { height = SMALL_HEIGHT_DILUTED; sneak = SMALL_HEIGHT_SNEAKING_DILUTED; }
				case DENSE -> { height = SMALL_HEIGHT_DENSE; sneak = SMALL_HEIGHT_SNEAKING_DENSE; }
				default -> { }
			}
			this.isDwarf = true;
			self.bbWidth = SMALL_WIDTH;
			self.bbHeight = self.isSneaking() ? sneak : height;
			self.setBounds();
		}
	}

	// INVENTORY

	@Redirect(method = "onDeath",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/core/world/World;getGameRuleValue(Lnet/minecraft/core/data/gamerule/GameRule;)Ljava/lang/Object;"))
	private Object keepInventory(World world, GameRule<?> rule) {
		Player self = (Player) (Object) this;
		if (ModEffects.has(self, ModEffects.INVENTORY)) {
			if (ModEffects.variantOf(self, ModEffects.INVENTORY) == PotionVariant.DILUTED) potions$dropLoose(self);
			return Boolean.TRUE;
		}
		return world.getGameRuleValue(rule);
	}

	private static void potions$dropLoose(Player p) {
		if (p.world.isClientSide) return;
		ItemStack[] inv = p.inventory.mainInventory;
		int start = p.inventory.getHotbarOffset();
		for (int i = 0; i < inv.length; i++) {
			if (i >= start && i < start + HOTBAR_SIZE) continue;
			ItemStack s = inv[i];
			if (s == null) continue;
			p.dropItem(s, true);
			inv[i] = null;
		}
	}

	@Inject(method = "handlePortal", at = @At("HEAD"))
	private void potions$rememberPortal(int portalBlockId, DyeColor portalColor, CallbackInfo ci) {
		PotionEffects.rememberPortal((Player) (Object) this);
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void potions$savePortals(CompoundTag tag, CallbackInfo ci) {
		Player self = (Player) (Object) this;
		for (int dim = 0; dim < INVENTORY_PORTAL_DIMS; dim++) {
			int[] pos = PotionEffects.portalOf(self.uuid, dim);
			if (pos == null) continue;
			tag.putInt("PotionsPortal" + dim + "X", pos[0]);
			tag.putInt("PotionsPortal" + dim + "Y", pos[1]);
			tag.putInt("PotionsPortal" + dim + "Z", pos[2]);
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void potions$loadPortals(CompoundTag tag, CallbackInfo ci) {
		Player self = (Player) (Object) this;
		for (int dim = 0; dim < INVENTORY_PORTAL_DIMS; dim++) {
			String k = "PotionsPortal" + dim;
			if (tag.containsKey(k + "X") && tag.containsKey(k + "Y") && tag.containsKey(k + "Z")) {
				PotionEffects.setPortal(self.uuid, dim,
					new int[]{tag.getInteger(k + "X"), tag.getInteger(k + "Y"), tag.getInteger(k + "Z")});
			}
		}
	}
}
