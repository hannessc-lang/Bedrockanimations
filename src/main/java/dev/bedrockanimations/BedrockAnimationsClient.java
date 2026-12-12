package dev.bedrockanimations;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BedrockAnimationsClient implements ClientModInitializer {
	public static final String MOD_ID = "bedrockanimations";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static KeyBinding openMenuKey;
	private static KeyBinding quickToggleKey;

	@Override
	public void onInitializeClient() {
		BedrockConfig.load();

		// Ab 1.21.9 benötigen Keybinds ein KeyBinding.Category-Objekt.
		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

		// Frei belegbar unter Optionen > Steuerung > Tastenbelegung.
		openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.bedrockanimations.open_menu",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_B,
				category
		));

		// Schnell-Umschalter, standardmäßig unbelegt.
		quickToggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.bedrockanimations.quick_toggle",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_UNKNOWN,
				category
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (quickToggleKey.wasPressed()) {
				BedrockConfig config = BedrockConfig.get();
				config.enabled = !config.enabled;
				config.save();
				if (client.player != null) {
					Text state = config.enabled
							? Text.translatable("screen.bedrockanimations.on").formatted(Formatting.GREEN)
							: Text.translatable("screen.bedrockanimations.off").formatted(Formatting.RED);
					client.player.sendMessage(Text.translatable("screen.bedrockanimations.toggle", state), true);
				}
			}
			while (openMenuKey.wasPressed()) {
				if (client.currentScreen == null) {
					client.setScreen(new BedrockConfigScreen(null));
				}
			}
		});
	}
}
