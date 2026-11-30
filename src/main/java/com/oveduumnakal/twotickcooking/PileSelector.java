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

import java.util.Comparator;
import java.util.List;
import javax.inject.Singleton;

/**
 * Chooses which pile to cook from and stays on it until it is empty. Only piles beside a heat source count. The
 * preferred food wins, then the biggest pile, then the closest one.
 */
@Singleton
class PileSelector
{
	/** Farthest a pile may lie from a heat source. */
	static final int MAX_HEAT_DISTANCE = 2;

	private Pile locked;

	/**
	 * The pile to use.
	 *
	 * @param piles     the player's piles now
	 * @param preferred the food being cooked, or {@code null}
	 * @return the pile, or {@code null} when none qualifies
	 */
	Pile select(List<Pile> piles, CookableFood preferred)
	{
		Pile current = piles.stream()
			.filter(this::isLocked)
			.filter(pile -> preferred == null || pile.getFood() == preferred)
			.findFirst()
			.orElse(null);

		if (current == null)
			current = piles.stream()
				.filter(pile -> pile.getHeatDistance() <= MAX_HEAT_DISTANCE)
				.filter(pile -> preferred == null || pile.getFood() == preferred)
				.min(Comparator.<Pile>comparingInt(pile -> -pile.getCount())
					.thenComparingInt(Pile::getPlayerDistance))
				.orElse(null);

		locked = current;
		return current;
	}

	/** Whether the pile is the one already chosen. */
	private boolean isLocked(Pile pile)
	{
		return locked != null && pile.getX() == locked.getX() && pile.getY() == locked.getY()
			&& pile.getPlane() == locked.getPlane() && pile.getFood() == locked.getFood();
	}

	/** Forgets the chosen pile. */
	void reset()
	{
		locked = null;
	}
}
