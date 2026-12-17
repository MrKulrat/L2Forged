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
package org.l2jmobius.gameserver.entity.itemcontainer;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemLocation;

/**
 * Represents a container that imposes specific penalties on its contents.<br>
 * This class is used to manage items that are restricted or affected by special rules.<br>
 * It extends {@code ItemContainer} to provide specialized behavior for penalized items.
 */
public class ItemPenalty extends ItemContainer
{
	private final Player _player;
	
	/**
	 * Creates a new {@code ItemPenalty} instance for a specific player.<br>
	 * This constructor initializes the owner and restores the container state.
	 * @param player The {@code Player} who owns this penalty container.
	 */
	public ItemPenalty(Player player)
	{
		_player = player;
		restore();
	}
	
	/**
	 * Retrieves the {@code Player} who owns this penalty.<br>
	 * This method returns the owner associated with the {@code ItemPenalty}.
	 * @return the {@code Player} object that owns this container.
	 */
	@Override
	public Player getOwner()
	{
		return _player;
	}
	
	/**
	 * Returns the default location for this penalty.<br>
	 * This method identifies where the item is stored by default.
	 * @return the {@code ItemLocation} representing a penalty.
	 */
	@Override
	protected ItemLocation getBaseLocation()
	{
		return ItemLocation.PENALTY;
	}
}
