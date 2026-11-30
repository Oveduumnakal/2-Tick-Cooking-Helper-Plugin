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

import javax.inject.Inject;
import javax.inject.Singleton;

import net.runelite.api.Client;
import net.runelite.api.Menu;
import net.runelite.api.MenuEntry;

/**
 * Moves Take for the pile's food to the top of the menu while the pile is the next click. It only reorders; no entry
 * is removed.
 */
@Singleton
class CookMenuSwapper
{
	private final Client client;
	private final TwoTickCookingConfig config;
	private final CookSession session;

	@Inject
	CookMenuSwapper(Client client, TwoTickCookingConfig config, CookSession session)
	{
		this.client = client;
		this.config = config;
		this.session = session;
	}

	/** Reorders the menu under the cursor. */
	void onPostMenuSort()
	{
		if (!config.swapTake() || session.getState() != CookState.TAKE)
			return;

		Menu menu = client.getMenu();
		MenuEntry[] entries = menu.getMenuEntries();
		for (int i = entries.length - 1; i >= 0; i--)
		{
			MenuEntry entry = entries[i];
			boolean onPile = entry.getType().name().startsWith("GROUND_ITEM_")
				&& session.isPileEntry(entry.getIdentifier(), entry.getParam0(), entry.getParam1());
			if (promotes(session.getState(), entry.getOption(), onPile))
			{
				menu.setMenuEntries(promoteToTop(entries, i));
				return;
			}
		}
	}

	/**
	 * Whether an entry belongs on top.
	 *
	 * @param state  the state shown
	 * @param option the entry's option
	 * @param onPile whether it targets the pile's food on the pile's tile
	 * @return true for the pile's Take while the pile is the next click
	 */
	static boolean promotes(CookState state, String option, boolean onPile)
	{
		return state == CookState.TAKE && onPile && TwoTickCookingIds.TAKE.equals(option);
	}

	/**
	 * A copy of the menu with one entry moved to the last slot, which is the top of the visible menu.
	 *
	 * @param entries the menu
	 * @param index   the entry to move
	 * @param <T>     the entry type
	 * @return the reordered copy
	 */
	static <T> T[] promoteToTop(T[] entries, int index)
	{
		T[] reordered = entries.clone();
		System.arraycopy(entries, index + 1, reordered, index, entries.length - index - 1);
		reordered[entries.length - 1] = entries[index];
		return reordered;
	}
}
