package andres451.potionsmod.mixin.invisibility;

import static andres451.potionsmod.Config.VISION_DENSE_ENTITY_RADIUS;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.registry.ModEffects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(value = EntityRendererDispatcher.class, remap = false)
public abstract class EntityRendererDispatcherMixin {

	@Shadow public abstract double distanceToLerpSquared(double x, double y, double z);

	@Unique private boolean potions$xray;

	@Inject(method = "renderEntityWithPosYaw", at = @At("HEAD"), cancellable = true)
	private void potions$beforeRender(TessellatorGeneral tessellator, Entity entity,
									  double x, double y, double z, float yaw, float partialTick, CallbackInfo ci) {
		if (entity instanceof Player p && ModEffects.has(p, ModEffects.INVISIBLE)) {
			ci.cancel();
			return;
		}
		potions$xray = false;
		if (entity instanceof Mob && !(entity instanceof Player)) {
			Player me = Minecraft.getMinecraft().thePlayer;
			if (me != null && ModEffects.has(me, ModEffects.NIGHT_VISION)
				&& ModEffects.variantOf(me, ModEffects.NIGHT_VISION) == PotionVariant.DENSE
				&& distanceToLerpSquared(entity.x, entity.y, entity.z) <= VISION_DENSE_ENTITY_RADIUS * VISION_DENSE_ENTITY_RADIUS) {
				GLRenderer.disableState(State.DEPTH_TEST);
				potions$xray = true;
			}
		}
	}

	@Inject(method = "renderEntityWithPosYaw", at = @At("RETURN"))
	private void potions$afterRender(TessellatorGeneral tessellator, Entity entity,
									 double x, double y, double z, float yaw, float partialTick, CallbackInfo ci) {
		if (potions$xray) {
			GLRenderer.enableState(State.DEPTH_TEST);
			potions$xray = false;
		}
	}
}
