package andres451.potionsmod.effect;

import static andres451.potionsmod.Config.MORTALITY_LOOT_CHANCE;

import andres451.potionsmod.PotionVariant;
import andres451.potionsmod.registry.ModItems;
import java.util.Random;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;

public final class MortalityLoot {
	private MortalityLoot() {}

	private static final Random ROLL = new Random();

	public static ItemStack roll() {
		if (MORTALITY_LOOT_CHANCE <= 0.0 || ROLL.nextDouble() >= MORTALITY_LOOT_CHANCE) return null;
		Item item = ModItems.jar("brown", PotionVariant.NORMAL);
		return item == null ? null : new ItemStack(item);
	}
}
