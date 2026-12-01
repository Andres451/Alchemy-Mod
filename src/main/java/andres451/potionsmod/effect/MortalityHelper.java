package andres451.potionsmod.effect;

import static andres451.potionsmod.Config.*;
import static andres451.potionsmod.Constants.FLIGHT_IDLE_SPEED;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.registry.ModEffects;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.player.gamemode.Gamemodes;
import net.minecraft.core.world.World;

public final class MortalityHelper {
	private MortalityHelper() {}

	private static final String THUNDER = "ambient.weather.thunder";
	public static void goHardcore(Player p) {
		if (p.getGamemode().hasPermaDeath()) return;
		p.setGamemode(Gamemodes.HARDCORE);
		hardcoreSound(p);
	}

	private static void hardcoreSound(Player p) {
		World w = p.world;
		w.playSoundAtEntity(null, p, THUNDER, 4.0F, 0.20F);
		w.playSoundAtEntity(null, p, THUNDER, 4.0F, 0.35F);
		w.playSoundAtEntity(null, p, THUNDER, 4.0F, 0.50F);
	}

	public static boolean isImmune(Player p) {
		return ModEffects.has(p, ModEffects.MORTALITY)
			&& ModEffects.variantOf(p, ModEffects.MORTALITY) == PotionVariant.DENSE;
	}

	public static void ghostFlightTick(Player p) {
		if (p.vehicle != null || p.isPlayerSleeping()) return;
		if (!p.hasNoPhysics()) p.setNoclip(true);
		p.fallDistance = 0.0F;
		if (p.isJumping()) p.yd = FLIGHT_UP_SPEED;
		else if (p.isSneaking()) p.yd = FLIGHT_DOWN_SPEED;
		else p.yd = FLIGHT_IDLE_SPEED;
		p.flySpeed = FLIGHT_SPEED;
	}

	public static void endGhost(Player p) {
		if (!p.hasNoPhysics() || p.getGamemode().hasPlayerFlight()) return;
		p.setNoclip(false);
		if (!p.world.isClientSide && p.isInWall()) PotionEffects.ejectFromWalls(p);
	}
}
