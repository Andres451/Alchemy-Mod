package andres451.potionsmod.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.util.helper.Color;
import net.minecraft.core.util.helper.MathHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.useless.dragonfly.models.entity.BoneTransform;
import org.useless.dragonfly.models.entity.StaticEntityModel;

@Environment(EnvType.CLIENT)
public class MobRendererSoulCreeper extends MobRenderer<MobSoulCreeper> {
	public MobRendererSoulCreeper(float shadowSize) {
		super(shadowSize);
	}

	@Override
	protected @Nullable StaticEntityModel getAndSetupModelForLayer(@NotNull MobSoulCreeper entity, float brightness, float partialTick, int layer) {
		StaticEntityModel model = this.getModel("main");
		model.resetBones();
		float bodyYaw = this.getBodyYaw(entity, partialTick);
		float headYaw = this.getHeadYaw(entity, partialTick) - bodyYaw;
		float headPitch = this.getHeadPitch(entity, partialTick);
		float limbSwing = this.getLimbSwing(entity, partialTick);
		float limbYaw = this.getLimbYaw(entity, partialTick);
		float limbPitch = this.getLimbPitch(entity, partialTick);
		BoneTransform head = model.getTransform("head");
		BoneTransform leg0 = model.getTransform("leg0");
		BoneTransform leg1 = model.getTransform("leg1");
		BoneTransform wing0 = model.getTransform("wing0");
		BoneTransform wing1 = model.getTransform("wing1");
		head.rotX = headPitch;
		head.rotY = headYaw;
		leg0.rotX = (MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbYaw);
		leg1.rotX = (MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbYaw);
		wing0.rotZ = limbPitch;
		wing1.rotZ = (-limbPitch);
		return model;
	}

	@Override
	protected float getLimbPitch(@NotNull MobSoulCreeper entity, float partialTick) {
		float flap = MathHelper.lerp(entity.oFlap, entity.flap, partialTick);
		float flapSpeed = MathHelper.lerp(entity.oFlapSpeed, entity.flapSpeed, partialTick);
		return (MathHelper.sin(flap) + 1.0F) * flapSpeed;
	}

	@Override
	protected void preRenderTransform(@NotNull MobSoulCreeper entity, double x, double y, double z, float yaw, float partialTick) {
		super.preRenderTransform(entity, x, y, z, yaw, partialTick);
		GLRenderer.modelM4f().translate(0.0F, 0.3F, 0.0F);
		float g = MathHelper.clamp(entity.getSwelling(partialTick), 0.0F, 1.0F);
		float wobble = 1.0F + MathHelper.sin(g * 100.0F) * g * 0.01F;
		g *= g;
		g *= g;
		float s = (1.0F + g * 0.8F) * wobble;
		float hs = (1.0F + g * 0.8F) / wobble; // TODO: check
		GLRenderer.modelM4f().scale(s, hs, s);
	}

	@Override
	protected int getOverlayColor(@NotNull MobSoulCreeper entity, float partialTick) {
		float step = entity.getSwelling(partialTick);
		return (int) (step * 10.0F) % 2 == 0 ? 0
			: Color.intToIntARGB(MathHelper.clamp((int) (step * 0.2F * 255.0F), 0, 255), 255, 255, 255);
	}
}
