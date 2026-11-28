package andres451.potionsmod.mixin.catalyst;

import andres451.potionsmod.registry.ModEffects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.TooltipElement;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sunsetsatellite.catalyst.effects.api.effect.EffectStack;
import sunsetsatellite.catalyst.effects.api.effect.render.EffectRenderer;
import sunsetsatellite.catalyst.effects.api.effect.render.EffectRendererManager;

@Environment(EnvType.CLIENT)
@Mixin(value = EffectRendererManager.class, remap = false)
public abstract class EffectRendererManagerMixin extends Gui {

	@Inject(method = "drawEffectIcon", at = @At("HEAD"), cancellable = true)
	private void potions$drawIcon(Minecraft mc, EffectRenderer<?> effectRenderer, EffectStack stack,
								  int x, int y, int mouseX, int mouseY, CallbackInfo ci) {
		if (!ModEffects.isPotionEffect(stack.getEffect())) return;

		drawRectWidthHeight(x, y, 20, 20, effectRenderer.getColor());
		GLRenderer.disableState(State.BLEND);
		effectRenderer.drawIcon(mc, this, x, y);
		String label = ModEffects.label(stack);
		if (!label.isEmpty()) drawStringShadow(mc.font, label, x + 1, y + 10, 0xFFFFFFFF);
		GLRenderer.enableState(State.BLEND);
		GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
		drawRectWidthHeight(x, y, 20,
			(int) (20 - ((float) stack.getTimeLeft() / (float) stack.getDuration()) * 20), 0x80000000);
		ci.cancel();
	}

	@Inject(method = "drawTooltip", at = @At("HEAD"), cancellable = true)
	private void potions$tooltip(Minecraft mc, EffectStack effect, int mouseX, int mouseY, CallbackInfo ci) {
		if (!ModEffects.isPotionEffect(effect.getEffect())) return;

		StringBuilder sb = new StringBuilder(effect.getEffect().getName());
		String variant = ModEffects.variantName(effect);
		if (!variant.isEmpty()) sb.append(" (").append(variant).append(")");
		sb.append("\n(").append(effect.getTimeLeft() / 20).append("s)");
		new TooltipElement(mc).render(sb.toString(), mouseX, mouseY, 4, 4);
		ci.cancel();
	}
}
