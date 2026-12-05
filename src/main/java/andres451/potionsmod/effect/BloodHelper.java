package andres451.potionsmod.effect;

import static andres451.potionsmod.Config.*;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.registry.ModEffects;
import andres451.potionsmod.registry.ModItems;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import sunsetsatellite.catalyst.effects.api.effect.EffectContainer;
import sunsetsatellite.catalyst.effects.api.effect.EffectStack;
import sunsetsatellite.catalyst.effects.api.effect.IHasEffects;

public final class BloodHelper {
	private BloodHelper() {}

	private static final class Hist {
		final int[] h;
		int pos;
		Hist(int n) { h = new int[Math.max(1, n)]; Arrays.fill(h, -1); }
		void push(int v) { h[pos] = v; pos = (pos + 1) % h.length; }
		int max() { int m = -1; for (int v : h) if (v > m) m = v; return m; }
	}

	private static final Map<UUID, Hist> HIST = new ConcurrentHashMap<>();

	public static void start(Player p, PotionVariant v) {
		ModEffects.give(p, ModEffects.BLOOD, BLOOD_DURATION, 1, v);
		if (p.uuid != null) HIST.remove(p.uuid);
	}

	private static int totalTicks(PotionVariant v) {
		return Math.max(1, (int) Math.round(BLOOD_DURATION * v.duration()));
	}

	public static void tick(Player p, EffectStack stack) {
		if (p.world.isClientSide || p.uuid == null) return;
		if (PotionVariant.fromStackAmount(stack.getAmount()) != PotionVariant.DILUTED) return;
		HIST.computeIfAbsent(p.uuid, k -> new Hist(BLOOD_DILUTED_WINDOW)).push(p.getHealth());
	}

	public static void onHit(Player p, Mob target, int dealt) {
		if (!ModEffects.has(p, ModEffects.BLOOD)) return;
		switch (ModEffects.variantOf(p, ModEffects.BLOOD)) {
			case DENSE -> p.heal(Math.max(1, (int) Math.round(dealt * BLOOD_DENSE_STEAL)));
			case DILUTED -> dilutedHeal(p);
			default -> dropBlood(target);
		}
	}

	private static void dilutedHeal(Player p) {
		if (p.uuid == null) return;
		Hist h = HIST.get(p.uuid);
		if (h == null) return;
		int recoverable = Math.min(p.getMaxHealth(), h.max()) - p.getHealth();
		if (recoverable <= 0) return;
		p.heal(Math.min(BLOOD_DILUTED_HEAL, recoverable));
	}

	private static void dropBlood(Mob target) {
		if (!BLOOD_MOBS.contains(target.getClass().getSimpleName())) return;
		if (Math.random() >= BLOOD_DROP_CHANCE) return;
		EntityItem e = new EntityItem(target.world, target.x, target.y + target.bbHeight * 0.5, target.z,
			new ItemStack(ModItems.blood, 1, 0));
		e.pickupDelay = 10;
		e.lifetime = BLOOD_LIFETIME;
		target.world.entityJoinedWorld(e);
	}

	private static EffectStack bloodStack(Player p) {
		EffectContainer<?> c = ((IHasEffects<?>) p).getContainer();
		if (c == null) return null;
		for (EffectStack s : c.getEffects()) {
			if (s.getEffect() == ModEffects.BLOOD) return s;
		}
		return null;
	}

	public static void pickup(Player p, EntityItem e) {
		if (e.pickupDelay > 0 || e.item == null || e.item.stackSize <= 0) return;
		int n = e.item.stackSize;
		int heal = Math.max(1, BLOOD_HEAL);
		int missing = Math.max(0, p.getMaxHealth() - p.getHealth());
		int toHeal = Math.min(n, (missing + heal - 1) / heal);
		int rest = n - toHeal;

		EffectStack s = rest > 0 ? bloodStack(p) : null;
		int toExtend = 0;
		int newRemaining = 0;
		if (s != null) {
			int total = totalTicks(PotionVariant.fromStackAmount(s.getAmount()));
			int remaining = Math.max(1, s.getTimeLeft());
			int room = total - remaining;
			if (room > 0) {
				toExtend = Math.min(rest, (room + BLOOD_EXTEND - 1) / BLOOD_EXTEND);
				newRemaining = Math.min(total, remaining + toExtend * BLOOD_EXTEND);
			}
		}

		int used = toHeal + toExtend;
		if (used <= 0) return;

		if (toHeal > 0) p.heal(toHeal * heal);
		if (toExtend > 0) {
			int amount = s.getAmount();
			((IHasEffects<?>) p).getContainer().remove(ModEffects.BLOOD);
			ModEffects.give(p, ModEffects.BLOOD, newRemaining, amount);
		}

		e.item.stackSize -= used;
		p.world.playSoundAtEntity(p, e, "item.pickup", 1.0F, 4.0F);
		if (e.item.stackSize <= 0) e.remove();
	}
}
