package andres451.potionsmod.effect;

import static andres451.potionsmod.Config.*;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.entity.MobSoulCreeper;
import andres451.potionsmod.entity.MobSoulPig;
import andres451.potionsmod.registry.ModEffects;
import java.util.function.Predicate;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.entity.projectile.ProjectileArrow;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.joml.primitives.AABBd;
import sunsetsatellite.catalyst.effects.api.effect.EffectStack;

public final class SoulHelper {
	//TODO: refactor
	private SoulHelper() {}

	private interface Converter {
		void convert(World w, TilePos pos, int meta, Player owner);
	}

	public static void start(Player p, PotionVariant v) {
		ModEffects.give(p, ModEffects.SOUL, SOUL_DURATION, 1, v);
	}

	private static boolean isCarvedPumpkin(Block<?> b) {
		return b == Blocks.PUMPKIN_CARVED_IDLE;
		// TODO: || b == Blocks.PUMPKIN_CARVED_ACTIVE || b == Blocks.PUMPKIN_REDSTONE
	}

	private static boolean isTallGrass(Block<?> b) {
		if (b.isCubeShaped()) return false;
		return b == Blocks.TALLGRASS_FERN || b == Blocks.SPINIFEX || b == Blocks.TALLGRASS;
	}

	public static void tick(Player p, EffectStack stack) {
		World w = p.world;
		if (w.isClientSide) return;
		if (stack.getTickCount() % SOUL_SCAN_INTERVAL != 0) return;
		switch (PotionVariant.fromStackAmount(stack.getAmount())) {
			case DILUTED -> scan(p, SoulHelper::isCarvedPumpkin, SOUL_MAX_CONVERSIONS, SoulHelper::spawnPig);
			case DENSE -> scan(p, SoulHelper::isTallGrass, SOUL_MAX_CONVERSIONS, SoulHelper::spawnChickenCreeper);
			default -> { } // TODO
		}
	}

	private static void scan(Player p, Predicate<Block<?>> match, int maxDone, Converter conv) {
		if (maxDone <= 0) return;
		World w = p.world;
		int r = SOUL_RADIUS;
		int cx = MathHelper.floor(p.x), cy = MathHelper.floor(p.y), cz = MathHelper.floor(p.z);
		int done = 0;
		for (int x = cx - r; x <= cx + r && done < maxDone; x++) {
			for (int y = cy - r; y <= cy + r && done < maxDone; y++) {
				for (int z = cz - r; z <= cz + r && done < maxDone; z++) {
					double dx = x + 0.5 - p.x, dy = y + 0.5 - p.y, dz = z + 0.5 - p.z;
					if (dx * dx + dy * dy + dz * dz > (double) r * r) continue;
					if (!w.isBlockLoaded(x, y, z)) continue;
					TilePos pos = new TilePos(x, y, z);
					Block<?> b = w.getBlockType(pos);
					if (b == null || !match.test(b)) continue;
					int meta = w.getBlockData(pos);
					w.setBlockTypeNotify(pos, Blocks.AIR);
					conv.convert(w, pos, meta, p);
					done++;
				}
			}
		}
	}

	private static void spawnPig(World w, TilePos pos, int meta, Player owner) {
		MobSoulPig pig = new MobSoulPig(w);
		pig.moveTo(pos.x + 0.5, pos.y, pos.z + 0.5, (meta & 3) * 90.0F, 0.0F);
		w.entityJoinedWorld(pig);
	}

	private static void spawnChickenCreeper(World w, TilePos pos, int meta, Player owner) {
		MobSoulCreeper c = new MobSoulCreeper(w);
		c.setOwnerUuid(owner.uuid);
		c.moveTo(pos.x + 0.5, pos.y, pos.z + 0.5, w.rand.nextFloat() * 360.0F, 0.0F);
		w.entityJoinedWorld(c);
	}

	public static void alertMinions(Player owner, Entity attacker) {
		if (attacker == null || owner.uuid == null || owner.world.isClientSide) return;
		if (attacker instanceof ProjectileArrow a && a.owner != null) attacker = a.owner;
		if (attacker == owner || attacker instanceof MobSoulCreeper || !attacker.isAlive()) return;

		AABBd box = MathHelper.aabbGrow(new AABBd(owner.x, owner.y, owner.z, owner.x, owner.y, owner.z),
			32.0, 16.0, 32.0, new AABBd());
		for (MobSoulCreeper m : owner.world.getEntitiesWithinAABB(MobSoulCreeper.class, box)) {
			if (owner.uuid.equals(m.getOwnerUuid())) m.setTarget(attacker);
		}
	}
}
