package andres451.potionsmod.entity;

import static andres451.potionsmod.PotionsMod.MOD_ID;

import net.minecraft.core.WeightedRandomLootObject;
import net.minecraft.core.entity.EntityLightning;
import net.minecraft.core.entity.animal.MobPig;
import net.minecraft.core.item.Items;
import net.minecraft.core.world.World;

public class MobSoulPig extends MobPig {
	public MobSoulPig(World world) {
		super(world);
		this.setTextureIdentifier(MOD_ID, "soul_pig");
		this.mobDrops.clear();
		this.burningMobDrops.clear();
		this.mobDrops.add(new WeightedRandomLootObject(Items.SEEDS_PUMPKIN.getDefaultStack(), 1, 1));
		this.setSaddled(true);
	}

	@Override public String getLivingSound() { return null; }
	@Override protected String getHurtSound() { return null; }
	@Override protected String getDeathSound() { return null; }
	@Override public void playHurtSound() { }
	@Override public void playDeathSound() { }
	@Override protected boolean makeStepSound() { return false; }

	@Override public void thunderHit(EntityLightning bolt) { }

	@Override
	protected void dropDeathItems() {
		this.setSaddled(false);
		super.dropDeathItems();
	}
}
