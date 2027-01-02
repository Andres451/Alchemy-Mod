package andres451.potionsmod.entity;

import static andres451.potionsmod.Config.*;

import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.ListTag;
import java.util.UUID;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicStatue;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityStatue;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.IArmorWearing;
import net.minecraft.core.entity.IItemHolding;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.MobPathfinder;
import net.minecraft.core.entity.monster.Enemy;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.entity.projectile.ProjectileArrow;
import net.minecraft.core.enums.EnumBlockSoundEffectType;
import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.item.ItemQuiver;
import net.minecraft.core.item.ItemQuiverEndless;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.util.helper.UUIDHelper;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pathfinder.Path;
import net.minecraft.core.world.pos.TilePos;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.primitives.AABBd;

public class MobSoulStatue extends MobPathfinder implements IArmorWearing<HumanArmorShape>, IItemHolding {
	private static final int DATA_MATERIAL = 16;
	private static final int DATA_HELD = 24;
	private static final int DATA_ARMOR = 25;
	private static final double STEP_DISTANCE = 1.2;
	public static final int PIGMAN = 5;

	private static final String[] NAMES = {
		"stone", "basalt", "limestone", "granite", "marble", "pigman",
		"slate", "permafrost", "netherrack", "gloomstone" };

	private static Block<?>[] LOWER, UPPER;

	private UUID owner;
	private int pose = 0;
	private int checkTicks = 0;
	private double stepAccum = 0.0;

	public MobSoulStatue(World world) {
		super(world);
		this.setSize(0.6F, 1.9F);
		this.moveSpeed = (float) SOUL_STATUE_SPEED;
		this.scoreValue = 0;
	}

	private static void initBlocks() {
		if (LOWER != null) return;
		UPPER = new Block<?>[]{ Blocks.STATUE_STONE_UPPER, Blocks.STATUE_BASALT_UPPER, Blocks.STATUE_LIMESTONE_UPPER,
			Blocks.STATUE_GRANITE_UPPER, Blocks.STATUE_MARBLE_UPPER, Blocks.STATUE_PIGMAN_UPPER,
			Blocks.STATUE_SLATE_UPPER, Blocks.STATUE_PERMAFROST_UPPER, Blocks.STATUE_NETHERRACK_UPPER,
			Blocks.STATUE_GLOOMSTONE_UPPER };
		LOWER = new Block<?>[]{ Blocks.STATUE_STONE_LOWER, Blocks.STATUE_BASALT_LOWER, Blocks.STATUE_LIMESTONE_LOWER,
			Blocks.STATUE_GRANITE_LOWER, Blocks.STATUE_MARBLE_LOWER, Blocks.STATUE_PIGMAN_LOWER,
			Blocks.STATUE_SLATE_LOWER, Blocks.STATUE_PERMAFROST_LOWER, Blocks.STATUE_NETHERRACK_LOWER,
			Blocks.STATUE_GLOOMSTONE_LOWER };
	}

	public static int materialOf(Block<?> b) {
		initBlocks();
		for (int i = 0; i < LOWER.length; i++) if (LOWER[i] == b) return i;
		return -1;
	}
	public static Block<?> lowerBlock(int m) { initBlocks(); return LOWER[m]; }
	public static Block<?> upperBlock(int m) { initBlocks(); return UPPER[m]; }

	public int getMaterial() {
		int m = this.entityData.getByte(DATA_MATERIAL);
		return m < 0 || m >= NAMES.length ? 0 : m;
	}

	private String texture() {
		return "/assets/minecraft/textures/entity/statue/" + NAMES[getMaterial()] + ".png";
	}

