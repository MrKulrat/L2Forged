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
package org.l2jmobius.gameserver.data.holders;

/**
 * This class holds the data for rewards obtained from random crafting.<br>
 * It serves as a container to store and manage reward information within the {@code RandomCraftRewardDataHolder} object.
 * @author Mode
 */
public class RandomCraftRewardDataHolder
{
	private final int _itemId;
	private final long _count;
	private final double _chance;
	private final boolean _announce;
	
	/**
	 * Creates a new {@code RandomCraftRewardDataHolder} object.<br>
	 * This constructor initializes the reward data for a random crafting event.
	 * @param itemId The unique identifier for the item to be rewarded.
	 * @param count The amount of the item to give to the player.
	 * @param chance The probability of this specific reward being selected.
	 * @param announce Whether to broadcast the reward to other players.
	 */
	public RandomCraftRewardDataHolder(int itemId, long count, double chance, boolean announce)
	{
		_itemId = itemId;
		_count = count;
		_chance = chance;
		_announce = announce;
	}
	
	/**
	 * Retrieves the unique identifier for the item.<br>
	 * This value corresponds to the {@code itemId} field.
	 * @return The integer ID of the item.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Retrieves the total quantity of the item.<br>
	 * This value represents how many items are awarded.
	 * @return The number of items as a {@code long}.
	 */
	public long getCount()
	{
		return _count;
	}
	
	/**
	 * Retrieves the probability of this reward being granted.<br>
	 * The value represents a percentage chance.
	 * @return The {@code double} value representing the chance.
	 */
	public double getChance()
	{
		return _chance;
	}
	
	/**
	 * Checks if the reward should be announced to other players.<br>
	 * Returns {@code true} if an announcement is enabled.<br>
	 * Returns {@code false} if no announcement should occur.
	 * @return The announcement status as a {@code boolean}.
	 */
	public boolean isAnnounce()
	{
		return _announce;
	}
}
