package andres451.potionsmod;

import turniplabs.halplibe.util.TomlConfigHandler;
import turniplabs.halplibe.util.toml.Toml;

import static andres451.potionsmod.Constants.TICKS_PER_SECOND;

public final class Config {
	private Config() {}

	public static TomlConfigHandler CFG;

	// ALCHEMY TABLE
	public static int COOKING_DURATION;

	// DAMAGE
	public static int DAMAGE_BOOST_DURATION;
	public static double DAMAGE_BOOST_MULTIPLIER;

	// HEALING
	public static int REGEN_DURATION, REGEN_AMOUNT;

	// SPEED
	public static int SPEED_DURATION;
	public static float SPEED_MULTIPLIER;

	// TOOLS
	public static int DIG_SPEED_DURATION;
	public static float DIG_SPEED_MULTIPLIER;

	// DEFENSE
	public static int RESISTANCE_DURATION;
	public static double INCOMING_DAMAGE_MULTIPLIER;

	// VISION
	public static int VISION_DURATION;
	public static float VISION_GAMMA;
	public static double VISION_DENSE_ENTITY_RADIUS, VISION_DILUTED_DISTANCE;

	// SIZE
	public static int SMALL_DURATION;

	// LAPSUS
	public static int LAPSUS_DURATION;
	public static double LAPSUS_NORMAL_RANGE, LAPSUS_DILUTED_RANGE, LAPSUS_DENSE_RANGE;

	// FLIGHT
	public static int FLIGHT_DURATION;
	public static float FLIGHT_SPEED;
	public static double FLIGHT_UP_SPEED, FLIGHT_DOWN_SPEED;

	// INVENTORY
	public static int INVENTORY_DURATION;
	public static double INVENTORY_DENSE_RADIUS;
	public static int INVENTORY_PORTAL_DIMS;

	// SOMNIA
	public static int SOMNIA_DURATION;
	public static int SOMNIA_CAPSULE_RADIUS;
	public static int SOMNIA_CAPSULE_HEIGHT;
	public static double SOMNIA_DENSE_EXPLOSION_POWER;

	// REACH
	public static int REACH_DURATION;
	public static float REACH_MULTIPLIER;

	// WARP
	public static int WARP_DURATION;
	public static double WARP_RANGE, WARP_DILUTED_RADIUS, WARP_DENSE_EXPLOSION_POWER;

	// ASTRAL
	public static int ASTRAL_DURATION;
	public static double ASTRAL_ACCEL;

	// RECALL
	public static int POPPING_DURATION;

	// VEINS
	public static int VINES_DURATION, VINES_MAX_BLOCKS;

	// FARM
	public static int FARM_DURATION, FARM_MAX_BLOCKS, FARM_BONEMEAL_RADIUS;

	// MORTALITY
	public static int MORTALITY_DURATION;
	public static double MORTALITY_LOOT_CHANCE;

	// BLOOD
	public static int BLOOD_DURATION, BLOOD_HEAL, BLOOD_EXTEND;
	public static int BLOOD_DILUTED_HEAL, BLOOD_DILUTED_WINDOW;
	public static double BLOOD_DROP_CHANCE, BLOOD_DENSE_STEAL;
	public static java.util.Set<String> BLOOD_MOBS = new java.util.HashSet<>();

	// SOUL
	public static int SOUL_DURATION, SOUL_RADIUS, SOUL_SCAN_INTERVAL, SOUL_MAX_CONVERSIONS;
	public static int SOUL_CHICKEN_FUSE, SOUL_CHICKEN_BREAKS_BLOCKS, SOUL_CHICKEN_HURTS_OWNER;
	public static double SOUL_CHICKEN_POWER;
	public static int SOUL_STATUE_HEALTH, SOUL_STATUE_BOW_COOLDOWN;
	public static double SOUL_STATUE_DAMAGE, SOUL_STATUE_SPEED, SOUL_STATUE_BOW_RANGE;

