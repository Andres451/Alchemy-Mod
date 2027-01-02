package andres451.potionsmod;

import andres451.potionsmod.alchemy_table.AlchemyRecipes;
import andres451.potionsmod.alchemy_table.TileEntityAlchemyTable;
import andres451.potionsmod.registry.ModBlocks;
import andres451.potionsmod.registry.ModEffects;
import andres451.potionsmod.registry.ModItems;
import andres451.potionsmod.registry.ModRecipes;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import turniplabs.halplibe.HalpLibe;
import turniplabs.halplibe.event.defs.CommonEvents;
import turniplabs.halplibe.helper.RecipeBuilder;
import turniplabs.halplibe.util.dependency.Key;
import net.minecraft.core.sound.SoundTypes;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.util.collection.NamespaceID;

public class PotionsMod implements ModInitializer {
	public static final String MOD_ID = HalpLibe.registerMod("potionsmod", true);
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final int ALCHEMY_TABLE_SCREEN_ID = 50;

	@Override
	public void onInitialize() {
		Config.load();
		Key key = Key.of(MOD_ID);
		CommonEvents.BEFORE_GAME_START.listen(key, this::beforeGameStart);
		CommonEvents.AFTER_GAME_START.listen(key, this::afterGameStart);
		CommonEvents.RECIPES_NAMESPACE_INIT.listen(key, () -> RecipeBuilder.initNameSpace(MOD_ID));
		CommonEvents.RECIPES_READY.listen(key, ModRecipes::init);

		net.minecraft.core.entity.EntityDispatcher.getInstance().addMapping(
			andres451.potionsmod.entity.MobSoulPig.class,
			net.minecraft.core.util.collection.NamespaceID.getPermanent(MOD_ID, "soul_pig"),
			andres451.potionsmod.entity.MobSoulPig::new);

		net.minecraft.core.entity.EntityDispatcher.getInstance().addMapping(
			andres451.potionsmod.entity.MobSoulCreeper.class,
			net.minecraft.core.util.collection.NamespaceID.getPermanent(MOD_ID, "soul_creeper"),
			andres451.potionsmod.entity.MobSoulCreeper::new);

		net.minecraft.core.entity.EntityDispatcher.getInstance().addMapping(
			andres451.potionsmod.entity.MobSoulStatue.class,
			net.minecraft.core.util.collection.NamespaceID.getPermanent(MOD_ID, "soul_statue"),
			andres451.potionsmod.entity.MobSoulStatue::new);

		ModEffects.init();
	}

	public void beforeGameStart() {
		ModItems.initItems();
		ModBlocks.initBlocks();
		TileEntityDispatcher.addMapping(TileEntityAlchemyTable.class, NamespaceID.fromPool(MOD_ID, "alchemy_table"));
		SoundTypes.register("potionsmod.drink");
		SoundTypes.loadSoundsJson("potionsmod");
	}

	public void afterGameStart() {
		AlchemyRecipes.init();
	}
}
