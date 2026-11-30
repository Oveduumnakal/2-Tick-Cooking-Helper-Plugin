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

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;

import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.TileObject;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/** Highlights the pile, the range or fire, or the bank, whichever comes next. */
class SceneHighlightOverlay extends Overlay
{
	private final Client client;
	private final TwoTickCookingConfig config;
	private final CookSession session;
	private final SceneTracker tracker;

	@Inject
	SceneHighlightOverlay(Client client, TwoTickCookingConfig config, CookSession session, SceneTracker tracker)
	{
		this.client = client;
		this.config = config;
		this.session = session;
		this.tracker = tracker;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		double strength = HighlightStyle.strength(config.glow());
		CookState state = session.getState();
		if (state == CookState.TAKE)
			drawPile(graphics, strength);
		else if (state == CookState.COOK && session.getHeat() != null)
			HighlightStyle.draw(graphics, outline(session.getHeat().getObject()), config.heatColor(), strength);
		else if (state == CookState.BANK && config.bankGuidance())
			drawBank(graphics, strength);

		return null;
	}

	/** Highlights the tile the pile lies on. */
	private void drawPile(Graphics2D graphics, double strength)
	{
		Pile pile = session.getPile();
		if (pile == null)
			return;

		WorldPoint at = new WorldPoint(pile.getX(), pile.getY(), pile.getPlane());
		LocalPoint local = LocalPoint.fromWorld(client.getTopLevelWorldView(), at);
		if (local != null)
			HighlightStyle.draw(graphics, Perspective.getCanvasTilePoly(client, local), config.foodColor(), strength);
	}

	/** Highlights the closest booth, chest or banker that has a range or fire nearby. */
	private void drawBank(Graphics2D graphics, double strength)
	{
		WorldPoint player = client.getLocalPlayer().getWorldLocation();
		Area here = SceneTracker.areaOf(player);
		List<Target> targets = new ArrayList<>();
		for (TileObject object : tracker.bankObjects())
			targets.add(new Target(SceneTracker.areaOf(object), outline(object)));

		for (NPC npc : tracker.bankers())
			targets.add(new Target(SceneTracker.areaOf(npc.getWorldLocation()), npc.getConvexHull()));

		Target best = null;
		for (Target target : targets)
		{
			boolean usable = target.shape != null
				&& SceneTracker.distance(session.getHeats(), target.area) <= TwoTickCookingIds.BANK_REACH;
			if (usable && (best == null || target.area.distance(here) < best.area.distance(here)))
				best = target;
		}

		if (best != null)
			HighlightStyle.draw(graphics, best.shape, config.bankColor(), strength);
	}

	/** An object's clickbox. */
	private static Shape outline(TileObject object)
	{
		return object.getClickbox();
	}

	/** A bank that could be highlighted. */
	private static final class Target
	{
		private final Area area;
		private final Shape shape;

		private Target(Area area, Shape shape)
		{
			this.area = area;
			this.shape = shape;
		}
	}
}
