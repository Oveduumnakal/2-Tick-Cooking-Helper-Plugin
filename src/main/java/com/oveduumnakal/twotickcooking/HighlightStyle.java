/*
 * Copyright (c) 2026, Oveduumnakal
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.oveduumnakal.twotickcooking;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.Stroke;

/** The glow and drawing behind the highlights. */
final class HighlightStyle
{
	/** Share of the border's strength the fill gets. */
	private static final double FILL_SHARE = 0.25;
	/** Length of one glow pulse in milliseconds. */
	private static final int PULSE_MILLIS = 1200;
	/** Weakest point of the glow, so a highlight never vanishes. */
	private static final double FLOOR = 0.35;

	private static final Stroke BORDER = new BasicStroke(2f);

	private HighlightStyle()
	{
	}

	/**
	 * The strength of a highlight now.
	 *
	 * @param glow whether highlights pulse
	 * @return the strength 0 to 1
	 */
	static double strength(boolean glow)
	{
		if (!glow)
			return 1;

		double phase = (double) (System.currentTimeMillis() % PULSE_MILLIS) / PULSE_MILLIS;
		return FLOOR + (1 - FLOOR) * (0.5 - 0.5 * Math.cos(2 * Math.PI * phase));
	}

	/**
	 * Fills a shape with a light tint of the color and borders it.
	 *
	 * @param graphics the graphics to draw on
	 * @param shape    the shape, or {@code null} to draw nothing
	 * @param color    the base color
	 * @param strength the strength 0 to 1
	 */
	static void draw(Graphics2D graphics, Shape shape, Color color, double strength)
	{
		if (shape == null)
			return;

		graphics.setColor(scale(color, strength * FILL_SHARE));
		graphics.fill(shape);
		graphics.setColor(scale(color, strength));
		graphics.setStroke(BORDER);
		graphics.draw(shape);
	}

	/**
	 * A color with its alpha scaled.
	 *
	 * @param color    the base color
	 * @param strength the strength 0 to 1
	 * @return the color at that strength
	 */
	static Color scale(Color color, double strength)
	{
		double clamped = Math.max(0, Math.min(1, strength));
		int alpha = (int) Math.round(color.getAlpha() * clamped);
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
	}
}
