package andres451.potionsmod.mixin.vision;

import static andres451.potionsmod.Constants.*;

import andres451.potionsmod.effect.VisionClient;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.util.helper.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.useless.dragonfly.models.entity.StaticEntityModel;

@Environment(EnvType.CLIENT)
@Mixin(value = MobRenderer.class, remap = false)
public abstract class MobRendererGlowMixin<T extends Mob> extends EntityRenderer<T> {

	@Shadow protected abstract void preRenderTransform(T entity, double x, double y, double z, float yaw, float partialTick);
	@Shadow protected abstract int maxRenderLayer(T entity);
	@Shadow protected abstract StaticEntityModel getAndSetupModelForLayer(T entity, float scale, float partialTick, int layer);

	@Unique private static final int POTIONS_RING = 8;

	@Inject(method = "render(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/Mob;DDDFF)V",
		at = @At("HEAD"))
	private void potions$glow(TessellatorGeneral tessellator, T entity, double x, double y, double z,
							  float yaw, float partialTick, CallbackInfo ci) {
		if (!VisionClient.xrayTarget(entity)) return;

		float pulse = 0.8F + 0.2F * MathHelper.sin((entity.tickCount + partialTick) * 0.2F);
		float alpha = VISION_GLOW_A * pulse * VisionClient.fade(entity);
		double spread = VISION_GLOW_SPREAD;
		int layers = this.maxRenderLayer(entity);

		this.bindTexture("/assets/minecraft/textures/misc/white.png");
		GLRenderer.pushFrame();
		GLRenderer.setLightmapCoord2i(15, 15);
		GLRenderer.setShader(Shaders.COLOR_WORLD);
		GLRenderer.enableState(State.BLEND);
		GLRenderer.disableState(State.CULL_FACE);
		GLRenderer.disableState(State.DEPTH_TEST);
		GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE);
		GLRenderer.setDepthMask(false);
		GLRenderer.setColor4f(VISION_GLOW_R, VISION_GLOW_G, VISION_GLOW_B, alpha);
		try {
			for (int i = 0; i < POTIONS_RING + 2; i++) {
				double dx = 0.0, dy = 0.0, dz = 0.0;
				if (i < POTIONS_RING) {
					double a = i * (Math.PI * 2.0 / POTIONS_RING);
					dx = Math.cos(a) * spread;
					dz = Math.sin(a) * spread;
				} else {
					dy = i == POTIONS_RING ? spread : -spread;
				}
				GLRenderer.pushFrame();
				this.preRenderTransform(entity, x + dx, y + dy, z + dz, yaw, partialTick);
				for (int layer = 0; layer <= layers; layer++) {
					StaticEntityModel model = this.getAndSetupModelForLayer(entity, 1.0F, partialTick, layer);
					if (model != null) model.render();
				}
				GLRenderer.popFrame();
			}
		} finally {
			GLRenderer.enableState(State.DEPTH_TEST);
			GLRenderer.setDepthMask(true);
			GLRenderer.enableState(State.CULL_FACE);
			GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
			GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			GLRenderer.popFrame();
		}
	}
}
