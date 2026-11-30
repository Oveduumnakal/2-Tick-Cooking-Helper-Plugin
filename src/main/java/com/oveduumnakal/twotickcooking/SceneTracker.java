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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;

import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.ObjectComposition;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.TileObject;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;

/** Keeps the heat sources, banks and raw food on the ground that are in the scene. */
@Singleton
class SceneTracker
{
	private final Client client;
	private final Set<TileObject> objects = new HashSet<>();
	private final Map<TileItem, WorldPoint> items = new HashMap<>();

	@Inject
	SceneTracker(Client client)
	{
		this.client = client;
	}

	/** Keeps an object that is, or can turn into, a heat source or bank. */
	void add(TileObject object)
	{
		if (object == null)
			return;

		ObjectComposition base = client.getObjectDefinition(object.getId());
		if (base.getImpostorIds() != null || TwoTickCookingIds.isHeat(base.getActions())
			|| TwoTickCookingIds.isBank(base.getName(), base.getActions()))
			objects.add(object);
	}

	void remove(TileObject object)
	{
		objects.remove(object);
	}

	/** Keeps a ground item that is a supported raw food. */
	void add(Tile tile, TileItem item)
	{
		if (CookableFood.fromRaw(item.getId()) != null)
			items.put(item, tile.getWorldLocation());
	}

	void remove(TileItem item)
	{
		items.remove(item);
	}

	void clear()
	{
		objects.clear();
		items.clear();
	}

	/** Reads the loaded scene, for a plugin turned on after everything spawned. */
	void scan()
	{
		clear();
		Scene scene = client.getTopLevelWorldView().getScene();
		for (Tile[][] plane : scene.getTiles())
		{
			for (Tile[] column : plane)
			{
				for (Tile tile : column)
					scan(tile);
			}
		}
	}

	/** Reads one tile. */
	private void scan(Tile tile)
	{
		if (tile == null)
			return;

		for (GameObject object : tile.getGameObjects())
			add(object);

		add(tile.getWallObject());
		add(tile.getDecorativeObject());
		add(tile.getGroundObject());
		if (tile.getGroundItems() == null)
			return;

		for (TileItem item : tile.getGroundItems())
			add(tile, item);
	}

	/** The object's definition as it looks now, or {@code null} when it is currently hidden. */
	private ObjectComposition definition(TileObject object)
	{
		ObjectComposition base = client.getObjectDefinition(object.getId());
		return base.getImpostorIds() == null ? base : base.getImpostor();
	}

	List<HeatSource> heatSources()
	{
		List<HeatSource> found = new ArrayList<>();
		for (TileObject object : objects)
		{
			ObjectComposition definition = definition(object);
			if (definition != null && TwoTickCookingIds.isHeat(definition.getActions()))
				found.add(new HeatSource(object, areaOf(object)));
		}

		return found;
	}

	List<TileObject> bankObjects()
	{
		List<TileObject> found = new ArrayList<>();
		for (TileObject object : objects)
		{
			ObjectComposition definition = definition(object);
			if (definition != null && TwoTickCookingIds.isBank(definition.getName(), definition.getActions()))
				found.add(object);
		}

		return found;
	}

	List<NPC> bankers()
	{
		List<NPC> found = new ArrayList<>();
		for (NPC npc : client.getTopLevelWorldView().npcs())
		{
			NPCComposition definition = npc.getTransformedComposition();
			if (definition != null && TwoTickCookingIds.isBank(definition.getName(), definition.getActions()))
				found.add(npc);
		}

		return found;
	}

	/**
	 * The player's raw food on the ground, one entry per tile and food.
	 *
	 * @param heats  the heat sources now
	 * @param player the player's tile
	 * @return the piles
	 */
	List<Pile> piles(List<HeatSource> heats, WorldPoint player)
	{
		Map<String, Pile> piles = new LinkedHashMap<>();
		for (Map.Entry<TileItem, WorldPoint> entry : items.entrySet())
		{
			TileItem item = entry.getKey();
			WorldPoint at = entry.getValue();
			boolean mine = item.getOwnership() == TileItem.OWNERSHIP_SELF
				|| item.getOwnership() == TileItem.OWNERSHIP_GROUP;
			if (!mine || at.getPlane() != player.getPlane())
				continue;

			CookableFood food = CookableFood.fromRaw(item.getId());
			Area tile = areaOf(at);
			int despawn = item.getDespawnTime() - client.getTickCount();
			Pile pile = new Pile(at.getX(), at.getY(), at.getPlane(), food, 1, distance(heats, tile),
				tile.distance(areaOf(player)), despawn);
			piles.merge(at + " " + food, pile, SceneTracker::combine);
		}

		return new ArrayList<>(piles.values());
	}

	/** Two lots of the same food on the same tile. */
	private static Pile combine(Pile first, Pile second)
	{
		return new Pile(first.getX(), first.getY(), first.getPlane(), first.getFood(),
			first.getCount() + second.getCount(), first.getHeatDistance(), first.getPlayerDistance(),
			Math.min(first.getDespawnTicks(), second.getDespawnTicks()));
	}

	/**
	 * Tiles to the closest heat source.
	 *
	 * @param heats the heat sources
	 * @param from  where to measure from
	 * @return the distance, or {@link Integer#MAX_VALUE} when there is none
	 */
	static int distance(List<HeatSource> heats, Area from)
	{
		return heats.stream()
			.mapToInt(heat -> heat.getArea().distance(from))
			.min()
			.orElse(Integer.MAX_VALUE);
	}

	/** The one-tile area of a world point. */
	static Area areaOf(WorldPoint point)
	{
		return Area.tile(point.getX(), point.getY(), point.getPlane());
	}

	/** The tiles an object covers. */
	static Area areaOf(TileObject object)
	{
		if (!(object instanceof GameObject))
			return areaOf(object.getWorldLocation());

		GameObject game = (GameObject) object;
		WorldView view = game.getWorldView();
		return new Area(view.getBaseX() + game.getSceneMinLocation().getX(),
			view.getBaseY() + game.getSceneMinLocation().getY(),
			view.getBaseX() + game.getSceneMaxLocation().getX(),
			view.getBaseY() + game.getSceneMaxLocation().getY(),
			game.getPlane());
	}
}
