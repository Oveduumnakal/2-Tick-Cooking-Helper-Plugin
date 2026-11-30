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

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/** Pile choice and locking. */
public class PileSelectorTest
{
	private final PileSelector selector = new PileSelector();

	private static Pile pile(int x, CookableFood food, int count, int heat)
	{
		return new Pile(x, 0, 0, food, count, heat, x, 200);
	}

	@Test
	public void picksTheBiggestPileBesideHeat()
	{
		Pile small = pile(1, CookableFood.SHARK, 2, 1);
		Pile big = pile(2, CookableFood.SHARK, 9, 2);
		Pile far = pile(3, CookableFood.SHARK, 20, 3);
		assertEquals(big, selector.select(Arrays.asList(small, big, far), null));
	}

	@Test
	public void staysOnThePileUntilItIsEmpty()
	{
		selector.select(Collections.singletonList(pile(1, CookableFood.SHARK, 9, 1)), null);
		Pile shrunk = pile(1, CookableFood.SHARK, 1, 1);
		Pile other = pile(2, CookableFood.SHARK, 9, 1);
		assertEquals(shrunk, selector.select(Arrays.asList(shrunk, other), null));
		assertEquals(other, selector.select(Collections.singletonList(other), null));
	}

	@Test
	public void ignoresOtherFoodsWhenOneIsPreferred()
	{
		Pile tuna = pile(1, CookableFood.TUNA, 9, 1);
		assertNull(selector.select(Collections.singletonList(tuna), CookableFood.SHARK));
	}
}
