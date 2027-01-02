package andres451.potionsmod.effect;

import static andres451.potionsmod.Config.*;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.entity.MobSoulCreeper;
import andres451.potionsmod.entity.MobSoulPig;
import andres451.potionsmod.entity.MobSoulStatue;
import andres451.potionsmod.registry.ModEffects;
import java.util.ArrayList;
import java.util.function.Predicate;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityStatue;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.entity.projectile.ProjectileArrow;
import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.joml.primitives.AABBd;
import sunsetsatellite.catalyst.effects.api.effect.EffectStack;

public final class SoulHelper {
	private SoulHelper() {}

	private interface Converter {
		boolean convert(World w, TilePos pos, Player owner);
	}

	public static void start(Player p, PotionVariant v) {
		ModEffects.give(p, ModEffects.SOUL, SOUL_DURATION, 1, v);
	}

	private static boolean isCarvedPumpkin(Block<?> b) {
		return b == Blocks.PUMPKIN_CARVED_IDLE;
		// TODO: || b == Blocks.PUMPKIN_CARVED_ACTIVE || b == Blocks.PUMPKIN_REDSTONE
	}

	private static boolean isValidMaterial(Block<?> b) {
		if (b.isCubeShaped()) return false;
		return b == Blocks.FLOWER_ORANGE;
	}

	private static boolean isStatueLower(Block<?> b) {
		return MobSoulStatue.materialOf(b) >= 0;
	}

	public static void tick(Player p, EffectStack stack) {
		World w = p.world;
		if (w.isClientSide) return;
		if (stack.getTickCount() % SOUL_SCAN_INTERVAL != 0) return;
		switch (PotionVariant.fromStackAmount(stack.getAmount())) {
			case DILUTED -> scan(p, SoulHelper::isCarvedPumpkin, SOUL_MAX_CONVERSIONS, SoulHelper::spawnPig);
			case DENSE -> scan(p, SoulHelper::isValidMaterial, SOUL_MAX_CONVERSIONS, SoulHelper::spawnChickenCreeper);
			case NORMAL -> scan(p, SoulHelper::isStatueLower, SOUL_MAX_CONVERSIONS, SoulHelper::spawnStatue);
			default -> { }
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
					if (conv.convert(w, pos, p)) done++;
				}
			}
		}
	}

	private static boolean spawnPig(World w, TilePos pos, Player owner) {
		int meta = w.getBlockData(pos);
		w.setBlockTypeNotify(pos, Blocks.AIR);
		MobSoulPig pig = new MobSoulPig(w);
		pig.moveTo(pos.x + 0.5, pos.y, pos.z + 0.5, (meta & 3) * 90.0F, 0.0F);
		w.entityJoinedWorld(pig);
		return true;
	}

	private static boolean spawnChickenCreeper(World w, TilePos pos, Player owner) {
		w.setBlockTypeNotify(pos, Blocks.AIR);
		MobSoulCreeper c = new MobSoulCreeper(w);
		c.setOwnerUuid(owner.uuid);
		c.moveTo(pos.x + 0.5, pos.y, pos.z + 0.5, w.rand.nextFloat() * 360.0F, 0.0F);
		w.entityJoinedWorld(c);
		return true;
	}

	private static boolean spawnStatue(World w, TilePos pos, Player owner) {
		int mat = MobSoulStatue.materialOf(w.getBlockType(pos));
		if (mat < 0) return false;
		TilePos up = new TilePos(pos.x, pos.y + 1, pos.z);
		if (w.getBlockType(up) != MobSoulStatue.upperBlock(mat)) return false;
		TileEntity te = w.getTileEntity(pos);
		if (!(te instanceof TileEntityStatue st)) return false;

		int meta = w.getBlockData(pos);
		MobSoulStatue e = new MobSoulStatue(w);
		e.setupFrom(st, mat, meta, owner.uuid);
		e.moveTo(pos.x + 0.5, pos.y, pos.z + 0.5, e.yRot, 0.0F);

		for (HumanArmorShape s : HumanArmorShape.values()) st.setItemInArmorSlot(s, null);
		st.setHeldItem(null);
		w.setBlockTypeNotify(pos, Blocks.AIR);
		w.entityJoinedWorld(e);
		return true;
	}

	public static void end(Player owner) {
		World w = owner.world;
		if (w.isClientSide || owner.uuid == null) return;
		for (Entity e : new ArrayList<>(w.getLoadedEntityList())) {
			if (e instanceof MobSoulStatue s && !s.removed && owner.uuid.equals(s.getOwnerUuid())) s.revert();
		}
	}

	public static void alertMinions(Player owner, Entity attacker) {
		if (attacker == null || owner.uuid == null || owner.world.isClientSide) return;
		if (attacker instanceof ProjectileArrow a && a.owner != null) attacker = a.owner;
		if (attacker == owner || attacker instanceof MobSoulCreeper || !attacker.isAlive()) return;
		if (attacker instanceof MobSoulStatue as && owner.uuid.equals(as.getOwnerUuid())) return;

		AABBd box = MathHelper.aabbGrow(new AABBd(owner.x, owner.y, owner.z, owner.x, owner.y, owner.z),
			32.0, 16.0, 32.0, new AABBd());
		for (MobSoulCreeper m : owner.world.getEntitiesWithinAABB(MobSoulCreeper.class, box)) {
			if (owner.uuid.equals(m.getOwnerUuid())) m.setTarget(attacker);
		}
		for (MobSoulStatue m : owner.world.getEntitiesWithinAABB(MobSoulStatue.class, box)) {
			if (owner.uuid.equals(m.getOwnerUuid()) && m != attacker) m.setTarget(attacker);
		}
	}
}
