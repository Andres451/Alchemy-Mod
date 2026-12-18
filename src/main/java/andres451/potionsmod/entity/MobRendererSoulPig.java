package andres451.potionsmod.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.MobRendererPig;
import net.minecraft.core.entity.animal.MobPig;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class MobRendererSoulPig extends MobRendererPig {
	public MobRendererSoulPig(float shadowSize) {
		super(shadowSize);
	}

	// STOP RENDERING SADDLE
	@Override
	protected int maxRenderLayer(@NotNull MobPig entity) {
		return 0;
	}
}
