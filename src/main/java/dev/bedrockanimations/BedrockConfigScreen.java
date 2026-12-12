package dev.bedrockanimations;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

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

		this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> this.close())
				.dimensions(cx - 100, cy + 20, 200, 20).build());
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
		if (this.client != null) {
			this.client.setScreen(this.parent);
		}
	}
}
