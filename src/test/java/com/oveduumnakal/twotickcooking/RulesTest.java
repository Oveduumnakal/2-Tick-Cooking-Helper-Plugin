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

import java.util.EnumSet;

import org.junit.Test;

import net.runelite.api.gameval.ItemID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Warnings, distances and the food list. */
public class RulesTest
{
	private static final Pile FRESH = new Pile(0, 0, 0, CookableFood.SHARK, 5, 1, 0, 200);

	@Test
	public void eachWarningFiresAndClears()
	{
		assertEquals(EnumSet.of(Warning.TWO_RAW), MistakeChecker.check(true, 2, 1, true, FRESH));
		assertTrue(MistakeChecker.check(false, 28, 1, true, FRESH).isEmpty());
		assertEquals(EnumSet.of(Warning.SECOND_FOOD), MistakeChecker.check(true, 1, 2, true, FRESH));
		Pile old = new Pile(0, 0, 0, CookableFood.SHARK, 5, 1, 0, MistakeChecker.DESPAWN_WARNING_TICKS);
		assertEquals(EnumSet.of(Warning.DESPAWNING), MistakeChecker.check(true, 1, 1, true, old));
	}

	@Test
	public void distanceCountsFromTheNearestEdge()
	{
		Area range = new Area(10, 10, 11, 11, 0);
		assertEquals(1, range.distance(Area.tile(12, 12, 0)));
		assertEquals(20, range.distance(Area.tile(31, 10, 0)));
		assertEquals(Integer.MAX_VALUE, range.distance(Area.tile(10, 10, 1)));
	}

	@Test
	public void twoResultFoodsAreLeftOut()
	{
		assertEquals(null, CookableFood.fromRaw(ItemID.TBWT_RAW_KARAMBWAN));
		assertEquals(CookableFood.SHARK, CookableFood.fromRaw(ItemID.RAW_SHARK));
		assertTrue(CookableFood.isResult(ItemID.BURNT_SHARK));
		assertFalse(CookableFood.isResult(ItemID.RAW_SHARK));
	}
}
