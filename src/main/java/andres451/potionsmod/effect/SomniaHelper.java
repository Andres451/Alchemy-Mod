package andres451.potionsmod.effect;

import static andres451.potionsmod.Config.*;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.registry.ModEffects;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

public final class SomniaHelper {
	private SomniaHelper() {}

	private static Player exploding;
	private static final Block<?> FLOOR_BLOCK = Blocks.RUBYGLASS_COLUMN;

	public static boolean isImmune(Player p) {
		if (exploding == p) return true;
		return ModEffects.has(p, ModEffects.SOMNIA)
			&& ModEffects.variantOf(p, ModEffects.SOMNIA) == PotionVariant.DENSE;
	}

	public static void buildCapsule(World w, int bx, int by, int bz) {
		if (w.isClientSide) return;
		int r = Math.max(0, SOMNIA_CAPSULE_RADIUS);
		int h = Math.max(1, SOMNIA_CAPSULE_HEIGHT);
		int edge = r + 1;
		int placed = 0;
		for (int dy = 0; dy < h; dy++) {
			for (int dx = -edge; dx <= edge; dx++) {
				for (int dz = -edge; dz <= edge; dz++) {
					boolean onX = Math.abs(dx) == edge, onZ = Math.abs(dz) == edge;
					if ((!onX && !onZ) || (onX && onZ)) continue;
					if (place(w, bx + dx, by + dy, bz + dz, Blocks.RUBYGLASS_COLUMN)) placed++;
				}
			}
		}
		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				if (place(w, bx + dx, by - 1, bz + dz, FLOOR_BLOCK)) placed++;
				if (place(w, bx + dx, by + h, bz + dz, FLOOR_BLOCK)) placed++;
			}
		}
	}

	public static void explodeSafely(Player p) {
		World w = p.world;
		if (w.isClientSide) return;
		exploding = p;
		try {
			w.createExplosion(null, p.x, p.y, p.z, (float) SOMNIA_DENSE_EXPLOSION_POWER, true, false);
		} finally {
			exploding = null;
		}
	}

	private static boolean place(World w, int x, int y, int z, Block<?> block) {
		TilePos pos = new TilePos(x, y, z);
		return w.isAirBlock(pos) && w.setBlockTypeNotify(pos, block);
	}

	public static void placeFloor(World w, int bx, int by, int bz) {
		if (w.isClientSide) return;
		boolean ok = place(w, bx, by - 1, bz, FLOOR_BLOCK);
	}
}
