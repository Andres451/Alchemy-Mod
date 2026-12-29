package andres451.potionsmod.entity;

import static andres451.potionsmod.Config.*;
import static andres451.potionsmod.PotionsMod.MOD_ID;

import com.mojang.nbt.tags.CompoundTag;
import java.util.UUID;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.MobPathfinder;
import net.minecraft.core.entity.monster.Enemy;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.entity.projectile.ProjectileArrow;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.util.helper.UUIDHelper;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pathfinder.Path;
import org.jetbrains.annotations.NotNull;
import org.joml.primitives.AABBd;

public class MobSoulCreeper extends MobPathfinder {
	private static final double SIGHT_XZ = 12.0;
	private static final double SIGHT_Y = 4.0;

	private UUID owner;
	private int fuse = 0;
	private int checkTicks = 0;

	public float flap = 0.0F, flapSpeed = 0.0F, oFlap, oFlapSpeed, flapping = 1.0F;

	public MobSoulCreeper(World world) {
		super(world);
		this.setTextureIdentifier(MOD_ID, "soul_creeper");
		this.setSize(0.4F, 0.8F);
		this.moveSpeed = 5.0F;
		this.scoreValue = 0;
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		this.oFlap = this.flap;
		this.oFlapSpeed = this.flapSpeed;
		this.flapSpeed = (float) ((double) this.flapSpeed + (double) (this.onGround ? -1 : 4) * 0.3);
		if (this.flapSpeed < 0.0F) this.flapSpeed = 0.0F;
		if (this.flapSpeed > 1.0F) this.flapSpeed = 1.0F;
		if (!this.onGround && this.flapping < 1.0F) this.flapping = 1.0F;
		this.flapping = (float) ((double) this.flapping * 0.9);
		if (!this.onGround && this.yd < 0.0) this.yd *= 0.6;
		this.flap += this.flapping * 2.0F;
	}

	@Override protected void causeFallDamage(float distance) { }

	public UUID getOwnerUuid() { return owner; }
	public void setOwnerUuid(UUID id) { this.owner = id; }

	@Override public int getMaxHealth() { return 6; }
	@Override public String getLivingSound() { return null; }

	@Override
	public void addAdditionalSaveData(@NotNull CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		if (owner != null) UUIDHelper.writeToTag(tag, owner, "OwnerUUID");
	}

	@Override
	public void readAdditionalSaveData(@NotNull CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.owner = UUIDHelper.readFromTag(tag, "OwnerUUID");
	}

	private boolean isOwner(Entity e) {
		return e instanceof Player p && owner != null && owner.equals(p.uuid);
	}

	@Override
	protected void updateAI() {
		if (!this.world.isClientSide && owner != null && ++checkTicks >= 20) {
			checkTicks = 0;
			if (this.target == null && !this.hasPath()) {
				Player o = this.world.getPlayerEntityByUUID(owner);
				if (o != null && o.distanceTo(this) > 8.0F) {
					Path path = this.world.getPathToEntity(this, o, 16.0F);
					if (path != null) this.setPathToEntity(path);
				}
			}
		}
		if (!this.world.isClientSide && this.target == null && fuse > 0) setFuse(fuse - 1);
		super.updateAI();
	}

	@Override protected boolean canDespawn() { return false; }
	@Override public boolean isSpawnCapExempt() { return true; }

	@Override
	protected Entity findPlayerToAttack() {
		if (this.tickCount % 10 != 0) return null;
		AABBd box = MathHelper.aabbGrow(new AABBd(x, y, z, x, y, z), SIGHT_XZ, SIGHT_Y, SIGHT_XZ, new AABBd());
		Mob best = null;
		double bestD = Double.MAX_VALUE;
		for (Mob m : this.world.getEntitiesWithinAABB(Mob.class, box)) {
			if (m == this || !(m instanceof Enemy) || m instanceof MobSoulCreeper) continue;
			if (!m.isAlive() || !this.canEntityBeSeen(m)) continue;
			double d = m.distanceToSqr(this);
			if (d < bestD) { bestD = d; best = m; }
		}
		return best;
	}

	@Override
	public boolean hurt(Entity attacker, int damage, DamageType type) {
		Entity source = attacker;
		if (source instanceof ProjectileArrow a && a.owner != null) source = a.owner;
		boolean hit = super.hurt(attacker, damage, type);
		if (hit && source != null && source != this && !isOwner(source) && !(source instanceof MobSoulCreeper)) {
			this.target = source;
		}
		return hit;
	}

	@Override
	protected void attackEntity(@NotNull Entity entity, float distance) {
		if (this.world.isClientSide) return;
		if (distance < 2.0F) {
			if (fuse == 0) this.world.playSoundAtEntity(null, this, "mob.creeper.fuse", 1.0F, 1.0F);
			setFuse(fuse + 1);
			this.hasAttacked = true;
			if (fuse >= SOUL_CHICKEN_FUSE) explode();
		} else if (fuse > 0) {
			setFuse(fuse - 1);
		}
	}

	@Override
	protected void attackBlockedEntity(@NotNull Entity entity, float distance) {
		if (!this.world.isClientSide && fuse > 0) setFuse(fuse - 1);
	}

	private void explode() {
		World w = this.world;
		double cx = this.x, cy = this.y + this.bbHeight / 2.0F, cz = this.z;
		float power = (float) SOUL_CHICKEN_POWER;
		if (SOUL_CHICKEN_BREAKS_BLOCKS == 1) {
			w.createExplosion(this, cx, cy, cz, power);
		} else {
			double r = Math.max(0.5, power * 2.0);
			int maxDamage = Math.max(1, Math.round(power * 4.0F));
			boolean hurtOwner = SOUL_CHICKEN_HURTS_OWNER == 1;
			AABBd box = MathHelper.aabbGrow(new AABBd(cx, cy, cz, cx, cy, cz), r, r, r, new AABBd());
			for (Entity e : w.getEntitiesWithinAABBExcludingEntity(this, box)) {
				if (!(e instanceof Mob) || e instanceof MobSoulCreeper) continue;
				if (!hurtOwner && isOwner(e)) continue;
				double d = e.distanceTo(this);
				if (d >= r) continue;
				int dmg = (int) Math.round(maxDamage * (1.0 - d / r));
				if (dmg > 0) e.hurt(this, dmg, DamageType.BLAST);
			}
			w.playSoundAtEntity(null, this, "random.explode", 1.0F, 1.0F);
			this.spawnExplosionParticle();
		}
		this.remove();
	}

	private int fuseCur = 0, fuseLast = 0;

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(16, (byte) 0, Byte.class);
	}

	private void setFuse(int v) {
		fuse = Math.max(0, Math.min(v, 127));
		this.entityData.set(16, (byte) fuse);
	}

	@Override
	public void tick() {
		fuseLast = fuseCur;
		fuseCur = this.entityData.getByte(16);
		super.tick();
	}

	public float getSwelling(float partialTick) {
		float max = Math.max(1, Math.min(SOUL_CHICKEN_FUSE, 127) - 2);
		return (fuseLast + (fuseCur - fuseLast) * partialTick) / max;
	}
}
