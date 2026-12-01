package andres451.potionsmod.mixin.catalyst;

import andres451.potionsmod.hud.EffectsHudComponent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.renderer.GLRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sunsetsatellite.catalyst.effects.api.effect.EffectContainer;
import sunsetsatellite.catalyst.effects.api.effect.EffectStack;
import sunsetsatellite.catalyst.effects.api.effect.render.EffectRenderer;
import sunsetsatellite.catalyst.effects.api.effect.render.EffectRendererManager;

@Environment(EnvType.CLIENT)
@Mixin(value = EffectRendererManager.class, remap = false)
public abstract class EffectRendererManagerHudMixin {

	@Shadow protected abstract void drawTooltip(Minecraft mc, EffectStack effect, int mouseX, int mouseY);
	@Shadow protected abstract void drawEffectIcon(Minecraft mc, EffectRenderer<?> renderer, EffectStack stack,
												   int x, int y, int mouseX, int mouseY);

	@Unique private boolean potions$inner;
	@Unique private int potions$index;
	@Unique private EffectStack potions$tip;

	@Inject(method = "drawEffectIndicators", at = @At("HEAD"), cancellable = true)
	private void potions$wrap(EffectContainer<?> container, Minecraft mc, int mouseX, int mouseY,
							  float partialTick, CallbackInfo ci) {
		if (potions$inner || !EffectsHudComponent.active(mc)) return;

		int ox = EffectsHudComponent.offsetX(mc), oy = EffectsHudComponent.offsetY(mc);
		int realX = mouseX - ox, realY = mouseY - oy;
		int[] rowSpace = EffectsHudComponent.toRowSpace(realX, realY);

		potions$inner = true;
		potions$index = 0;
		potions$tip = null;
		GLRenderer.pushFrame();
		GLRenderer.modelM4f().translate((float) ox, (float) oy, 0.0F);
		try {
			((EffectRendererManager) (Object) this).drawEffectIndicators(container, mc, rowSpace[0], rowSpace[1], partialTick);
			if (potions$tip != null) {
				EffectsHudComponent.fitTooltip = true;
				this.drawTooltip(mc, potions$tip, realX, realY);
			}
		} finally {
			EffectsHudComponent.fitTooltip = false;
			potions$tip = null;
			GLRenderer.popFrame();
			potions$inner = false;
		}
		ci.cancel();
	}

	@Redirect(method = "drawEffectIndicators",
		at = @At(value = "INVOKE",
			target = "Lsunsetsatellite/catalyst/effects/api/effect/render/EffectRendererManager;drawEffectIcon(Lnet/minecraft/client/Minecraft;Lsunsetsatellite/catalyst/effects/api/effect/render/EffectRenderer;Lsunsetsatellite/catalyst/effects/api/effect/EffectStack;IIII)V"))
	private void potions$placeIcon(EffectRendererManager self, Minecraft mc, EffectRenderer<?> renderer,
								   EffectStack stack, int x, int y, int mouseX, int mouseY) {
		if (potions$inner) {
			int[] cell = EffectsHudComponent.cellOf(potions$index++);
			this.drawEffectIcon(mc, renderer, stack, cell[0], cell[1], mouseX, mouseY);
		} else {
			this.drawEffectIcon(mc, renderer, stack, x, y, mouseX, mouseY);
		}
	}

	@Redirect(method = "drawEffectIndicators",
		at = @At(value = "INVOKE",
			target = "Lsunsetsatellite/catalyst/effects/api/effect/render/EffectRendererManager;drawTooltip(Lnet/minecraft/client/Minecraft;Lsunsetsatellite/catalyst/effects/api/effect/EffectStack;II)V"))
	private void potions$deferTooltip(EffectRendererManager self, Minecraft mc, EffectStack effect, int mouseX, int mouseY) {
		if (potions$inner) potions$tip = effect;
		else this.drawTooltip(mc, effect, mouseX, mouseY);
	}
}
