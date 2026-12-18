package andres451.potionsmod.effect;

import static andres451.potionsmod.Config.*;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.entity.MobSoulPig;
import andres451.potionsmod.registry.ModEffects;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import sunsetsatellite.catalyst.effects.api.effect.EffectStack;

public final class SoulHelper {
	private SoulHelper() {}

	public static void start(Player p, PotionVariant v) {
		ModEffects.give(p, ModEffects.SOUL, SOUL_DURATION, 1, v);
	}

	private static boolean isCarvedPumpkin(Block<?> b) {
		return b == Blocks.PUMPKIN_CARVED_IDLE;
		// TODO: || b == Blocks.PUMPKIN_CARVED_ACTIVE || b == Blocks.PUMPKIN_REDSTONE
	}

	public static void tick(Player p, EffectStack stack) {
		World w = p.world;
		if (w.isClientSide) return;
		if (stack.getTickCount() % SOUL_SCAN_INTERVAL != 0) return;
		switch (PotionVariant.fromStackAmount(stack.getAmount())) {
			case DILUTED -> convertPumpkins(p);
			default -> { } // TODO
		}
	}

	private static void convertPumpkins(Player p) {
		World w = p.world;
		int r = SOUL_RADIUS;
		int cx = MathHelper.floor(p.x), cy = MathHelper.floor(p.y), cz = MathHelper.floor(p.z);
		int done = 0;
		for (int x = cx - r; x <= cx + r && done < SOUL_MAX_CONVERSIONS; x++) {
			for (int y = cy - r; y <= cy + r && done < SOUL_MAX_CONVERSIONS; y++) {
				for (int z = cz - r; z <= cz + r && done < SOUL_MAX_CONVERSIONS; z++) {
					double dx = x + 0.5 - p.x, dy = y + 0.5 - p.y, dz = z + 0.5 - p.z;
					if (dx * dx + dy * dy + dz * dz > (double) r * r) continue;
					TilePos pos = new TilePos(x, y, z);
					if (!w.isBlockLoaded(x, y, z)) continue;
					if (!isCarvedPumpkin(w.getBlockType(pos))) continue;
					convert(w, pos);
					done++;
				}
			}
		}
	}

	private static void convert(World w, TilePos pos) {
		int meta = w.getBlockData(pos);
		w.setBlockTypeNotify(pos, Blocks.AIR);
		MobSoulPig pig = new MobSoulPig(w);
		pig.moveTo(pos.x + 0.5, pos.y, pos.z + 0.5, (meta & 3) * 90.0F, 0.0F);
		w.entityJoinedWorld(pig);
	}
}
