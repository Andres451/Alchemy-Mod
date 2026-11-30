package andres451.potionsmod.mixin.vision;

import static andres451.potionsmod.Config.VISION_DILUTED_DISTANCE;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.registry.ModEffects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Environment(EnvType.CLIENT)
@Mixin(value = WorldRenderer.class, remap = false)
public abstract class WorldRendererMixinVision {
	@ModifyArg(method = "renderWorld",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/render/FogManager;setupFog(IFFLnet/minecraft/client/render/FogManager$FogState;)Lnet/minecraft/client/render/FogManager$FogState;"),
		index = 1)
	private float potions$blindness(float far) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.thePlayer != null
			&& ModEffects.has(mc.thePlayer, ModEffects.NIGHT_VISION)
			&& ModEffects.variantOf(mc.thePlayer, ModEffects.NIGHT_VISION) == PotionVariant.DILUTED) {
			return Math.min(far, (float) VISION_DILUTED_DISTANCE);
		}
		return far;
	}
}
