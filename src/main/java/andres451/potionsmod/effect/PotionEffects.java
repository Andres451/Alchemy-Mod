package andres451.potionsmod.effect;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.d_interface.IDimensionHop;
import andres451.potionsmod.d_interface.ISomnia;
import andres451.potionsmod.d_interface.ITeleportSync;
import andres451.potionsmod.registry.ModEffects;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicPortal;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.entity.player.Player;

import static andres451.potionsmod.Config.*;
import static andres451.potionsmod.registry.ModEffects.*;

import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.util.phys.HitResult;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.provider.ChunkProvider;
import net.minecraft.core.world.pos.ChunkPos;
import net.minecraft.core.world.pos.TilePos;
import org.joml.primitives.AABBd;

import java.util.ArrayList;

public class PotionEffects {
	public static void apply(String color, Player player, PotionVariant v) {
		switch (color) {
			case "red":     ModEffects.give(player, DAMAGE_BOOST, DAMAGE_BOOST_DURATION, 1, v); break;
			case "green":   ModEffects.give(player, REGEN, REGEN_DURATION, 1, v); break;
			case "blue":    ModEffects.give(player, SPEED, SPEED_DURATION, 1, v); break;
			case "purple":  ModEffects.give(player, DIG_SPEED, DIG_SPEED_DURATION, 1, v); break;
			case "yellow":  ModEffects.give(player, RESISTANCE, RESISTANCE_DURATION, 1, v); break;
			case "orange":  ModEffects.give(player, SMALL, SMALL_DURATION, 1, v);break;
			case "cyan":    ModEffects.give(player, NIGHT_VISION, VISION_DURATION, 1, v);break;
			case "lime":    ModEffects.give(player, INVISIBLE, LAPSUS_DURATION, 1, v);break;
			case "skyblue": ModEffects.give(player, FLIGHT, FLIGHT_DURATION, 1, v);break;
			case "magenta":
				ModEffects.give(player, INVENTORY, INVENTORY_DURATION, 1, v);
				if (v == PotionVariant.DENSE) sendNearbyItemsToSpawn(player);
				break;
			case "pink":    ModEffects.give(player, SOMNIA, SOMNIA_DURATION, 1, v); break;
			case "lightmagenta": ModEffects.give(player, REACH, REACH_DURATION, 1, v); break;
			case "lightcyan": ModEffects.give(player, VINES, VINES_DURATION, 1, v); break;
			case "bronze": ModEffects.give(player, FARM, FARM_DURATION, 1, v); break;
			case "ultramarine": startAstral(player, v); break;
			case "black": startReposition(player, v); break;
			case "chartreuse": startPopping(player, v); break;
			case "brown": startMortality(player, v); break;
			case "crimson": BloodHelper.start(player, v); break;
			case "turquoise": SoulHelper.start(player, v); break;
			case "white":
				POPPING_ORIGIN.remove(player);
				ModEffects.clear(player);
				break;
			default: break;
		}
	}

	// WARP

	private static final java.util.Map<Player, double[]> REPOSITION_TARGETS = new java.util.WeakHashMap<>();
	private static final int WARP_RANDOM_ATTEMPTS = 40;
	private static final int WARP_RANDOM_VERTICAL = 40;
	private static final String REPOSITION_SOUND = "potionsmod:teleport";

	private static void startReposition(Player p, PotionVariant v) {
		double[] spot = v == PotionVariant.DILUTED ? randomSpot(p) : aimedSpot(p);
		if (spot == null && v == PotionVariant.DILUTED) spot = randomAirSpot(p);
		if (spot == null) {
			return;
		}
		REPOSITION_TARGETS.put(p, new double[]{spot[0], spot[1], spot[2], p.dimension, v.ordinal()});
		ModEffects.give(p, REPOSITION, WARP_DURATION, 1, v);
	}

	private static double[] randomSpot(Player p) {
		World w = p.world;
		double r = Math.max(1.0, WARP_DILUTED_RADIUS);
		int py = MathHelper.floor(p.bb.minY);
		for (int i = 0; i < WARP_RANDOM_ATTEMPTS; i++) {
			double angle = Math.random() * Math.PI * 2.0;
			double dist = Math.sqrt(Math.random()) * r;
			int x = MathHelper.floor(p.x + Math.cos(angle) * dist);
			int z = MathHelper.floor(p.z + Math.sin(angle) * dist);
			if (!w.isBlockLoaded(x, py, z)) loadChunk(w, x, z);
			int y = findStandingY(w, x, py, z);
			if (y != Integer.MIN_VALUE) return new double[]{x + 0.5, y + 0.1, z + 0.5};
		}
		return null;
	}

