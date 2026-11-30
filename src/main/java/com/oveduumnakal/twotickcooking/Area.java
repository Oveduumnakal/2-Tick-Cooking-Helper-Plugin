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

/** A rectangle of world tiles on one plane, such as the footprint of a range. */
class Area
{
	private final int minX;
	private final int minY;
	private final int maxX;
	private final int maxY;
	private final int plane;

	Area(int minX, int minY, int maxX, int maxY, int plane)
	{
		this.minX = minX;
		this.minY = minY;
		this.maxX = maxX;
		this.maxY = maxY;
		this.plane = plane;
	}

	/**
	 * A single tile.
	 *
	 * @param x     world x
	 * @param y     world y
	 * @param plane plane
	 * @return the one-tile area
	 */
	static Area tile(int x, int y, int plane)
	{
		return new Area(x, y, x, y, plane);
	}

	/**
	 * Whether the tile lies inside this area.
	 *
	 * @param x world x
	 * @param y world y
	 * @return true when inside
	 */
	boolean contains(int x, int y)
	{
		return x >= minX && x <= maxX && y >= minY && y <= maxY;
	}

	/**
	 * Tiles between the closest points of two areas, counting a diagonal step as one.
	 *
	 * @param other the other area
	 * @return the distance, or {@link Integer#MAX_VALUE} across planes
	 */
	int distance(Area other)
	{
		if (plane != other.plane)
			return Integer.MAX_VALUE;

		int dx = Math.max(0, Math.max(minX - other.maxX, other.minX - maxX));
		int dy = Math.max(0, Math.max(minY - other.maxY, other.minY - maxY));
		return Math.max(dx, dy);
	}
}