	// VARIANTS
	public static double DILUTED_DURATION_FACTOR, DILUTED_STRENGTH_FACTOR;
	public static double DENSE_DURATION_FACTOR, DENSE_STRENGTH_FACTOR;

	public static void load() {
		Toml t = new Toml("Alchemy configuration - Durations are in SECONDS");

		t.addCategory("Alchemy table")
			.addEntry("cooking_duration", 30);

		t.addCategory("Damage")
			.addEntry("duration", 60)
			.addEntry("multiplier", 2.0);

		t.addCategory("Healing")
			.addEntry("duration", 15)
			.addEntry("amount", 2);

		t.addCategory("Speed")
			.addEntry("duration", 15)
			.addEntry("multiplier", 3.0);

		t.addCategory("Tools")
			.addEntry("duration", 60)
			.addEntry("multiplier", 2.5);

		t.addCategory("Defense")
			.addEntry("duration", 60)
			.addEntry("incoming_damage_multiplier", 0.6);

		t.addCategory("Vision")
			.addEntry("duration", 180)
			.addEntry("gamma", 3.0)
			.addEntry("dense_entity_radius", 64.0)
			.addEntry("diluted_view_distance", 12.0);

		t.addCategory("Size")
			.addEntry("duration", 120);

		t.addCategory("Lapsus")
			.addEntry("duration", 15)
			.addEntry("normal_detection_range", 3.0)
			.addEntry("diluted_detection_range", 8.0)
			.addEntry("dense_detection_range", 0.0);

		t.addCategory("Flight")
			.addEntry("duration", 60)
			.addEntry("speed", 0.035)
			.addEntry("up_speed", 0.3)
			.addEntry("down_speed", -0.3);

		t.addCategory("Inventory")
			.addEntry("duration", 3)
			.addEntry("dense_radius", 8.0)
			.addEntry("portal_dimensions","number of game dimensions", 9);

		t.addCategory("Somnia")
			.addEntry("duration", 3)
			.addEntry("diluted_capsule_radius", 1)
			.addEntry("diluted_capsule_height", 2)
			.addEntry("dense_explosion_power", 5.0);

		t.addCategory("Reach")
			.addEntry("duration", 60)
			.addEntry("multiplier", 5.0);

		t.addCategory("Warp")
			.addEntry("duration", 2)
			.addEntry("range", 200.0)
			.addEntry("diluted_random_radius", 200.0)
			.addEntry("dense_explosion_power", 4.0);

		t.addCategory("Astral")
			.addEntry("duration", 30)
			.addEntry("accel", 0.08);

		t.addCategory("Recall")
			.addEntry("duration", 10);

		t.addCategory("Veins")
			.addEntry("duration", 60)
			.addEntry("max_blocks", 64);

		t.addCategory("Farm")
			.addEntry("duration", 60)
			.addEntry("max_blocks", 128)
			.addEntry("bonemeal_radius", 1);

		t.addCategory("Mortality")
			.addEntry("duration", 60)
			.addEntry("loot_chance","0.002 is 2% per labyrinth chest", 0.002);

		t.addCategory("Blood")
			.addEntry("duration", 60)
			.addEntry("heal_per_blood", 1)
			.addEntry("drop_chance", "probability (0-1) that a hit drops 1 blood", 0.8)
			.addEntry("extend_seconds", 1)
			.addEntry("mobs", "mob class names (,MobChicken,MobCow,ModDeer,MobPig,MobSheep,MobSquid)",
				"MobCreeper,MobGhast,MobGiant,MobSnowman,MobSpider,MobZombie,MobZombieArmored,MobZombiePig,MobWolf")
			.addEntry("dense_lifesteal", 0.1)
			.addEntry("diluted_heal_per_hit", 1)
			.addEntry("diluted_window", 3);

		t.addCategory("Soul")
			.addEntry("duration", 300)
			.addEntry("radius", 8)
			.addEntry("scan_interval_ticks", "every how many ticks it checks for blocks to convert", 20)
			.addEntry("max_conversions_per_scan", 10)
			.addEntry("chicken_fuse_ticks","how many ticks takes the chicken to explode", 10)
			.addEntry("chicken_explosion_power", 5.5)
			.addEntry("chicken_explosion_breaks_blocks", 0)
			.addEntry("chicken_explosion_hurts_owner", 0)
			.addEntry("statue_health", 20)
			.addEntry("statue_base_damage", 4.0)
			.addEntry("statue_speed", 3.0)
			.addEntry("statue_bow_range", 12.0)
			.addEntry("statue_bow_cooldown_ticks", 30);

		t.addCategory("Variants")
			.addEntry("diluted_duration_factor", 2.0)
			.addEntry("diluted_strength_factor", 0.5)
			.addEntry("dense_duration_factor", 0.5)
			.addEntry("dense_strength_factor", 1.5);

		CFG = new TomlConfigHandler("alchemy", t);

		COOKING_DURATION = secs("Alchemy table.cooking_duration");

		DAMAGE_BOOST_DURATION = secs("Damage.duration");
		DAMAGE_BOOST_MULTIPLIER = CFG.getDouble("Damage.multiplier");

		REGEN_DURATION = secs("Healing.duration");
		REGEN_AMOUNT = CFG.getInt("Healing.amount");

		SPEED_DURATION = secs("Speed.duration");
		SPEED_MULTIPLIER = flt("Speed.multiplier");

		DIG_SPEED_DURATION = secs("Tools.duration");
		DIG_SPEED_MULTIPLIER = flt("Tools.multiplier");

		RESISTANCE_DURATION = secs("Defense.duration");
		INCOMING_DAMAGE_MULTIPLIER = CFG.getDouble("Defense.incoming_damage_multiplier");

		VISION_DURATION = secs("Vision.duration");
		VISION_GAMMA = flt("Vision.gamma");
		VISION_DENSE_ENTITY_RADIUS = CFG.getDouble("Vision.dense_entity_radius");
		VISION_DILUTED_DISTANCE = CFG.getDouble("Vision.diluted_view_distance");

		SMALL_DURATION = secs("Size.duration");

		LAPSUS_DURATION = secs("Lapsus.duration");
		LAPSUS_NORMAL_RANGE = CFG.getDouble("Lapsus.normal_detection_range");
		LAPSUS_DILUTED_RANGE = CFG.getDouble("Lapsus.diluted_detection_range");
		LAPSUS_DENSE_RANGE = CFG.getDouble("Lapsus.dense_detection_range");

		FLIGHT_DURATION = secs("Flight.duration");
		FLIGHT_SPEED = flt("Flight.speed");
		FLIGHT_UP_SPEED = CFG.getDouble("Flight.up_speed");
		FLIGHT_DOWN_SPEED = CFG.getDouble("Flight.down_speed");

		INVENTORY_DURATION = secs("Inventory.duration");
		INVENTORY_DENSE_RADIUS = CFG.getDouble("Inventory.dense_radius");
		INVENTORY_PORTAL_DIMS = CFG.getInt("Inventory.portal_dimensions");

		SOMNIA_DURATION = secs("Somnia.duration");
		SOMNIA_CAPSULE_RADIUS = CFG.getInt("Somnia.diluted_capsule_radius");
		SOMNIA_CAPSULE_HEIGHT = CFG.getInt("Somnia.diluted_capsule_height");
		SOMNIA_DENSE_EXPLOSION_POWER = CFG.getDouble("Somnia.dense_explosion_power");

		REACH_DURATION = secs("Reach.duration");
		REACH_MULTIPLIER = flt("Reach.multiplier");

		WARP_DURATION = secs("Warp.duration");
		WARP_RANGE = CFG.getDouble("Warp.range");
		WARP_DILUTED_RADIUS = CFG.getDouble("Warp.diluted_random_radius");
		WARP_DENSE_EXPLOSION_POWER = CFG.getDouble("Warp.dense_explosion_power");

		ASTRAL_DURATION = secs("Astral.duration");
		ASTRAL_ACCEL = CFG.getDouble("Astral.accel");

		POPPING_DURATION = secs("Recall.duration");

		VINES_DURATION = secs("Veins.duration");
		VINES_MAX_BLOCKS = CFG.getInt("Veins.max_blocks");

		FARM_DURATION = secs("Farm.duration");
		FARM_MAX_BLOCKS = CFG.getInt("Farm.max_blocks");
		FARM_BONEMEAL_RADIUS = CFG.getInt("Farm.bonemeal_radius");

		MORTALITY_DURATION = secs("Mortality.duration");
		MORTALITY_LOOT_CHANCE = CFG.getDouble("Mortality.loot_chance");

		BLOOD_DURATION = secs("Blood.duration");
		BLOOD_HEAL = CFG.getInt("Blood.heal_per_blood");
		BLOOD_DROP_CHANCE = Math.min(1.0, Math.max(0.0, CFG.getDouble("Blood.drop_chance")));
		BLOOD_EXTEND = Math.max(1, secs("Blood.extend_seconds"));
		BLOOD_DENSE_STEAL = CFG.getDouble("Blood.dense_lifesteal");
		BLOOD_DILUTED_HEAL = CFG.getInt("Blood.diluted_heal_per_hit");
		BLOOD_DILUTED_WINDOW = Math.max(1, secs("Blood.diluted_window"));
		BLOOD_MOBS = parseSet(CFG.getString("Blood.mobs"));

		SOUL_DURATION = secs("Soul.duration");
		SOUL_RADIUS = Math.max(1, CFG.getInt("Soul.radius"));
		SOUL_SCAN_INTERVAL = Math.max(1, CFG.getInt("Soul.scan_interval_ticks"));
		SOUL_MAX_CONVERSIONS = Math.max(1, CFG.getInt("Soul.max_conversions_per_scan"));
		SOUL_CHICKEN_FUSE = Math.max(1, CFG.getInt("Soul.chicken_fuse_ticks"));
		SOUL_CHICKEN_POWER = CFG.getDouble("Soul.chicken_explosion_power");
		SOUL_CHICKEN_BREAKS_BLOCKS = CFG.getInt("Soul.chicken_explosion_breaks_blocks");
		SOUL_CHICKEN_HURTS_OWNER = CFG.getInt("Soul.chicken_explosion_hurts_owner");
		SOUL_STATUE_HEALTH = Math.max(1, CFG.getInt("Soul.statue_health"));
		SOUL_STATUE_DAMAGE = CFG.getDouble("Soul.statue_base_damage");
		SOUL_STATUE_SPEED = CFG.getDouble("Soul.statue_speed");
		SOUL_STATUE_BOW_RANGE = CFG.getDouble("Soul.statue_bow_range");
		SOUL_STATUE_BOW_COOLDOWN = Math.max(1, CFG.getInt("Soul.statue_bow_cooldown_ticks"));

		DILUTED_DURATION_FACTOR = CFG.getDouble("Variants.diluted_duration_factor");
		DILUTED_STRENGTH_FACTOR = CFG.getDouble("Variants.diluted_strength_factor");
		DENSE_DURATION_FACTOR = CFG.getDouble("Variants.dense_duration_factor");
		DENSE_STRENGTH_FACTOR = CFG.getDouble("Variants.dense_strength_factor");
	}

	private static int secs(String path) {
		return CFG.getInt(path) * TICKS_PER_SECOND;
	}

	private static float flt(String path) {
		return (float) CFG.getDouble(path);
	}

	private static java.util.Set<String> parseSet(String s) {
		java.util.Set<String> out = new java.util.HashSet<>();
		if (s == null) return out;
		for (String p : s.split(",")) {
			String v = p.trim();
			if (!v.isEmpty()) out.add(v);
		}
		return out;
	}
}
