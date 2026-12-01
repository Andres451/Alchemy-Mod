package andres451.potionsmod.mixin.somnia;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.d_interface.ISomnia;
import andres451.potionsmod.effect.SomniaHelper;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.world.pos.TilePos;

import static andres451.potionsmod.Config.SOMNIA_DENSE_EXPLOSION_POWER;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerMixinSomnia implements ISomnia {

	@Unique
	private boolean potions$potionSleep;
	@Unique private boolean potions$denseSleep;
	@Unique private double potions$sx, potions$sy, potions$sz;

	@Invoker("setPlayerSleeping")
	abstract void potions$invokeSleep(int x, int y, int z);

	@Override
	public void potions$somnia(PotionVariant v) {
		Player self = (Player) (Object) this;
		if (self.isPlayerSleeping() || !self.isAlive()) return;

		//DIMENSION SECTION
		int x = MathHelper.floor(self.x), y = MathHelper.floor(self.bb.minY), z = MathHelper.floor(self.z);
		self.setPlayerSpawnPoint(new TilePos(x, y, z));
		potions$spawnDim = self.dimension;

		if (v == PotionVariant.DENSE) {
			SomniaHelper.explodeSafely(self, (float) SOMNIA_DENSE_EXPLOSION_POWER);
			SomniaHelper.placeFloor(self.world, x, y, z);
		}

		potions$potionSleep = true;
		potions$invokeSleep(x, y, z);

		if (v == PotionVariant.DENSE) {
			potions$denseSleep = true;
			potions$sx = self.x; potions$sy = self.y; potions$sz = self.z;
		}
		if (v == PotionVariant.DILUTED) SomniaHelper.buildCapsule(self.world, x, y, z);
	}

	@Inject(method = "isInBed", at = @At("HEAD"), cancellable = true)
	private void potions$inBed(CallbackInfoReturnable<Boolean> cir) {
		if (potions$potionSleep) cir.setReturnValue(true);
	}

	@Redirect(method = "tick",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/core/world/World;isDaytime()Z"))
	private boolean potions$day(World world) {
		return !potions$potionSleep && world.isDaytime();
	}

	@Inject(method = "wakeUpPlayer", at = @At("HEAD"))
	private void potions$wake(boolean a, boolean b, CallbackInfo ci) {
		potions$potionSleep = false;
		if (potions$denseSleep) {
			potions$denseSleep = false;
			((Player) (Object) this).fallDistance = 0.0F;
		}
	}

	@Inject(method = "tick", at = @At("HEAD"))
	private void potions$holdDenseSleep(CallbackInfo ci) {
		if (!potions$denseSleep) return;
		Player self = (Player) (Object) this;
		if (!self.isPlayerSleeping()) { potions$denseSleep = false; return; }
		self.setPos(potions$sx, potions$sy, potions$sz);
		self.xd = self.yd = self.zd = 0.0;
		self.fallDistance = 0.0F;
		self.remainingFireTicks = 0;
	}

	//SAVE POINT OTHER DIMENSIONS

	@Unique private int potions$spawnDim = -1;

	@Override public int potions$getBedlessDim() { return potions$spawnDim; }
	@Override public void potions$setBedlessDim(int dim) { potions$spawnDim = dim; }

	@Inject(method = "setPlayerSpawnPoint", at = @At("HEAD"))
	private void potions$clearBedless(TilePos pos, CallbackInfo ci) {
		potions$spawnDim = -1;
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void potions$save(CompoundTag tag, CallbackInfo ci) {
		tag.putInt("PotionsSpawnDim", potions$spawnDim);
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void potions$load(CompoundTag tag, CallbackInfo ci) {
		potions$spawnDim = tag.getIntegerOrDefault("PotionsSpawnDim", -1);
	}
}
