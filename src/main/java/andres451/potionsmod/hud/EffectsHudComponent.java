package andres451.potionsmod.hud;

import andres451.potionsmod.registry.ModEffects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.hud.HudIngame;
import net.minecraft.client.gui.hud.component.HudComponentMovable;
import net.minecraft.client.gui.hud.component.layout.Layout;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import sunsetsatellite.catalyst.effects.Options;
import sunsetsatellite.catalyst.effects.api.effect.Effect;
import sunsetsatellite.catalyst.effects.api.effect.options.EffectDisplayPlace;
import sunsetsatellite.catalyst.effects.api.effect.render.EffectRenderer;
import sunsetsatellite.catalyst.effects.api.effect.render.EffectRendererDispatcher;

@Environment(EnvType.CLIENT)
public class EffectsHudComponent extends HudComponentMovable {
	public static EffectsHudComponent instance;
	public static boolean fitTooltip;

	public static final int PER_ROW = 10, ROWS = 3;
	public static final int CELL = 24, ICON = 20;
	public static final int ORIGIN = 4;
	public static final int TIP_PADDING = 12;
	private static final int WIDTH = PER_ROW * CELL - (CELL - ICON);
	private static final int HEIGHT = ROWS * CELL - (CELL - ICON);

	public EffectsHudComponent(String key, Layout layout) {
		super(key, WIDTH, HEIGHT, layout);
	}

	public static boolean active(Minecraft mc) {
		return instance != null && mc.thePlayer != null;
	}

	public static int offsetX(Minecraft mc) {
		return instance.getLayout().getComponentX(instance, mc.resolution.getScaledWidthScreenCoords()) - ORIGIN;
	}

	public static int offsetY(Minecraft mc) {
		return instance.getLayout().getComponentY(instance, mc.resolution.getScaledHeightScreenCoords()) - ORIGIN;
	}

	private static boolean rtl() {
		return ModHud.EFFECTS_RIGHT_TO_LEFT.value;
	}

	public static int[] cellOf(int index) {
		int col = index % PER_ROW, row = index / PER_ROW;
		int visualCol = rtl() ? PER_ROW - 1 - col : col;
		return new int[]{ORIGIN + visualCol * CELL, ORIGIN + row * CELL};
	}

	public static int[] toRowSpace(int ax, int ay) {
		int rx = ax - ORIGIN, ry = ay - ORIGIN;
		if (rx < 0 || ry < 0 || rx / CELL >= PER_ROW) return new int[]{-10000, -10000};
		int visualCol = rx / CELL, row = ry / CELL;
		int col = rtl() ? PER_ROW - 1 - visualCol : visualCol;
		int index = row * PER_ROW + col;
		return new int[]{ORIGIN + index * CELL + rx % CELL, ORIGIN + ry % CELL};
	}

	public static int fitOffset(Minecraft mc, String text, int x, int xOffset) {
		int width = textWidth(mc, text) + TIP_PADDING;
		int screenX = x + offsetX(mc);
		int screenW = mc.resolution.getScaledWidthScreenCoords();
		if (screenX + xOffset + width <= screenW - 2) return xOffset;
		return Math.max(-width - 4, 2 - screenX);
	}

	private static int textWidth(Minecraft mc, String text) {
		int max = 0;
		for (String line : text.split("\n")) {
			StringBuilder plain = new StringBuilder();
			for (int i = 0; i < line.length(); i++) {
				char c = line.charAt(i);
				if (c == 167) { i++; continue; }
				plain.append(c);
			}
			max = Math.max(max, mc.font.stringWidth(plain.toString()));
		}
		return max;
	}

	@Override
	public boolean isVisible() {
		return mc.thePlayer != null && GameSettings.IMMERSIVE_MODE.drawHotbar();
	}

	@Override
	public boolean isPreviewTranslucent() {
		return Options.effectDisplayPlaceEnumOption.value == EffectDisplayPlace.INVENTORY;
	}

	@Override
	public void render(HudIngame hud, int xSizeScreen, int ySizeScreen, float partialTick) { }

	@Override
	public void renderPreview(Gui gui, Layout layout, int xSizeScreen, int ySizeScreen) {
		int x0 = layout.getComponentX(this, xSizeScreen);
		int y0 = layout.getComponentY(this, ySizeScreen);
		GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		if (isPreviewTranslucent()) this.renderTranslucency();
		GLRenderer.disableState(State.BLEND);
		for (int i = 0; i < ModEffects.ALL.length; i++) {
			Effect effect = ModEffects.ALL[i];
			EffectRenderer<?> renderer = EffectRendererDispatcher.getInstance().getDispatch(effect);
			if (renderer == null) continue;
			int[] cell = cellOf(i);
			renderer.drawIcon(mc, gui, x0 + cell[0] - ORIGIN, y0 + cell[1] - ORIGIN);
		}
	}
}