	@Override public @NotNull String getEntityTexture() { return texture(); }
	@Override public @NotNull String getDefaultEntityTexture() { return texture(); }

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(DATA_MATERIAL, (byte) 0, Byte.class);
		this.entityData.define(DATA_HELD, null, ItemStack.class);
		for (int i = 0; i < HumanArmorShape.values().length; i++) {
			this.entityData.define(DATA_ARMOR + i, null, ItemStack.class);
		}
	}

	public UUID getOwnerUuid() { return owner; }

	@Override public int getMaxHealth() { return SOUL_STATUE_HEALTH; }
	@Override protected boolean canDespawn() { return false; }
	@Override public boolean isSpawnCapExempt() { return true; }

	@Override protected boolean makeStepSound() { return false; }
	@Override public String getLivingSound() { return null; }
	@Override public void playHurtSound() { playBreakSound(); }
	@Override public void playDeathSound() { playBreakSound(); }

	private void playPlaceSound() {
		if (this.world.isClientSide) return;
		this.world.playBlockSoundEffect(this, this.x, this.y, this.z,
			lowerBlock(getMaterial()), EnumBlockSoundEffectType.PLACE);
	}

	private void playBreakSound() {
		if (this.world.isClientSide) return;

		this.world.playBlockSoundEffect(this, this.x, this.y, this.z,
			lowerBlock(getMaterial()), EnumBlockSoundEffectType.MINE);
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
			playPlaceSound();
		}
	}

	@Override public @Nullable ItemStack getItemInArmorSlot(@NotNull HumanArmorShape slot) {
		return this.entityData.getItemStack(DATA_ARMOR + slot.getSlotIndex());
	}

	@Override public void setItemInArmorSlot(@NotNull HumanArmorShape slot, @Nullable ItemStack item) {
		this.entityData.set(DATA_ARMOR + slot.getSlotIndex(), item);
	}

	@Override public int getNumArmorSlots() { return HumanArmorShape.values().length; }

	@Override public @Nullable HumanArmorShape getArmorSlotByIndex(int index) {
		return index >= 0 && index < HumanArmorShape.values().length ? HumanArmorShape.values()[index] : null;
	}

	@Override public @Nullable ItemStack getHeldItem() { return this.entityData.getItemStack(DATA_HELD); }

	@Override public void setHeldItem(@Nullable ItemStack item) { this.entityData.set(DATA_HELD, item); }

	@Override public boolean isLeftHanded() { return false; }

	private void clearEquipment() {
		for (HumanArmorShape s : HumanArmorShape.values()) setItemInArmorSlot(s, null);
		setHeldItem(null);
	}

	public void setupFrom(TileEntityStatue st, int material, int meta, UUID ownerId) {
		this.entityData.set(DATA_MATERIAL, (byte) material);
		this.owner = ownerId;
		this.pose = st.getPose().ordinal();
		for (HumanArmorShape s : HumanArmorShape.values()) {
			ItemStack a = st.getItemInArmorSlot(s);
			if (a != null) this.setItemInArmorSlot(s, a.copy());
		}
		ItemStack h = st.getHeldItem();
		if (h != null) this.setHeldItem(h.copy());
		float yaw = meta * 22.5F;
		this.yRot = yaw; this.yRotO = yaw; this.yBodyRot = yaw; this.yBodyRotO = yaw;
	}

	public void revert() {
		World w = this.world;
		if (w.isClientSide || this.removed) return;
		int m = getMaterial();
		int bx = MathHelper.floor(this.x), by = MathHelper.floor(this.bb.minY + 0.1), bz = MathHelper.floor(this.z);
		TilePos lo = new TilePos(bx, by, bz), up = new TilePos(bx, by + 1, bz);
		int meta = Math.round(this.yRot / 22.5F) & 15;

		boolean placed = false;
		if (lowerBlock(m).getLogic().canPlaceAt(w, lo)) {
			w.setBlockAndMetadata(bx, by, bz, lowerBlock(m).id(), meta);
			w.setBlockAndMetadata(bx, by + 1, bz, upperBlock(m).id(), meta);
			TileEntity te = w.getTileEntity(lo);
			placed = w.getBlockType(lo) == lowerBlock(m) && w.getBlockType(up) == upperBlock(m)
				&& te instanceof TileEntityStatue;
			if (placed) {
				TileEntityStatue st = (TileEntityStatue) te;
				for (HumanArmorShape s : HumanArmorShape.values()) {
					ItemStack a = getItemInArmorSlot(s);
					if (a != null) st.setItemInArmorSlot(s, a.copy());
				}
				ItemStack h = getHeldItem();
				if (h != null) st.setHeldItem(h.copy());
				TileEntityStatue.Pose[] poses = TileEntityStatue.Pose.values();
				st.setPose(poses[Math.max(0, Math.min(pose, poses.length - 1))]);
				w.markBlockNeedsUpdate(lo);
				w.markBlockNeedsUpdate(up);
			}
		}
		if (placed) clearEquipment();
		else dropAll();
		this.remove();
	}

	private void dropAll() {
		for (HumanArmorShape s : HumanArmorShape.values()) {
			ItemStack a = getItemInArmorSlot(s);
			if (a != null) this.dropItem(a, 0.0F);
		}
		ItemStack h = getHeldItem();
		if (h != null) this.dropItem(h, 0.0F);
		clearEquipment();
		BlockLogicStatue logic = (BlockLogicStatue) lowerBlock(getMaterial()).getLogic();
		if (logic.droppedItem != null) this.dropItem(new ItemStack(logic.droppedItem.get()), 0.0F);
	}

	@Override
	protected void dropDeathItems() {
		dropAll();
	}

	@Override
	public void addAdditionalSaveData(@NotNull CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		if (owner != null) UUIDHelper.writeToTag(tag, owner, "OwnerUUID");
		tag.putByte("Material", (byte) getMaterial());
		tag.putByte("StatuePose", (byte) pose);
		ListTag list = new ListTag();
		for (int i = 0; i < getNumArmorSlots(); i++) {
			ItemStack s = getItemInArmorSlot(getArmorSlotByIndex(i));
			if (s == null) continue;
			CompoundTag t = new CompoundTag();
			t.putByte("Slot", (byte) i);
			s.writeToNBT(t);
			list.addTag(t);
		}
		tag.putList("Armor", list);
		if (getHeldItem() != null) {
			CompoundTag h = new CompoundTag();
			getHeldItem().writeToNBT(h);
			tag.putCompound("HeldItem", h);
		}
	}

	@Override
	public void readAdditionalSaveData(@NotNull CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.owner = UUIDHelper.readFromTag(tag, "OwnerUUID");
		this.entityData.set(DATA_MATERIAL, tag.getByte("Material"));
		this.pose = tag.getByte("StatuePose");
		ListTag list = tag.getList("Armor");
		if (list != null) {
			for (int i = 0; i < list.tagCount(); i++) {
				CompoundTag t = (CompoundTag) list.tagAt(i);
				HumanArmorShape slot = getArmorSlotByIndex(t.getByte("Slot"));
				ItemStack st = ItemStack.readItemStackFromNbt(t);
				if (slot != null && st != null) setItemInArmorSlot(slot, st);
			}
		}
		if (tag.containsKey("HeldItem")) {
			ItemStack h = ItemStack.readItemStackFromNbt(tag.getCompound("HeldItem"));
			if (h != null) setHeldItem(h);
		}
	}

	private boolean isOwner(Entity e) {
		return e instanceof Player p && owner != null && owner.equals(p.uuid);
	}

	private boolean isAlly(Entity e) {
		return isOwner(e) || (e instanceof MobSoulStatue s && s.getMaterial() == getMaterial());
	}

	@Override
	protected Entity findPlayerToAttack() {
		if (this.tickCount % 10 != 0) return null;
		AABBd box = MathHelper.aabbGrow(new AABBd(x, y, z, x, y, z), 16.0, 6.0, 16.0, new AABBd());
		Mob best = null;
		double bestD = Double.MAX_VALUE;
		for (Mob m : this.world.getEntitiesWithinAABB(Mob.class, box)) {
			if (m == this || !m.isAlive()) continue;
			boolean hostile = m instanceof Enemy;
			boolean rival = m instanceof MobSoulStatue s && s.getMaterial() != getMaterial();
			if (!hostile && !rival) continue;
			if (!this.canEntityBeSeen(m)) continue;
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
		if (hit && source != null && source != this && !isAlly(source) && !(source instanceof MobSoulCreeper)) {
			this.target = source;
		}
		return hit;
	}

	@Override
	protected void updateAI() {
		if (!this.world.isClientSide && owner != null && ++checkTicks >= 10) {
			checkTicks = 0;
			if (this.target == null) {
				Player o = this.world.getPlayerEntityByUUID(owner);
				if (o != null) {
					float d = o.distanceTo(this);
					if (d > 5.0F) followOwner(o, d);
				}
			}
		}
		super.updateAI();
	}

	private void followOwner(Player o, float distance) {
		Path path = this.world.getPathToEntity(this, o, 16.0F);
		if (path != null) { this.setPathToEntity(path); return; }
		if (distance <= 12.0F) return;
		int tx = MathHelper.floor(o.x), ty = MathHelper.floor(o.bb.minY), tz = MathHelper.floor(o.z);
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				if ((Math.abs(dx) > 1 || Math.abs(dz) > 1)
					&& this.world.isBlockNormalCube(tx + dx, ty - 1, tz + dz)
					&& !this.world.isBlockNormalCube(tx + dx, ty, tz + dz)
					&& !this.world.isBlockNormalCube(tx + dx, ty + 1, tz + dz)) {
					this.moveTo(tx + dx + 0.5, ty, tz + dz + 0.5, this.yRot, this.xRot);
					this.fallDistance = 0.0F;
					return;
				}
			}
		}
	}

	private int arrowsLeft(ItemStack quiver) {
		if (quiver == null) return 0;
		if (quiver.getItem() instanceof ItemQuiverEndless) return Integer.MAX_VALUE;
		if (quiver.getItem() instanceof ItemQuiver) return quiver.getMaxDamage() - quiver.getMetadata();
		return 0;
	}

	private void useArrow() {
		ItemStack q = getItemInArmorSlot(HumanArmorShape.CHEST);
		if (q == null || !(q.getItem() instanceof ItemQuiver)) return;
		ItemStack c = q.copy();
		c.setMetadata(c.getMetadata() + 1);
		setItemInArmorSlot(HumanArmorShape.CHEST, c);
	}

	private int meleeDamage(ItemStack held, Entity target) {
		if (held != null && held.getItem() != Items.TOOL_BOW) {
			return Math.max(1, held.getItem().getDamageVsEntity(held, target));
		}
		return Math.max(1, (int) Math.round(SOUL_STATUE_DAMAGE));
	}

	@Override
	protected void attackEntity(@NotNull Entity entity, float distance) {
		ItemStack held = getHeldItem();
		boolean bow = held != null && held.getItem() == Items.TOOL_BOW;
		if (bow && distance < SOUL_STATUE_BOW_RANGE && arrowsLeft(getItemInArmorSlot(HumanArmorShape.CHEST)) > 0) {
			double d = entity.x - this.x, d1 = entity.z - this.z;
			if (this.attackTime <= 0 && !this.world.isClientSide) {
				ProjectileArrow arrow = new ProjectileArrow(this.world, this, false, 0);
				double d2 = entity.y + (double) entity.getHeadHeight() - 0.2 - arrow.y;
				float f1 = MathHelper.sqrt(d * d + d1 * d1) * 0.2F;
				this.world.playSoundAtEntity(null, this, "random.bow", 1.0F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
				arrow.setHeading(d, d2 + (double) f1, d1, 0.6F, 12.0F);
				this.world.entityJoinedWorld(arrow);
				useArrow();
				this.attackTime = SOUL_STATUE_BOW_COOLDOWN;
			}
			this.yRot = (float) (Math.atan2(d1, d) * 180.0 / Math.PI) - 90.0F;
			this.hasAttacked = true;
			return;
		}
		if (this.attackTime <= 0 && distance < 2.0F
			&& entity.bb.maxY > this.bb.minY && entity.bb.minY < this.bb.maxY) {
			this.attackTime = 20;
			entity.hurt(this, meleeDamage(held, entity), DamageType.COMBAT);
		}
	}
}
