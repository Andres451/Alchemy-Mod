package andres451.potionsmod.effect;

import static andres451.potionsmod.Config.*;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.registry.ModEffects;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;

public final class LapsusHelper {
	private LapsusHelper() {}

	public static double rangeFor(PotionVariant v) {
		return switch (v) {
			case DILUTED -> LAPSUS_DILUTED_RANGE;
			case DENSE -> LAPSUS_DENSE_RANGE;
			default -> LAPSUS_NORMAL_RANGE;
		};
	}

	public static double detectionRange(Player p) {
		return rangeFor(ModEffects.variantOf(p, ModEffects.INVISIBLE));
	}

	public static boolean isFullyInvisible(Player p) {
		return ModEffects.has(p, ModEffects.INVISIBLE) && detectionRange(p) <= 0;
	}

	public static boolean hidesFrom(Player p, Entity observer) {
		if (!ModEffects.has(p, ModEffects.INVISIBLE)) return false;
		double r = detectionRange(p);
		return r <= 0 || observer.distanceTo(p.x, p.y, p.z) > r;
	}
}
