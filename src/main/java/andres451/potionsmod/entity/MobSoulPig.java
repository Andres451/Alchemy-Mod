package andres451.potionsmod.entity;

import static andres451.potionsmod.PotionsMod.MOD_ID;

import net.minecraft.core.WeightedRandomLootObject;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.EntityLightning;
import net.minecraft.core.entity.animal.MobPig;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.EnumBlockSoundEffectType;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.item.tool.ItemToolShears;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

public class MobSoulPig extends MobPig {
	private static final double STEP_DISTANCE = 1.5;

	private final TilePos queryPos = new TilePos();
	private double stepAccum = 0.0;

	public MobSoulPig(World world) {
		super(world);
		this.setTextureIdentifier(MOD_ID, "soul_pig");
		this.mobDrops.clear();
		this.burningMobDrops.clear();
		this.mobDrops.add(new WeightedRandomLootObject(Items.SEEDS_PUMPKIN.getDefaultStack(), 1, 1));
		this.setSaddled(true);
	}

	@Override public String getLivingSound() { return null; }
	@Override protected String getDeathSound() { return null; }
	@Override protected boolean makeStepSound() { return false; }
	@Override public void playHurtSound() { playPumpkinSound(); }
	@Override public void playDeathSound() { playPumpkinSound(); }

	private void playPumpkinSound() {
		if (this.world.isClientSide) return;
		this.world.playBlockSoundEffect(this, this.x, this.y, this.z,
			Blocks.PUMPKIN_CARVED_IDLE, EnumBlockSoundEffectType.PLACE);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.world.isClientSide) return;
		if (!this.onGround || this.isInWater()) {
			stepAccum = 0.0;
			return;
		}
		double dx = this.x - this.xo, dz = this.z - this.zo;
		stepAccum += Math.sqrt(dx * dx + dz * dz);
		if (stepAccum >= STEP_DISTANCE) {
			stepAccum = 0.0;
			playPumpkinSound();
		}
	}

	@Override public void thunderHit(EntityLightning bolt) { }

	@Override
	protected void dropDeathItems() {
		this.setSaddled(false);
		super.dropDeathItems();
	}

	@Override
	public boolean interact(Player player) {
		ItemStack held = player.getHeldItem();
		if (held != null && held.getItem() instanceof ItemToolShears) return false;
		if (player.isSneaking()) return false;
		return super.interact(player);
	}

	@Override
	protected void updateAI() {
		if (!(this.passenger instanceof Player rider)) {
			super.updateAI();
			return;
		}
		this.target = null;
		this.pathToEntity = null;
		this.moveForward = 0.0F;
		this.moveStrafing = 0.0F;

		float friction = this.world.getBlockType(queryPos.set(
			MathHelper.floor(this.x), MathHelper.floor(this.y - 1.0), MathHelper.floor(this.z))).friction;
		float accel = MathHelper.lerp(3.0F, 10.0F * (1.0F + (0.6F - friction)), this.speedProgress)
			* (!this.onGround ? 0.25F : 1.0F) * (this.isInWater() ? 0.5F : 1.0F);
		float maxSpeed = MathHelper.lerp(0.15F, 0.5F * (1.0F - (0.6F - friction) / 2.5F), this.speedProgress)
			* (this.isInWater() ? 0.5F : 1.0F);

		double pXd = rider.xd, pZd = rider.zd;
		double vel = Math.sqrt(pXd * pXd + pZd * pZd);
		if (vel != 0.0 && Double.isFinite(vel)) {
			pXd /= vel;
			pZd /= vel;
			vel = MathHelper.clamp(vel, 0.0, 0.02 * (1.0F + (0.6F - friction)));
			pXd *= vel;
			pZd *= vel;
		}

		double externalSpeed = Math.sqrt(this.xd * this.xd + this.zd * this.zd);
		double effectiveMax = Math.max((double) maxSpeed, externalSpeed);
		this.xd += pXd * accel;
		this.zd += pZd * accel;
		double spd2 = this.xd * this.xd + this.zd * this.zd;
		if (spd2 > effectiveMax * effectiveMax) {
			double speed = Math.sqrt(spd2);
			this.xd = this.xd / speed * effectiveMax;
			this.zd = this.zd / speed * effectiveMax;
		}

		this.xRot = rider.xRot;
		this.yRot = rider.yRot;
		this.yBodyRot = rider.yRot;
		this.isJumping = this.isInWater() || rider.isJumping();
		if (this.isInWater()) {
			this.speedProgress = 0.0F;
		} else if (this.onGround && !this.isJumping) {
			if (pXd * pXd + pZd * pZd > 5.0E-6F) {
				this.speedProgress += 0.005F * (1.0F + (0.6F - friction) * 1.5F);
				this.speedProgress *= 1.0F + 0.025F * (1.0F + (0.6F - friction) * 1.5F);
			} else {
				this.speedProgress *= 0.9F;
			}
			this.speedProgress = MathHelper.clamp(this.speedProgress, 0.0F, 1.0F);
		}
	}
}
