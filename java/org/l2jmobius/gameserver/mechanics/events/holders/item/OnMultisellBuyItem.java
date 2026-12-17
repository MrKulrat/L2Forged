/*
 * Copyright (c) 2013 L2jMobius
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR
 * IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package org.l2jmobius.gameserver.mechanics.events.holders.item;

import java.util.List;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemChanceHolder;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;

/**
 * Handles the logic for purchasing items from a multisell NPC.<br>
 * This event is triggered when a {@code Player} interacts with a multisell vendor to buy an item.
 */
public class OnMultisellBuyItem implements IBaseEvent
{
	private final Player _player;
	private final long _multisellId;
	private final long _amount;
	private final List<ItemChanceHolder> _resourceItems;
	private final List<ItemChanceHolder> _boughtItems;
	
	/**
	 * Creates a new instance of the {@code OnMultisellBuyItem} event.<br>
	 * This event handles the logic for purchasing items from a multisell NPC.
	 * @param player The {@code Player} who is performing the purchase.
	 * @param multisellId The unique identifier for the multisell NPC.
	 * @param amount The quantity of items being purchased.
	 * @param resourceItems A list of {@code ItemChanceHolder} objects representing the required resources.
	 * @param boughtItems A list of {@code ItemChanceHolder} objects representing the items received from the purchase.
	 */
	public OnMultisellBuyItem(Player player, long multisellId, long amount, List<ItemChanceHolder> resourceItems, List<ItemChanceHolder> boughtItems)
	{
		_player = player;
		_multisellId = multisellId;
		_amount = amount;
		_resourceItems = resourceItems;
		_boughtItems = boughtItems;
	}
	
	/**
	 * Retrieves the {@code Player} associated with this event.<br>
	 * This method returns the player who triggered the action.
	 * @return the {@code Player} object.
	 */
	public Player getPlayer()
	{
		return _player;
	}
	
	/**
	 * Retrieves the unique identifier for the multisell.<br>
	 * This ID identifies which specific multisell configuration was used.
	 * @return The {@code long} value of the multisell ID.
	 */
	public long getMultisellId()
	{
		return _multisellId;
	}
	
	/**
	 * Retrieves the quantity of items involved in the multisell transaction.<br>
	 * This value represents the {@code amount} specified during the event.
	 * @return The total amount as a {@code long}.
	 */
	public long getAmount()
	{
		return _amount;
	}
	
	/**
	 * Retrieves the list of resource items associated with this event.<br>
	 * These are the items used to perform the multisell action.
	 * @return a {@code List} of {@code ItemChanceHolder} objects representing the resources.
	 */
	public List<ItemChanceHolder> getResourceItems()
	{
		return _resourceItems;
	}
	
	/**
	 * Retrieves the list of items purchased during a multisell event.
	 * @return A {@code List} containing all {@code ItemChanceHolder} objects that were bought.
	 */
	public List<ItemChanceHolder> getBoughtItems()
	{
		return _boughtItems;
	}
	
	/**
	 * Returns the type of this event.<br>
	 * This method identifies the specific {@code EventType} associated with this action.
	 * @return the {@code EventType} for this event.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_MULTISELL_BUY_ITEM;
	}
}
