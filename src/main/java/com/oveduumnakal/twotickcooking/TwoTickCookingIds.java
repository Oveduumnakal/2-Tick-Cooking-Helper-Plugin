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

/**
 * The menu strings and distances the plugin relies on. Heat sources and banks are recognised by their menu options
 * rather than by object id, so any range, or fire with a left-click Cook option, works.
 */
final class TwoTickCookingIds
{
	/** Option on a ground item. */
	static final String TAKE = "Take";
	/** Option on a range or permanent fire. */
	static final String COOK = "Cook";
	/** Tiles within which a heat source is close enough to cook at. */
	static final int COOK_REACH = 3;
	/** Tiles within which a bank counts as having a heat source. */
	static final int BANK_REACH = 20;

	private TwoTickCookingIds()
	{
	}

	/**
	 * Whether an object's menu options make it a heat source.
	 *
	 * @param actions the object's options, entries may be {@code null}
	 * @return true when it can be left-clicked to cook
	 */
	static boolean isHeat(String[] actions)
	{
		return actions != null && Arrays.asList(actions).contains(COOK);
	}

	/**
	 * Whether an object or NPC is somewhere to bank. Deposit boxes do not count, since food cannot be withdrawn.
	 *
	 * @param name    its name
	 * @param actions its options, entries may be {@code null}
	 * @return true for a booth, chest or banker
	 */
	static boolean isBank(String name, String[] actions)
	{
		if (name == null || actions == null || name.toLowerCase().contains("deposit"))
			return false;

		if (Arrays.asList(actions).contains("Bank") || Arrays.asList(actions).contains("Collect"))
			return true;

		return name.toLowerCase().contains("bank") && Arrays.asList(actions).contains("Use");
	}
}
