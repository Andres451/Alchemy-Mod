package andres451.potionsmod.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.hud.component.ComponentAnchor;
import net.minecraft.client.gui.hud.component.HudComponents;
import net.minecraft.client.gui.hud.component.layout.LayoutAbsolute;
import net.minecraft.client.gui.options.components.BooleanOptionComponent;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.OptionBoolean;

@Environment(EnvType.CLIENT)
public final class ModHud {
	private ModHud() {}

	public static final String EFFECTS_KEY = "potionsmod_effects";
	public static final OptionBoolean EFFECTS_RIGHT_TO_LEFT = GameSettings.register(new OptionBoolean("potionsmod.effectsRightToLeft", true));
	private static boolean done;

	public static void register() {
		if (done) return;
		done = true;
		EffectsHudComponent component = new EffectsHudComponent(EFFECTS_KEY,
			new LayoutAbsolute(1.0F, 0.0F, ComponentAnchor.TOP_RIGHT, 0, 0));
		component.addAttachedOption(EFFECTS_RIGHT_TO_LEFT, () -> new BooleanOptionComponent(EFFECTS_RIGHT_TO_LEFT));
		HudComponents.register(component);
		EffectsHudComponent.instance = component;
		GameSettings.loadOptions();
	}
}
