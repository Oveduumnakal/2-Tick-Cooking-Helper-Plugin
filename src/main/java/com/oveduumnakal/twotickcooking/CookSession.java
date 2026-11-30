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

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;

import lombok.extern.slf4j.Slf4j;

import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.MenuAction;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.config.ConfigManager;

/**
 * Reads the client into the cooking logic and holds what the overlays draw. Used only on the client thread.
 */
@Slf4j
@Singleton
class CookSession
{
	private static final String LAST_FOOD = "lastFood";
	private static final int INVENTORY_SIZE = 28;

	private final Client client;
	private final ConfigManager configManager;
	private final SceneTracker tracker;
	private final CookCycle cycle;
	private final PileSelector selector;

	private Map<CookableFood, Integer> raw = new EnumMap<>(CookableFood.class);
	private int results;
	private int freeSlots = INVENTORY_SIZE;
	private boolean inventoryKnown;
	private boolean wasBankOpen;
	private WorldPoint lastPosition;
	private CookInputs inputs = new CookInputs();
	private CookState state = CookState.OFF;
	private CookableFood food;
	private Pile pile;
	private HeatSource heat;
	private List<HeatSource> heats = Collections.emptyList();
	private Set<Warning> warnings = Collections.emptySet();

	@Inject
	CookSession(Client client, ConfigManager configManager, SceneTracker tracker, CookCycle cycle,
		PileSelector selector)
	{
		this.client = client;
		this.configManager = configManager;
		this.tracker = tracker;
		this.cycle = cycle;
		this.selector = selector;
	}

	/** Counts the inventory and notices food that was taken or cooked since the last count. */
	void onInventory(ItemContainer container)
	{
		if (container == null)
			return;

		Map<CookableFood, Integer> now = new EnumMap<>(CookableFood.class);
		int nowResults = 0;
		int used = 0;
		for (Item item : container.getItems())
		{
			if (item.getId() < 0)
				continue;

			used++;
			CookableFood rawFood = CookableFood.fromRaw(item.getId());
			if (rawFood != null)
				now.merge(rawFood, 1, Integer::sum);
			else if (CookableFood.isResult(item.getId()))
				nowResults++;
		}

		if (inventoryKnown && !isBankOpen())
			noticeChanges(now, nowResults);

		raw = now;
		results = nowResults;
		freeSlots = INVENTORY_SIZE - used;
		inventoryKnown = true;
	}

	/** Tells the cycle about food that arrived or was cooked. A cook and a take can land on one tick. */
	private void noticeChanges(Map<CookableFood, Integer> now, int nowResults)
	{
		int before = total(raw);
		boolean cooked = nowResults > results && before > 0;
		int arrived = total(now) - before + (cooked ? 1 : 0);
		if (arrived > 0)
			cycle.taken();

		if (!cooked)
			return;

		cycle.cooked();
		raw.keySet()
			.stream()
			.filter(kind -> now.getOrDefault(kind, 0) < raw.get(kind))
			.findFirst()
			.ifPresent(this::remember);
	}

	/** Raw food of every kind. */
	private static int total(Map<CookableFood, Integer> counts)
	{
		return counts.values()
			.stream()
			.mapToInt(Integer::intValue)
			.sum();
	}

	/** Saves the last food cooked, for the bank highlight. */
	private void remember(CookableFood cooked)
	{
		configManager.setRSProfileConfiguration(TwoTickCookingConfig.GROUP, LAST_FOOD, cooked.name());
	}

	/** The last food cooked on this account, or {@code null}. */
	private CookableFood remembered()
	{
		String name = configManager.getRSProfileConfiguration(TwoTickCookingConfig.GROUP, LAST_FOOD);
		for (CookableFood kind : CookableFood.values())
		{
			if (kind.name().equals(name))
				return kind;
		}

		return null;
	}

	boolean isBankOpen()
	{
		Widget bank = client.getWidget(InterfaceID.Bankmain.ITEMS);
		return bank != null && !bank.isHidden();
	}

	/** Re-reads the scene and decides what to show. */
	void tick()
	{
		Player player = client.getLocalPlayer();
		if (player == null)
			return;

		WorldPoint position = player.getWorldLocation();
		boolean moved = !position.equals(lastPosition);
		lastPosition = position;

		boolean bankOpen = isBankOpen();
		if (bankOpen && !wasBankOpen)
			cycle.bankOpened();

		wasBankOpen = bankOpen;

		heats = tracker.heatSources();
		CookableFood carried = carried();
		pile = selector.select(tracker.piles(heats, position), carried);
		CookableFood remembered = remembered();
		food = carried != null ? carried : pile != null ? pile.getFood() : remembered;

		Area here = SceneTracker.areaOf(position);
		int heatDistance = SceneTracker.distance(heats, here);
		CookInputs now = new CookInputs();
		now.raw = food == null ? 0 : raw.getOrDefault(food, 0);
		now.results = results;
		now.freeSlots = freeSlots;
		now.pile = pile == null ? 0 : pile.getCount();
		now.nearHeat = heatDistance <= TwoTickCookingIds.COOK_REACH;
		now.adjacentHeat = heatDistance <= 1;
		now.bankOpen = bankOpen;
		now.bankNearHeat = heatDistance <= TwoTickCookingIds.BANK_REACH;
		now.foodKnown = remembered != null;
		inputs = now;

		cycle.tick(moved, now);
		heat = nearestHeat(pile == null ? here : Area.tile(pile.getX(), pile.getY(), pile.getPlane()));
		warnings = MistakeChecker.check(cycle.isLoopStarted(), now.raw, raw.size(), now.nearHeat, pile);
		update(cycle.state(now));
	}

