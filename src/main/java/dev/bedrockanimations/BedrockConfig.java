package dev.bedrockanimations;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Persistente Einstellungen (config/bedrockanimations.json).
 * Das Feld {@link #enabled} wird bei jedem Frame gelesen, Änderungen wirken daher sofort.
 */
public final class BedrockConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("bedrockanimations.json");

	private static BedrockConfig instance = new BedrockConfig();

	public boolean enabled = true;

	/** Seitlicher Versatz des Items (positiv = weiter zum Rand der jeweiligen Hand). */
	public float offsetX = 0.10F;
	/** Höhenversatz des Items (negativ = tiefer). */
	public float offsetY = -0.12F;
	/** Zusätzliche Tiefe (negativ = weiter weg). */
	public float offsetZ = 0.0F;
	/** Stärke des seitlichen Schwungbogens (0 = Java-Original). */
	public float sweep = 0.6F;

	public static BedrockConfig get() {
		return instance;
	}

	public static void load() {
		if (!Files.exists(PATH)) {
			instance.save();
			return;
		}
		try (Reader reader = Files.newBufferedReader(PATH)) {
			BedrockConfig loaded = GSON.fromJson(reader, BedrockConfig.class);
			if (loaded != null) {
				instance = loaded;
			}
		} catch (IOException | RuntimeException e) {
			BedrockAnimationsClient.LOGGER.warn("Konfiguration konnte nicht gelesen werden, nutze Standardwerte", e);
			instance = new BedrockConfig();
		}
	}

	public void save() {
		try (Writer writer = Files.newBufferedWriter(PATH)) {
			GSON.toJson(this, writer);
		} catch (IOException e) {
			BedrockAnimationsClient.LOGGER.warn("Konfiguration konnte nicht gespeichert werden", e);
		}
	}
}
