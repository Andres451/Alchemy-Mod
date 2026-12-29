package andres451.potionsmod;

import andres451.potionsmod.entity.MobRendererSoulCreeper;
import andres451.potionsmod.entity.MobRendererSoulPig;
import andres451.potionsmod.entity.MobSoulCreeper;
import andres451.potionsmod.entity.MobSoulPig;
import andres451.potionsmod.hud.ModHud;
import andres451.potionsmod.registry.ModModels;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.EntityRendererDispatcher;
import turniplabs.halplibe.event.defs.ClientEvents;
import turniplabs.halplibe.util.dependency.Key;

@Environment(EnvType.CLIENT)
public class PotionsModClient implements ClientModInitializer {
	private static final ModModels MODELS = new ModModels();

	@Override
	public void onInitializeClient() {
		Key key = Key.of(PotionsMod.MOD_ID);
		ClientEvents.BLOCK_MODEL_RELOAD.listen(key, MODELS::initBlockModels);
		ClientEvents.ITEM_MODEL_RELOAD.listen(key, MODELS::initItemModels);
		ClientEvents.AFTER_CLIENT_START.listen(key, this::afterClientStart);
	}

	private void afterClientStart() {
		MODELS.registerEffectRenderers();
		ModHud.register();
		EntityRendererDispatcher.instance.assignRenderer(MobSoulPig.class, new MobRendererSoulPig(0.7F));
		EntityRendererDispatcher.instance.assignRenderer(MobSoulCreeper.class, new MobRendererSoulCreeper(0.3F));
	}
}
