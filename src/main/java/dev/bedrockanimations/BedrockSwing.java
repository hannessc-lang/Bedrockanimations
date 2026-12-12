package dev.bedrockanimations;

/**
 * Zeitverlauf der Schlaganimation.
 *
 * Java berechnet den Schlag in der Ego-Perspektive aus sin(sqrt(progress) * PI). Die Bedrock Edition
 * wirkt "knackiger": der Ausschlag kommt früher und das Zurückschwingen dauert länger.
 * Das ist eine Näherung, keine 1:1-Kopie der Bedrock-Kurve (diese ist nicht öffentlich dokumentiert).
 * Anpassbar über {@link #SNAP}.
 */
public final class BedrockSwing {
	/** 1.0 = Java-Original. Größer = früherer Ausschlag. */
	public static final float SNAP = 1.6F;

	private BedrockSwing() {
	}

	public static float remap(float progress) {
		if (progress <= 0.0F || progress >= 1.0F) {
			return progress;
		}
		return 1.0F - (float) Math.pow(1.0F - progress, SNAP);
	}
}
