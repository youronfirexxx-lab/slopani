package com.slopani;

/**
 * The full description of one animation. Every value is the "starting pose";
 * the animation eases from it back to the normal held position.
 */
public class Params {
	/** How long the animation lasts in milliseconds. */
	public int durationMs = 500;
	public Easing easing = Easing.EASE_OUT;

	/** Total degrees rotated around each axis (Y = spin like a coin, X = flip, Z = roll). */
	public float spinX = 0f, spinY = 0f, spinZ = 0f;

	/** Where the item starts, relative to its resting spot (screen space: +x right, +y up, +z toward you). */
	public float offX = 0f, offY = 0f, offZ = 0f;

	/** Extra height reached halfway through (a toss-up arc). */
	public float arc = 0f;

	/** Size multiplier at the start (1 = normal). */
	public float startScale = 1f;

	/** Side-to-side wobble: peak degrees and cycles over the animation. */
	public float wobbleDeg = 0f;
	public float wobbleCycles = 0f;

	public Params copy() {
		Params p = new Params();
		p.durationMs = durationMs;
		p.easing = easing;
		p.spinX = spinX;
		p.spinY = spinY;
		p.spinZ = spinZ;
		p.offX = offX;
		p.offY = offY;
		p.offZ = offZ;
		p.arc = arc;
		p.startScale = startScale;
		p.wobbleDeg = wobbleDeg;
		p.wobbleCycles = wobbleCycles;
		return p;
	}
}
