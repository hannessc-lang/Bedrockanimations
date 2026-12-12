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
 * Alle Felder werden pro Frame gelesen, Änderungen wirken daher sofort.
 */
public final class BedrockConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("bedrockanimations.json");
	private static final int CURRENT_VERSION = 2;

	private static BedrockConfig instance = new BedrockConfig();

	/** Config-Version, dient der Migration alter Werte. */
	public int version = CURRENT_VERSION;

	/** Hauptschalter. AUS = komplettes Java-Verhalten. */
	public boolean enabled = true;

	// Einzelne Funktionen
	public boolean swingCurve = true;
	public boolean noCooldownDip = true;
	public boolean noReequip = true;
	public boolean customPose = true;

	// Pose und Schwung (Werte für die Haupthand; die Seite wird automatisch gespiegelt)
	/** Seitlicher Versatz. Negativ = zur Bildmitte, positiv = zum Bildrand. */
	public float offsetX = -0.06F;
	/** Höhe. Negativ = tiefer. */
	public float offsetY = -0.04F;
	/** Tiefe. Negativ = weiter weg. */
	public float offsetZ = 0.0F;
	/** Größe des Items (1.0 = Java). */
	public float scale = 1.0F;
	/** Neigung in Grad. Positiv = Klinge zeigt zur Bildmitte. */
	public float roll = 12.0F;
	/** Stärke des seitlichen Schwungbogens (0 = aus). */
	public float sweep = 0.6F;
	/** Schlagkurve: 1.0 = Java, größer = früherer Ausschlag. */
	public float snap = 1.6F;

	public static BedrockConfig get() {
		return instance;
	}

	/** Setzt Pose und Schwung auf die Standardwerte (Hauptschalter und Funktionen bleiben). */
	public void resetPose() {
		BedrockConfig d = new BedrockConfig();
		offsetX = d.offsetX;
		offsetY = d.offsetY;
		offsetZ = d.offsetZ;
		scale = d.scale;
		roll = d.roll;
		sweep = d.sweep;
		snap = d.snap;
	}

	/** Neutrale Werte: Pose und Schwung verhalten sich wie in Java. */
	public void neutralPose() {
		offsetX = 0.0F;
		offsetY = 0.0F;
		offsetZ = 0.0F;
		scale = 1.0F;
		roll = 0.0F;
		sweep = 0.0F;
		snap = 1.0F;
	}

	public static void load() {
		if (!Files.exists(PATH)) {
			instance.save();
			return;
		}
		try (Reader reader = Files.newBufferedReader(PATH)) {
			BedrockConfig loaded = GSON.fromJson(reader, BedrockConfig.class);
			if (loaded != null) {
				if (loaded.version < CURRENT_VERSION) {
					// Alte Pose-Werte (v1.1) waren eine Fehleinschätzung und werden ersetzt.
					loaded.resetPose();
					loaded.version = CURRENT_VERSION;
				}
				instance = loaded;
			}
		} catch (IOException | RuntimeException e) {
			BedrockAnimationsClient.LOGGER.warn("Konfiguration konnte nicht gelesen werden, nutze Standardwerte", e);
			instance = new BedrockConfig();
		}
		instance.save();
	}

	public void save() {
		try (Writer writer = Files.newBufferedWriter(PATH)) {
			GSON.toJson(this, writer);
		} catch (IOException e) {
			BedrockAnimationsClient.LOGGER.warn("Konfiguration konnte nicht gespeichert werden", e);
		}
	}
}
