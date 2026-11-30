package andres451.potionsmod.effect;

import static andres451.potionsmod.Config.VISION_DENSE_ENTITY_RADIUS;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.registry.ModEffects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;

@Environment(EnvType.CLIENT)
public final class VisionClient {
	private VisionClient() {}

	public static boolean xrayTarget(Entity e) {
		if (!(e instanceof Mob) || e instanceof Player) return false;
		Player me = Minecraft.getMinecraft().thePlayer;
		if (me == null || !ModEffects.has(me, ModEffects.NIGHT_VISION)) return false;
		if (ModEffects.variantOf(me, ModEffects.NIGHT_VISION) != PotionVariant.DENSE) return false;
		return me.distanceToSqr(e) <= VISION_DENSE_ENTITY_RADIUS * VISION_DENSE_ENTITY_RADIUS;
	}

	public static float fade(Entity e) {
		Player me = Minecraft.getMinecraft().thePlayer;
		double d = Math.sqrt(me.distanceToSqr(e));
		return (float) (1.0 - 0.6 * Math.min(1.0, d / VISION_DENSE_ENTITY_RADIUS));
	}
}