	/** The raw food being cooked from the inventory: the current one if still carried, else the most numerous. */
	private CookableFood carried()
	{
		if (food != null && raw.containsKey(food))
			return food;

		return raw.entrySet()
			.stream()
			.max(Map.Entry.comparingByValue())
			.map(Map.Entry::getKey)
			.orElse(null);
	}

	/** The heat source closest to a spot, or {@code null}. */
	private HeatSource nearestHeat(Area spot)
	{
		HeatSource best = null;
		for (HeatSource candidate : heats)
		{
			if (best == null || candidate.getArea().distance(spot) < best.getArea().distance(spot))
				best = candidate;
		}

		return best;
	}

	/** Moves the highlight on, or drops a prediction, as the player clicks. */
	void onClick(MenuOptionClicked event)
	{
		MenuAction action = event.getMenuAction();
		if (isPileClick(event, action))
			cycle.click(CookClick.TAKE, state);
		else if (isHeatClick(event, action))
			cycle.click(CookClick.COOK, state);
		else if (isWorldClick(action))
			cycle.cancel();
		else
			return;

		log.debug("Click: {} {} id={} state={}", event.getMenuOption(), action, event.getId(), state);
		update(cycle.state(inputs));
	}

	/** Whether the click picks up from the chosen pile. */
	private boolean isPileClick(MenuOptionClicked event, MenuAction action)
	{
		return action.name().startsWith("GROUND_ITEM_")
			&& TwoTickCookingIds.TAKE.equals(event.getMenuOption())
			&& isPileEntry(event.getId(), event.getParam0(), event.getParam1());
	}

	/**
	 * Whether a ground item menu entry points at the chosen pile.
	 *
	 * @param itemId the entry's item id
	 * @param sceneX the entry's scene x
	 * @param sceneY the entry's scene y
	 * @return true when the item and tile match
	 */
	boolean isPileEntry(int itemId, int sceneX, int sceneY)
	{
		return pile != null && itemId == pile.getFood().getRawId()
			&& client.getTopLevelWorldView().getBaseX() + sceneX == pile.getX()
			&& client.getTopLevelWorldView().getBaseY() + sceneY == pile.getY();
	}

	/** Whether the click cooks at a heat source, by its Cook option or by using food on it. */
	private boolean isHeatClick(MenuOptionClicked event, MenuAction action)
	{
		boolean used = action == MenuAction.WIDGET_TARGET_ON_GAME_OBJECT;
		boolean option = action.name().startsWith("GAME_OBJECT_")
			&& TwoTickCookingIds.COOK.equals(event.getMenuOption());
		if (!used && !option)
			return false;

		int x = client.getTopLevelWorldView().getBaseX() + event.getParam0();
		int y = client.getTopLevelWorldView().getBaseY() + event.getParam1();
		return heats.stream()
			.anyMatch(source -> source.getObject().getId() == event.getId() && source.getArea().contains(x, y));
	}

	/** Whether a click sends the player to something in the world. */
	private static boolean isWorldClick(MenuAction action)
	{
		String name = action.name();
		return action == MenuAction.WALK || name.startsWith("GAME_OBJECT_") || name.startsWith("GROUND_ITEM_")
			|| name.startsWith("NPC_") || name.startsWith("PLAYER_") || name.startsWith("WIDGET_TARGET_ON_");
	}

	/** Stores the state to show, logging changes for in-game checks. */
	private void update(CookState next)
	{
		if (next != state)
			log.debug("State {} -> {}: food={} pile={} heats={} inputsRaw={}", state, next, food, pile,
				heats.size(), inputs.raw);

		state = next;
	}

	/** Forgets the session, as on logout or a world hop. */
	void reset()
	{
		cycle.reset();
		selector.reset();
		inventoryKnown = false;
		raw = new EnumMap<>(CookableFood.class);
		results = 0;
		freeSlots = INVENTORY_SIZE;
		wasBankOpen = false;
		lastPosition = null;
		inputs = new CookInputs();
		state = CookState.OFF;
		food = null;
		pile = null;
		heat = null;
		heats = Collections.emptyList();
		warnings = Collections.emptySet();
	}

	/** Reads the inventory, for a plugin turned on while logged in. */
	void readInventory()
	{
		onInventory(client.getItemContainer(InventoryID.INV));
	}

	CookState getState()
	{
		return state;
	}

	CookableFood getFood()
	{
		return food;
	}

	Pile getPile()
	{
		return pile;
	}

	HeatSource getHeat()
	{
		return heat;
	}

	List<HeatSource> getHeats()
	{
		return heats;
	}

	Set<Warning> getWarnings()
	{
		return warnings;
	}
}
