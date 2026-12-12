package dev.bedrockanimations;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.Consumer;

/** Einstellungsmenü mit AN/AUS-Schalter. Speichert sofort. */
public class BedrockConfigScreen extends Screen {
	private final Screen parent;

	public BedrockConfigScreen(Screen parent) {
		super(Text.translatable("screen.bedrockanimations.title"));
		this.parent = parent;
	}

	private static Text toggleLabel() {
		boolean on = BedrockConfig.get().enabled;
		Text state = on
				? Text.translatable("screen.bedrockanimations.on").formatted(Formatting.GREEN, Formatting.BOLD)
				: Text.translatable("screen.bedrockanimations.off").formatted(Formatting.RED, Formatting.BOLD);
		return Text.translatable("screen.bedrockanimations.toggle", state);
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		int cy = this.height / 2;

		this.addDrawableChild(ButtonWidget.builder(toggleLabel(), button -> {
			BedrockConfig config = BedrockConfig.get();
			config.enabled = !config.enabled;
			config.save();
			button.setMessage(toggleLabel());
		}).dimensions(cx - 100, cy - 10, 200, 20).build());

		BedrockConfig c = BedrockConfig.get();
		this.addDrawableChild(new ConfigSlider(cx - 100, cy + 16, 200, 20, "screen.bedrockanimations.offset_x", -0.4, 0.4, c.offsetX, v -> c.offsetX = v));
		this.addDrawableChild(new ConfigSlider(cx - 100, cy + 40, 200, 20, "screen.bedrockanimations.offset_y", -0.5, 0.3, c.offsetY, v -> c.offsetY = v));
		this.addDrawableChild(new ConfigSlider(cx - 100, cy + 64, 200, 20, "screen.bedrockanimations.offset_z", -0.5, 0.3, c.offsetZ, v -> c.offsetZ = v));
		this.addDrawableChild(new ConfigSlider(cx - 100, cy + 88, 200, 20, "screen.bedrockanimations.sweep", 0.0, 1.5, c.sweep, v -> c.sweep = v));

		this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> this.close())
				.dimensions(cx - 100, cy + 116, 200, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		int cx = this.width / 2;
		int cy = this.height / 2;
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, cy - 45, 0xFFFFFFFF);
		boolean on = BedrockConfig.get().enabled;
		Text status = Text.translatable(on
				? "screen.bedrockanimations.status_on"
				: "screen.bedrockanimations.status_off");
		context.drawCenteredTextWithShadow(this.textRenderer, status, cx, cy - 28, on ? 0xFF55FF55 : 0xFFFF5555);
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
