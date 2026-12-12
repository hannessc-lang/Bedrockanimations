package dev.bedrockanimations;

/**
 * Zeitverlauf der Schlaganimation.
 *
 * Java berechnet den Schlag in der Ego-Perspektive aus sin(sqrt(progress) * PI). Die Bedrock Edition
 * wirkt knackiger: der Ausschlag kommt früher. Das ist eine Näherung (die genaue Kurve ist nicht
 * öffentlich), die Stärke ist über {@link BedrockConfig#snap} einstellbar.
 */
public final class BedrockSwing {
	private BedrockSwing() {
	}

	public static float remap(float progress, float snap) {
		if (progress <= 0.0F || progress >= 1.0F || snap <= 1.0F) {
			return progress;
		}
		return 1.0F - (float) Math.pow(1.0F - progress, snap);
	}
}