	private static int findStandingY(World w, int x, int py, int z) {
		for (int off = 0; off <= WARP_RANDOM_VERTICAL; off++) {
			if (isStandable(w, x, py + off, z)) return py + off;
			if (off > 0 && isStandable(w, x, py - off, z)) return py - off;
		}
		return Integer.MIN_VALUE;
	}

	private static boolean isStandable(World w, int x, int y, int z) {
		if (y < 1) return false;
		if (!w.isAirBlock(new TilePos(x, y, z)) || !w.isAirBlock(new TilePos(x, y + 1, z))) return false;
		Block<?> floor = w.getBlockType(new TilePos(x, y - 1, z));
		return floor != null && floor.isCubeShaped() && floor != Blocks.SPIKES
			&& floor.getMaterial() != Materials.LAVA && floor.getMaterial() != Materials.WATER && floor.getMaterial() != Materials.ACID;
	}

	private static double[] randomAirSpot(Player p) {
		World w = p.world;
		double r = Math.max(1.0, WARP_DILUTED_RADIUS);
		int y = MathHelper.floor(p.bb.minY);
		for (int i = 0; i < WARP_RANDOM_ATTEMPTS; i++) {
			double angle = Math.random() * Math.PI * 2.0;
			double dist = Math.sqrt(Math.random()) * r;
			int x = MathHelper.floor(p.x + Math.cos(angle) * dist);
			int z = MathHelper.floor(p.z + Math.sin(angle) * dist);
			if (!w.isBlockLoaded(x, y, z)) loadChunk(w, x, z);
			if (w.isAirBlock(new TilePos(x, y, z)) && w.isAirBlock(new TilePos(x, y + 1, z))) {
				return new double[]{x + 0.5, y, z + 0.5};
			}
		}
		return null;
	}

	private static double[] aimedSpot(Player p) {
		World w = p.world;
		double range = WARP_RANGE;
		HitResult hit = p.rayCast(range, 1.0F, false, false, true);
		var look = p.getViewVector(1.0F);
		double x, y, z;
		if (hit == null) {
			var eye = p.getPosition(1.0F, true);
			x = eye.x() + look.x() * range;
			y = eye.y() + look.y() * range;
			z = eye.z() + look.z() * range;
		} else {
			x = hit.location.x() - look.x() * 0.6;
			y = hit.location.y() - look.y() * 0.6;
			z = hit.location.z() - look.z() * 0.6;
		}
		int bx = MathHelper.floor(x), by = MathHelper.floor(y), bz = MathHelper.floor(z);
		if (hit == null) {
			loadChunk(w, bx, bz);
			by = aboveGround(w, bx, by, bz);
		}
		if (!w.isAirBlock(new TilePos(bx, by, bz)) || !w.isAirBlock(new TilePos(bx, by + 1, bz))) by += 1;
		return new double[]{x, by, z};
	}

	private static int aboveGround(World w, int x, int y, int z) {
		if (w.getWorldType().hasCeiling()) {
			int found = findStandingY(w, x, y, z);
			return found != Integer.MIN_VALUE ? found : y;
		}
		int top = w.findTopSolidBlock(x, z);
		return y <= top ? top : y;
	}

	public static void finishReposition(Player p) {
		double[] t = REPOSITION_TARGETS.remove(p);
		if (t == null || (int) t[3] != p.dimension) return;
		loadChunk(p.world, MathHelper.floor(t[0]), MathHelper.floor(t[2]));

		p.world.playSoundAtEntity(null, p, REPOSITION_SOUND, 0.7F, 0.6F);

		p.moveTo(t[0], t[1], t[2], p.yRot, p.xRot);
		if (p instanceof ITeleportSync s) s.potions$syncTeleport();
		p.fallDistance = 0.0F;

		p.world.playSoundAtEntity(null, p, REPOSITION_SOUND, 0.7F, 1.0F);

		if ((int) t[4] == PotionVariant.DENSE.ordinal()) {
			SomniaHelper.explodeSafely(p, (float) WARP_DENSE_EXPLOSION_POWER);
			p.xd = p.yd = p.zd = 0.0;
		}
	}

	// ASTRAL

	private static void startAstral(Player p, PotionVariant v) {
		ModEffects.give(p, ASTRAL, ASTRAL_DURATION, 1, v);
	}

