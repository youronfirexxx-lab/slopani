package com.slopani;

/** Easing curves. Input and output are 0..1 (BACK and ELASTIC overshoot on purpose). */
public enum Easing {
	LINEAR("Linear"),
	EASE_IN("Ease In"),
	EASE_OUT("Ease Out"),
	EASE_IN_OUT("Ease In-Out"),
	BACK("Back (overshoot)"),
	ELASTIC("Elastic"),
	BOUNCE("Bounce");

	public final String label;

	Easing(String label) {
		this.label = label;
	}

	public Easing next() {
		Easing[] all = values();
		return all[(ordinal() + 1) % all.length];
	}

	public float apply(float t) {
		switch (this) {
			case EASE_IN:
				return t * t * t;
			case EASE_OUT: {
				float u = 1f - t;
				return 1f - u * u * u;
			}
			case EASE_IN_OUT:
				return t < 0.5f ? 4f * t * t * t : 1f - (float) Math.pow(-2f * t + 2f, 3) / 2f;
			case BACK: {
				float c1 = 1.70158f, c3 = c1 + 1f;
				float u = t - 1f;
				return 1f + c3 * u * u * u + c1 * u * u;
			}
			case ELASTIC: {
				if (t <= 0f) return 0f;
				if (t >= 1f) return 1f;
				return (float) (Math.pow(2, -10 * t) * Math.sin((t * 10 - 0.75) * (2 * Math.PI / 3)) + 1);
			}
			case BOUNCE:
				return bounceOut(t);
			case LINEAR:
			default:
				return t;
		}
	}

	private static float bounceOut(float t) {
		float n1 = 7.5625f, d1 = 2.75f;
		if (t < 1f / d1) {
			return n1 * t * t;
		} else if (t < 2f / d1) {
			t -= 1.5f / d1;
			return n1 * t * t + 0.75f;
		} else if (t < 2.5f / d1) {
			t -= 2.25f / d1;
			return n1 * t * t + 0.9375f;
		} else {
			t -= 2.625f / d1;
			return n1 * t * t + 0.984375f;
		}
	}
}
