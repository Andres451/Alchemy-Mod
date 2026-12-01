package andres451.potionsmod.mixin.catalyst;

import andres451.potionsmod.hud.EffectsHudComponent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.TooltipElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(value = TooltipElement.class, remap = false)
public abstract class TooltipElementMixin {
	@Inject(method = "render(Ljava/lang/CharSequence;IIII)V", at = @At("HEAD"), cancellable = true)
	private void potions$fit(CharSequence text, int x, int y, int xOffset, int yOffset, CallbackInfo ci) {
		if (!EffectsHudComponent.fitTooltip) return;
		EffectsHudComponent.fitTooltip = false;
		int fitted = EffectsHudComponent.fitOffset(Minecraft.getMinecraft(), text.toString(), x, xOffset);
		if (fitted != xOffset) {
			((TooltipElement) (Object) this).render(text, x, y, fitted, yOffset);
			ci.cancel();
		}
	}
}
