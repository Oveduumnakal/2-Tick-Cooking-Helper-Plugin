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
import java.util.Set;

/** Decides which warnings apply. */
final class MistakeChecker
{
	/** Ticks left on the pile at which the despawn warning starts: 30 seconds. */
	static final int DESPAWN_WARNING_TICKS = 50;

	private MistakeChecker()
	{
	}

	/**
	 * The warnings that apply now.
	 *
	 * @param loopStarted whether a food has been cooked since the bank was last open
	 * @param raw         raw food of the current kind carried
	 * @param rawKinds    different raw foods carried
	 * @param nearHeat    whether a heat source is close enough to cook at
	 * @param pile        the chosen pile, or {@code null}
	 * @return the warnings, possibly empty
	 */
	static Set<Warning> check(boolean loopStarted, int raw, int rawKinds, boolean nearHeat, Pile pile)
	{
		Set<Warning> warnings = EnumSet.noneOf(Warning.class);
		if (loopStarted && raw >= 2 && pile != null)
			warnings.add(Warning.TWO_RAW);

		if (nearHeat && rawKinds >= 2)
			warnings.add(Warning.SECOND_FOOD);

		if (pile != null && pile.getDespawnTicks() <= DESPAWN_WARNING_TICKS)
			warnings.add(Warning.DESPAWNING);

		return warnings;
	}
}
