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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import javax.inject.Singleton;

/**
 * Works out the next click. The inventory and the pile are the truth; a click on the pile or the heat source is
 * remembered until the inventory confirms it, so the highlight can move on at once. A click that is never confirmed
 * is forgotten when the player clicks something else or stands still for {@link #STALL_TICKS} ticks.
 */
@Singleton
class CookCycle
{
	/** Ticks without movement or inventory change after which unconfirmed clicks are dropped. */
	static final int STALL_TICKS = 3;

	private final Deque<CookClick> pending = new ArrayDeque<>();
	private int stalled;
	private boolean tripActive;
	private boolean loopStarted;

	/**
	 * What to highlight, counting clicks the game has not confirmed yet.
	 *
	 * @param in what the game says now
	 * @return the state to show
	 */
	CookState state(CookInputs in)
	{
		CookClick last = pending.peekLast();
		if (last == null)
			return truth(in);

		if (last == CookClick.TAKE)
			return CookState.COOK;

		return in.pile > 0 ? CookState.TAKE : CookState.BANK;
	}

	/** What the inventory and pile alone call for. */
	private CookState truth(CookInputs in)
	{
		if (in.raw >= 2)
			return in.adjacentHeat ? CookState.DROP : CookState.OFF;

		if (in.raw == 1)
			return in.nearHeat ? CookState.COOK : CookState.OFF;

		if (in.pile > 0)
			return in.freeSlots == 0 && in.results > 0 ? CookState.BANK : CookState.TAKE;

		if (in.bankOpen)
			return in.bankNearHeat && in.foodKnown ? CookState.WITHDRAW : CookState.OFF;

		return tripActive && in.results > 0 ? CookState.BANK : CookState.OFF;
	}

	/**
	 * Records a click on the pile or heat source. Only the click the shown state asks for moves the loop on, so
	 * clicking the same target again changes nothing.
	 *
	 * @param click the click
	 * @param shown the state shown when it was made
	 */
	void click(CookClick click, CookState shown)
	{
		boolean expected = click == CookClick.TAKE ? shown == CookState.TAKE : shown == CookState.COOK;
		if (!expected)
			return;

		pending.addLast(click);
		stalled = 0;
	}

	/** Forgets unconfirmed clicks, as when the player walks or clicks something else. */
	void cancel()
	{
		pending.clear();
		stalled = 0;
	}

	/** A raw food arrived in the inventory. */
	void taken()
	{
		confirm(CookClick.TAKE);
	}

	/** A raw food was cooked or burnt. */
	void cooked()
	{
		confirm(CookClick.COOK);
		tripActive = true;
		loopStarted = true;
	}

	/** Drops the oldest matching click and any older ones. */
	private void confirm(CookClick click)
	{
		stalled = 0;
		int index = new ArrayList<>(pending).indexOf(click);
		for (int i = 0; i <= index; i++)
			pending.pollFirst();
	}

	/** The bank was opened: the loop is over until the next food is cooked. */
	void bankOpened()
	{
		cancel();
		loopStarted = false;
	}

	/**
	 * Runs once per game tick.
	 *
	 * @param moved whether the player changed tile since the last tick
	 * @param in    what the game says now
	 */
	void tick(boolean moved, CookInputs in)
	{
		if (tripActive && in.raw == 0 && in.results == 0 && in.pile == 0)
			tripActive = false;

		if (pending.isEmpty() || moved)
		{
			stalled = 0;
			return;
		}

		stalled++;
		if (stalled >= STALL_TICKS)
			cancel();
	}

	/** Forgets everything, as on logout or a world hop. */
	void reset()
	{
		cancel();
		tripActive = false;
		loopStarted = false;
	}

	boolean isLoopStarted()
	{
		return loopStarted;
	}
}
