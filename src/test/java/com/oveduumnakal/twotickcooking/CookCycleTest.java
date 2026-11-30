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

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/** The cooking loop's states and click prediction. */
public class CookCycleTest
{
	private final CookCycle cycle = new CookCycle();

	private static CookInputs inputs(int raw, int pile)
	{
		CookInputs in = new CookInputs();
		in.raw = raw;
		in.pile = pile;
		in.freeSlots = 10;
		in.nearHeat = true;
		in.adjacentHeat = true;
		return in;
	}

	@Test
	public void dropsUntilOneIsLeftThenCooks()
	{
		assertEquals(CookState.DROP, cycle.state(inputs(2, 26)));
		assertEquals(CookState.COOK, cycle.state(inputs(1, 27)));
	}

	@Test
	public void noDropHighlightAwayFromHeat()
	{
		CookInputs in = inputs(5, 0);
		in.adjacentHeat = false;
		assertEquals(CookState.OFF, cycle.state(in));
	}

	@Test
	public void clicksMoveTheHighlightAtOnce()
	{
		cycle.click(CookClick.TAKE, CookState.TAKE);
		assertEquals(CookState.COOK, cycle.state(inputs(0, 5)));
		cycle.click(CookClick.COOK, CookState.COOK);
		assertEquals(CookState.TAKE, cycle.state(inputs(1, 4)));
	}

	@Test
	public void confirmingAnOlderClickKeepsTheNewerOne()
	{
		cycle.click(CookClick.TAKE, CookState.TAKE);
		cycle.click(CookClick.COOK, CookState.COOK);
		cycle.taken();
		assertEquals(CookState.TAKE, cycle.state(inputs(1, 4)));
		cycle.cooked();
		assertEquals(CookState.TAKE, cycle.state(inputs(0, 4)));
	}

	@Test
	public void clickingTheSameTargetTwiceDoesNotAdvanceTwice()
	{
		cycle.click(CookClick.TAKE, CookState.TAKE);
		cycle.click(CookClick.TAKE, CookState.COOK);
		cycle.taken();
		assertEquals(CookState.COOK, cycle.state(inputs(1, 4)));
	}

	@Test
	public void cancelledClickReturnsToTheTruth()
	{
		cycle.click(CookClick.TAKE, CookState.TAKE);
		cycle.cancel();
		assertEquals(CookState.TAKE, cycle.state(inputs(0, 5)));
	}

	@Test
	public void standingStillDropsAnUnconfirmedClick()
	{
		cycle.click(CookClick.TAKE, CookState.TAKE);
		for (int i = 0; i < CookCycle.STALL_TICKS; i++)
			cycle.tick(false, inputs(0, 5));

		assertEquals(CookState.TAKE, cycle.state(inputs(0, 5)));
	}

	@Test
	public void walkingKeepsAnUnconfirmedClick()
	{
		cycle.click(CookClick.TAKE, CookState.TAKE);
		for (int i = 0; i < 10; i++)
			cycle.tick(true, inputs(0, 5));

		assertEquals(CookState.COOK, cycle.state(inputs(0, 5)));
	}

	@Test
	public void emptyPileAfterCookingGoesToTheBank()
	{
		cycle.cooked();
		CookInputs in = inputs(0, 0);
		in.results = 20;
		assertEquals(CookState.BANK, cycle.state(in));
	}

	@Test
	public void cookedFoodCarriedWithoutATripShowsNothing()
	{
		CookInputs in = inputs(0, 0);
		in.results = 20;
		assertEquals(CookState.OFF, cycle.state(in));
	}

	@Test
	public void fullInventoryBanksThenTakesAgain()
	{
		CookInputs in = inputs(0, 6);
		in.results = 28;
		in.freeSlots = 0;
		assertEquals(CookState.BANK, cycle.state(in));
		assertEquals(CookState.TAKE, cycle.state(inputs(0, 6)));
	}

	@Test
	public void withdrawNeedsAKnownFoodAndABankNearHeat()
	{
		CookInputs in = inputs(0, 0);
		in.bankOpen = true;
		in.foodKnown = true;
		assertEquals(CookState.OFF, cycle.state(in));
		in.bankNearHeat = true;
		assertEquals(CookState.WITHDRAW, cycle.state(in));
		in.foodKnown = false;
		assertEquals(CookState.OFF, cycle.state(in));
	}
}
