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
package org.l2jmobius.gameserver.entity.item.henna;

import org.l2jmobius.gameserver.entity.item.combination.CombinationItemType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;

/**
 * This class represents the rewards granted when a {@code Henna} item is successfully combined.<br>
 * It extends {@code ItemHolder} to manage the items received from the combination process.
 * @author Index
 */
public class CombinationHennaReward extends ItemHolder
{
	private final int _hennaId;
	private final CombinationItemType _type;
	
	/**
	 * Creates a new {@code CombinationHennaReward} object.<br>
	 * This constructor initializes the reward with a specific ID and quantity.<br>
	 * It also sets the required {@code CombinationItemType}.
	 * @param id The unique identifier for the item.
	 * @param count The amount of items to be awarded.
	 * @param type The category of the combination item.
	 */
	public CombinationHennaReward(int id, int count, CombinationItemType type)
	{
		super(id, count);
		_hennaId = 0;
		_type = type;
	}
	
	/**
	 * Creates a new {@code CombinationHennaReward} object.<br>
	 * This constructor initializes the reward with specific henna and item data.
	 * @param hennaId The unique identifier for the henna.
	 * @param id The unique identifier for the item holder.
	 * @param count The quantity of the item.
	 * @param type The {@code CombinationItemType} associated with this reward.
	 */
	public CombinationHennaReward(int hennaId, int id, int count, CombinationItemType type)
	{
		super(id, count);
		_hennaId = hennaId;
		_type = type;
	}
	
	/**
	 * Retrieves the unique identifier for the henna.<br>
	 * This value is used to identify which specific henna type was rewarded.
	 * @return the {@code int} ID of the henna.
	 */
	public int getHennaId()
	{
		return _hennaId;
	}
	
	/**
	 * Retrieves the type of the combination item.<br>
	 * This method returns the {@code CombinationItemType} associated with this reward.
	 * @return the {@code CombinationItemType} of the reward.
	 */
	public CombinationItemType getType()
	{
		return _type;
	}
}