	// RECALL

	public record Hop(int dim, int mode, double x, double y, double z) {}

	private static final java.util.Map<Player, double[]> POPPING_ORIGIN = new java.util.WeakHashMap<>();

	private static void loadChunk(World w, int x, int z) {
		ChunkProvider cp = w.getChunkProvider();
		ChunkPos pos = new ChunkPos(x >> 4, z >> 4);
		cp.setCurrentChunkOver(pos);
		cp.prepareChunk(pos, true);
	}

	public static double[] destination(World w, Hop h) {
		if (h.mode() == 0) { // COORDS: SOMNIA OR DRINK POINT
			loadChunk(w, MathHelper.floor(h.x()), MathHelper.floor(h.z()));
			return new double[]{h.x(), h.y(), h.z()};
		}
		TilePos pos = null;
		if (h.mode() == 1) { // VALID BED
			TilePos sp = new TilePos(MathHelper.floor(h.x()), MathHelper.floor(h.y()), MathHelper.floor(h.z()));
			loadChunk(w, sp.x, sp.z);
			pos = Player.getValidBedSpawnCoordinates(w, sp);
		}
		if (pos == null) { // SPAWN POINT
			TilePos ws = w.getSpawnPoint();
			loadChunk(w, ws.x, ws.z);
			int ty = w.findTopSolidBlock(ws.x, ws.z);
			if (ty > 0) pos = new TilePos(ws.x, ty, ws.z);
		}
		return pos == null ? null : new double[]{pos.x + 0.5, pos.y + 0.1, pos.z + 0.5};
	}

	private static boolean travel(Player p, Hop h) {
		if (p.dimension != h.dim()) {
			((IDimensionHop) p).potions$hop(h);
			return true;
		}
		double[] d = destination(p.world, h);
		if (d == null) return false;
		p.moveTo(d[0], d[1], d[2], p.yRot, p.xRot);
		if (p instanceof ITeleportSync s) s.potions$syncTeleport();
		return true;
	}

	private static void startPopping(Player p, PotionVariant v) {
		if (POPPING_ORIGIN.containsKey(p)) return;
		Hop h = spawnHop(p);

		POPPING_ORIGIN.put(p, new double[]{p.x, p.y, p.z, p.yRot, p.xRot, p.dimension});
		if (!travel(p, h)) { POPPING_ORIGIN.remove(p); return; }
		p.fallDistance = 0.0F;
		p.world.playSoundAtEntity(null, p, REPOSITION_SOUND, 1.0F, 1.0F);
		ModEffects.give(p, POPPING, POPPING_DURATION, 1, v);
		if (v == PotionVariant.DENSE) p.heal(p.getMaxHealth());
	}

	public static void finishPopping(Player p) {
		double[] o = POPPING_ORIGIN.remove(p);
		if (o == null) return;
		travel(p, new Hop((int) o[5], 0, o[0], o[1], o[2]));
		p.fallDistance = 0.0F;
		p.world.playSoundAtEntity(null, p, REPOSITION_SOUND, 1.0F, 1.0F);
	}

	private static Hop spawnHop(Player p) {
		int bedDim = ((ISomnia) p).potions$getBedlessDim();
		int dim = bedDim >= 0 ? bedDim : 0;
		TilePos sp = p.getPlayerSpawnPoint();
		return (bedDim >= 0 && sp != null) ? new Hop(dim, 0, sp.x + 0.5, sp.y + 0.1, sp.z + 0.5)
			: sp != null ? new Hop(dim, 1, sp.x, sp.y, sp.z)
			: new Hop(dim, 2, 0, 0, 0);
	}

	// INVENTORY

	private static void sendNearbyItemsToSpawn(Player p) {
		World w = p.world;
		if (w.isClientSide) return;

		Hop h = spawnHop(p);
		boolean sameDimension = h.dim() == p.dimension;
		double[] dest = sameDimension ? destination(w, h) : portalDestination(p);
		if (dest == null) {
			return;
		}

		double r = INVENTORY_DENSE_RADIUS;
		AABBd box = new AABBd(p.x, p.y, p.z, p.x, p.y, p.z);
		MathHelper.aabbGrow(box, r, r, r, box);

		int moved = 0;
		for (EntityItem e : new ArrayList<>(w.getEntitiesWithinAABB(EntityItem.class, box))) {
			if (e.removed || e.distanceTo(p.x, p.y, p.z) > r) continue;
			e.setPos(dest[0], dest[1], dest[2]);
			e.xd = 0; e.yd = 0; e.zd = 0;
			moved++;
		}
		if (moved > 0) w.playSoundAtEntity(null, p, REPOSITION_SOUND, 0.7F, 1.4F);
	}

