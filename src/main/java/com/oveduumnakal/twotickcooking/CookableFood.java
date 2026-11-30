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

import net.runelite.api.gameval.ItemID;

/**
 * The raw foods that have a single cooking result, so one of them cooks with no menu. Foods with two results, such
 * as karambwan and raw meats that can become sinew, are left out on purpose.
 */
enum CookableFood
{
	SHRIMPS(ItemID.RAW_SHRIMP, ItemID.SHRIMP),
	ANCHOVIES(ItemID.RAW_ANCHOVIES, ItemID.ANCHOVIES),
	SARDINE(ItemID.RAW_SARDINE, ItemID.SARDINE),
	HERRING(ItemID.RAW_HERRING, ItemID.HERRING),
	MACKEREL(ItemID.RAW_MACKEREL, ItemID.MACKEREL),
	TROUT(ItemID.RAW_TROUT, ItemID.TROUT),
	COD(ItemID.RAW_COD, ItemID.COD),
	PIKE(ItemID.RAW_PIKE, ItemID.PIKE),
	SALMON(ItemID.RAW_SALMON, ItemID.SALMON),
	TUNA(ItemID.RAW_TUNA, ItemID.TUNA),
	LOBSTER(ItemID.RAW_LOBSTER, ItemID.LOBSTER),
	BASS(ItemID.RAW_BASS, ItemID.BASS),
	SWORDFISH(ItemID.RAW_SWORDFISH, ItemID.SWORDFISH),
	MONKFISH(ItemID.RAW_MONKFISH, ItemID.MONKFISH),
	SHARK(ItemID.RAW_SHARK, ItemID.SHARK),
	SEA_TURTLE(ItemID.RAW_SEATURTLE, ItemID.SEATURTLE),
	MANTA_RAY(ItemID.RAW_MANTARAY, ItemID.MANTARAY),
	ANGLERFISH(ItemID.RAW_ANGLERFISH, ItemID.ANGLERFISH),
	DARK_CRAB(ItemID.RAW_DARK_CRAB, ItemID.DARK_CRAB),
	CHICKEN(ItemID.RAW_CHICKEN, ItemID.COOKED_CHICKEN);

	/** Every burnt result of the foods above; several fish share one burnt item. */
	private static final int[] BURNT = {
		ItemID.BURNTFISH1, ItemID.BURNTFISH2, ItemID.BURNTFISH3, ItemID.BURNTFISH4, ItemID.BURNTFISH5,
		ItemID.BURNT_SHRIMP, ItemID.BURNT_SWORDFISH, ItemID.BURNT_LOBSTER, ItemID.BURNT_SHARK,
		ItemID.BURNT_MANTARAY, ItemID.BURNT_SEATURTLE, ItemID.BURNT_CHICKEN, ItemID.BURNT_MONKFISH,
		ItemID.BURNT_DARK_CRAB, ItemID.BURNT_ANGLERFISH
	};

	private final int rawId;
	private final int cookedId;

	CookableFood(int rawId, int cookedId)
	{
		this.rawId = rawId;
		this.cookedId = cookedId;
	}

	int getRawId()
	{
		return rawId;
	}

	/**
	 * The food whose raw form is the item.
	 *
	 * @param itemId an item id
	 * @return the food, or {@code null} when the item is not a supported raw food
	 */
	static CookableFood fromRaw(int itemId)
	{
		for (CookableFood food : values())
		{
			if (food.rawId == itemId)
				return food;
		}

		return null;
	}

	/**
	 * Whether an item is what cooking one of the supported foods leaves behind.
	 *
	 * @param itemId an item id
	 * @return true for a cooked or burnt result
	 */
	static boolean isResult(int itemId)
	{
		for (CookableFood food : values())
		{
			if (food.cookedId == itemId)
				return true;
		}

		for (int burnt : BURNT)
		{
			if (burnt == itemId)
				return true;
		}

		return false;
	}
}
