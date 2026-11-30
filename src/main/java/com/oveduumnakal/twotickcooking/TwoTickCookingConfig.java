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

import java.awt.Color;

import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

/** Settings for the 2-Tick Cooking Helper. */
@ConfigGroup(TwoTickCookingConfig.GROUP)
public interface TwoTickCookingConfig extends Config
{
	/** Config group under which the settings are stored. */
	String GROUP = "twotickcooking";

	@ConfigItem(
		keyName = "glow",
		name = "Pulsing highlights",
		description = "Highlights glow in and out instead of staying steady.",
		position = 0
	)
	default boolean glow()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "foodColor",
		name = "Food",
		description = "Color of the food to withdraw, drop or take.",
		position = 1
	)
	default Color foodColor()
	{
		return new Color(46, 219, 90, 230);
	}

	@Alpha
	@ConfigItem(
		keyName = "heatColor",
		name = "Range or fire",
		description = "Color of the range or fire to cook on.",
		position = 2
	)
	default Color heatColor()
	{
		return new Color(0, 220, 255, 230);
	}

	@Alpha
	@ConfigItem(
		keyName = "bankColor",
		name = "Bank",
		description = "Color of the bank to go back to.",
		position = 3
	)
	default Color bankColor()
	{
		return new Color(255, 200, 0, 230);
	}

	@ConfigItem(
		keyName = "swapTake",
		name = "Take on top",
		description = "While the food on the floor is highlighted, moves Take for it to the top of the menu.",
		position = 4
	)
	default boolean swapTake()
	{
		return true;
	}

	@ConfigItem(
		keyName = "warnings",
		name = "Mistake warnings",
		description = "Warns about holding too much raw food and about the pile despawning.",
		position = 5
	)
	default boolean warnings()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bankGuidance",
		name = "Bank highlights",
		description = "Highlights the bank when the pile is gone, and your last food inside a bank near a range.",
		position = 6
	)
	default boolean bankGuidance()
	{
		return true;
	}
}