	private static final java.util.Map<java.util.UUID, java.util.Map<Integer, int[]>> PORTALS =
		new java.util.concurrent.ConcurrentHashMap<>();

	private static TilePos findPortalBlock(Player p) {
		World w = p.world;
		int x0 = MathHelper.floor(p.bb.minX) - 1, x1 = MathHelper.floor(p.bb.maxX) + 1;
		int y0 = MathHelper.floor(p.bb.minY) - 1, y1 = MathHelper.floor(p.bb.maxY) + 1;
		int z0 = MathHelper.floor(p.bb.minZ) - 1, z1 = MathHelper.floor(p.bb.maxZ) + 1;
		double cy = p.bb.minY + 1.0;
		TilePos best = null;
		double bestD = Double.MAX_VALUE;
		for (int x = x0; x <= x1; x++) {
			for (int y = y0; y <= y1; y++) {
				for (int z = z0; z <= z1; z++) {
					TilePos t = new TilePos(x, y, z);
					if (!Block.hasLogicClass(w.getBlockType(t), BlockLogicPortal.class)) continue;
					double dx = x + 0.5 - p.x, dy = y + 0.5 - cy, dz = z + 0.5 - p.z;
					double d = dx * dx + dy * dy + dz * dz;
					if (d < bestD) { bestD = d; best = t; }
				}
			}
		}
		return best;
	}

	public static void rememberPortal(Player p) {
		if (p.world.isClientSide || p.uuid == null) return;
		TilePos t = findPortalBlock(p);
		if (t == null) return;
		int[] pos = {t.x, t.y, t.z};
		int[] old = portalOf(p.uuid, p.dimension);
		if (old != null && java.util.Arrays.equals(old, pos)) return;
		setPortal(p.uuid, p.dimension, pos);
	}

	private static double[] portalDestination(Player p) {
		int[] pos = portalOf(p.uuid, p.dimension);
		if (pos == null) {
			return null;
		}
		World w = p.world;
		double[] d = destination(w, new Hop(p.dimension, 0, pos[0] + 0.5, pos[1] + 0.1, pos[2] + 0.5));
		if (!Block.hasLogicClass(w.getBlockType(new TilePos(pos[0], pos[1], pos[2])), BlockLogicPortal.class)) {
			forgetPortal(p.uuid, p.dimension);
			return null;
		}
		return d;
	}

	public static int[] portalOf(java.util.UUID id, int dim) {
		if (id == null) return null;
		java.util.Map<Integer, int[]> m = PORTALS.get(id);
		return m == null ? null : m.get(dim);
	}

	public static void setPortal(java.util.UUID id, int dim, int[] pos) {
		if (id == null) return;
		PORTALS.computeIfAbsent(id, k -> new java.util.concurrent.ConcurrentHashMap<>()).put(dim, pos);
	}

	private static void forgetPortal(java.util.UUID id, int dim) {
		java.util.Map<Integer, int[]> m = PORTALS.get(id);
		if (m != null) m.remove(dim);
	}

	// MORTALITY

	private static void startMortality(Player p, PotionVariant v) {
		ModEffects.give(p, MORTALITY, MORTALITY_DURATION, 1, v);
		if (v == PotionVariant.DENSE) {
			int ticks = Math.max(1, (int) Math.round(MORTALITY_DURATION * v.duration()));
			ModEffects.give(p, DAMAGE_BOOST, ticks, 1, PotionVariant.NORMAL);
			ModEffects.give(p, SPEED, ticks, 1, PotionVariant.NORMAL);
		}
	}

	static void ejectFromWalls(Player p) {
		World w = p.world;
		int x = MathHelper.floor(p.x), z = MathHelper.floor(p.z), py = MathHelper.floor(p.bb.minY);
		int y = findStandingY(w, x, py, z);
		if (y == Integer.MIN_VALUE) y = w.findTopSolidBlock(x, z);
		if (y <= 0) return;
		p.moveTo(x + 0.5, y + 0.1, z + 0.5, p.yRot, p.xRot);
		if (p instanceof ITeleportSync s) s.potions$syncTeleport();
		p.fallDistance = 0.0F;
	}
}
