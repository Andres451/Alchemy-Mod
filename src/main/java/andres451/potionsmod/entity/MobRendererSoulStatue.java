package andres451.potionsmod.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.MobRendererBipedArmored;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.useless.dragonfly.models.entity.StaticEntityModel;

@Environment(EnvType.CLIENT)
public class MobRendererSoulStatue extends MobRendererBipedArmored<MobSoulStatue> {
	public MobRendererSoulStatue(float shadowSize) {
		super(shadowSize);
	}

	@Override
	protected @Nullable StaticEntityModel getActiveModel(@NotNull MobSoulStatue entity) {
		return entity.getMaterial() == MobSoulStatue.PIGMAN ? this.getModel("main.pigman") : this.getModel("main");
	}
}
