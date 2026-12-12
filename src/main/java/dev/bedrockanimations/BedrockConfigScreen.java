package dev.bedrockanimations;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Einstellungsmenü: Seite 1 Funktionen (AN/AUS), Seite 2 Pose und Schwung (Regler). Speichert sofort. */
public class BedrockConfigScreen extends Screen {
	private enum Page { FEATURES, POSE }

	private static Page lastPage = Page.FEATURES;

	private final Screen parent;
	private Page page = lastPage;

	public BedrockConfigScreen(Screen parent) {
		super(Text.translatable("screen.bedrockanimations.title"));
		this.parent = parent;
	}

	private static Text state(boolean on) {
		return on
				? Text.translatable("screen.bedrockanimations.on").formatted(Formatting.GREEN, Formatting.BOLD)
				: Text.translatable("screen.bedrockanimations.off").formatted(Formatting.RED, Formatting.BOLD);
	}

	private ButtonWidget toggle(int x, int y, int w, String key, BooleanSupplier getter, Consumer<Boolean> setter) {
		return ButtonWidget.builder(Text.translatable(key, state(getter.getAsBoolean())), button -> {
			setter.accept(!getter.getAsBoolean());
			BedrockConfig.get().save();
			button.setMessage(Text.translatable(key, state(getter.getAsBoolean())));
		}).dimensions(x, y, w, 20).build();
	}

	@Override
	protected void init() {
		BedrockConfig c = BedrockConfig.get();
		int cx = this.width / 2;
		int top = 52;
		int row = 24;

		// Tabs
		ButtonWidget featuresTab = ButtonWidget.builder(Text.translatable("screen.bedrockanimations.tab_features"), b -> switchPage(Page.FEATURES))
				.dimensions(cx - 100, 26, 98, 20).build();
		ButtonWidget poseTab = ButtonWidget.builder(Text.translatable("screen.bedrockanimations.tab_pose"), b -> switchPage(Page.POSE))
				.dimensions(cx + 2, 26, 98, 20).build();
		featuresTab.active = this.page != Page.FEATURES;
		poseTab.active = this.page != Page.POSE;
		this.addDrawableChild(featuresTab);
		this.addDrawableChild(poseTab);

		if (this.page == Page.FEATURES) {
			this.addDrawableChild(toggle(cx - 100, top, 200, "screen.bedrockanimations.toggle", () -> c.enabled, v -> c.enabled = v));
			this.addDrawableChild(toggle(cx - 100, top + row * 1 + 6, 200, "screen.bedrockanimations.f_swing", () -> c.swingCurve, v -> c.swingCurve = v));
			this.addDrawableChild(toggle(cx - 100, top + row * 2 + 6, 200, "screen.bedrockanimations.f_cooldown", () -> c.noCooldownDip, v -> c.noCooldownDip = v));
			this.addDrawableChild(toggle(cx - 100, top + row * 3 + 6, 200, "screen.bedrockanimations.f_reequip", () -> c.noReequip, v -> c.noReequip = v));
			this.addDrawableChild(toggle(cx - 100, top + row * 4 + 6, 200, "screen.bedrockanimations.f_pose", () -> c.customPose, v -> c.customPose = v));
		} else {
			int lx = cx - 154;
			int rx = cx + 4;
			this.addDrawableChild(new ConfigSlider(lx, top, 150, 20, "screen.bedrockanimations.offset_x", -0.4, 0.4, c.offsetX, v -> c.offsetX = v));
			this.addDrawableChild(new ConfigSlider(lx, top + row, 150, 20, "screen.bedrockanimations.offset_y", -0.5, 0.3, c.offsetY, v -> c.offsetY = v));
			this.addDrawableChild(new ConfigSlider(lx, top + row * 2, 150, 20, "screen.bedrockanimations.offset_z", -0.5, 0.3, c.offsetZ, v -> c.offsetZ = v));
			this.addDrawableChild(new ConfigSlider(lx, top + row * 3, 150, 20, "screen.bedrockanimations.scale", 0.5, 1.6, c.scale, v -> c.scale = v));
			this.addDrawableChild(new ConfigSlider(rx, top, 150, 20, "screen.bedrockanimations.roll", -45.0, 45.0, c.roll, v -> c.roll = v));
			this.addDrawableChild(new ConfigSlider(rx, top + row, 150, 20, "screen.bedrockanimations.sweep", 0.0, 1.5, c.sweep, v -> c.sweep = v));
			this.addDrawableChild(new ConfigSlider(rx, top + row * 2, 150, 20, "screen.bedrockanimations.snap", 1.0, 2.5, c.snap, v -> c.snap = v));

			this.addDrawableChild(ButtonWidget.builder(Text.translatable("screen.bedrockanimations.preset_default"), b -> {
				c.resetPose();
				c.save();
				this.clearAndInit();
			}).dimensions(cx - 154, top + row * 4 + 6, 150, 20).build());
			this.addDrawableChild(ButtonWidget.builder(Text.translatable("screen.bedrockanimations.preset_java"), b -> {
				c.neutralPose();
				c.save();
				this.clearAndInit();
			}).dimensions(cx + 4, top + row * 4 + 6, 150, 20).build());
		}

		this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> this.close())
				.dimensions(cx - 100, this.height - 28, 200, 20).build());
	}

	private void switchPage(Page newPage) {
		this.page = newPage;
		lastPage = newPage;
		this.clearAndInit();
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		int cx = this.width / 2;
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 10, 0xFFFFFFFF);
		boolean on = BedrockConfig.get().enabled;
		Text hint = Text.translatable(this.page == Page.FEATURES
				? (on ? "screen.bedrockanimations.status_on" : "screen.bedrockanimations.status_off")
				: "screen.bedrockanimations.pose_hint");
		int y = this.page == Page.FEATURES ? 52 + 24 * 5 + 14 : 52 + 24 * 5 + 36;
		context.drawCenteredTextWithShadow(this.textRenderer, hint, cx, y,
				this.page == Page.FEATURES ? (on ? 0xFF55FF55 : 0xFFFF5555) : 0xFFAAAAAA);
	}

	@Override
	public void close() {
		BedrockConfig.get().save();
		if (this.client != null) {
			this.client.setScreen(this.parent);
		}
	}

	/** Regler für einen Zahlenwert der Konfiguration. */
	private static final class ConfigSlider extends SliderWidget {
		private final String key;
		private final double min;
		private final double max;
		private final Consumer<Float> setter;

		ConfigSlider(int x, int y, int width, int height, String key, double min, double max, double current, Consumer<Float> setter) {
			super(x, y, width, height, Text.empty(), (current - min) / (max - min));
			this.key = key;
			this.min = min;
			this.max = max;
			this.setter = setter;
			this.updateMessage();
		}

		private double actual() {
			return this.min + (this.max - this.min) * this.value;
		}

		@Override
		protected void updateMessage() {
			this.setMessage(Text.translatable(this.key, String.format("%.2f", this.actual())));
		}

		@Override
		protected void applyValue() {
			this.setter.accept((float) this.actual());
		}
	}
}
