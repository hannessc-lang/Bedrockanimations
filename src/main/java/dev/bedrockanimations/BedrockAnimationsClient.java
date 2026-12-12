package dev.bedrockanimations;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BedrockAnimationsClient implements ClientModInitializer {
	public static final String MOD_ID = "bedrockanimations";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static KeyBinding openMenuKey;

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

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenuKey.wasPressed()) {
				if (client.currentScreen == null) {
					client.setScreen(new BedrockConfigScreen(null));
				}
			}
		});
	}
}
