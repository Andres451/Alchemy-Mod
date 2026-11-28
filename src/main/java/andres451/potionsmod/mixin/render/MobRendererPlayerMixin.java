package andres451.potionsmod.mixin.render;

import static andres451.potionsmod.Constants.SMALL_HEIGHT_DENSE;
import static andres451.potionsmod.Constants.SMALL_HEIGHT_DILUTED;

import andres451.potionsmod.registry.ModEffects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.MobRendererPlayer;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(value = MobRendererPlayer.class, remap = false)
public abstract class MobRendererPlayerMixin {
	private static final float MODEL_HEIGHT = 1.8F;
	private static final float VANILLA_DWARF_Y = 0.5F;

	@Inject(method = "preRenderTransform(Lnet/minecraft/core/entity/player/Player;DDDFF)V", at = @At("TAIL"))
	private void potions$smallScale(Player entity, double x, double y, double z, float yaw, float partialTick, CallbackInfo ci) {
		if (!entity.isDwarf() || !ModEffects.has(entity, ModEffects.SMALL)) return;
		float standing = switch (ModEffects.variantOf(entity, ModEffects.SMALL)) {
			case DILUTED -> SMALL_HEIGHT_DILUTED;
			case DENSE -> SMALL_HEIGHT_DENSE;
			default -> 0F;
		};
		if (standing <= 0F) return;
		GLRenderer.modelM4f().scale(1.0F, (standing / MODEL_HEIGHT) / VANILLA_DWARF_Y, 1.0F);
	}
}
