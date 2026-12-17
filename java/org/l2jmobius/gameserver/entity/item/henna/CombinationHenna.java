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

import java.util.EnumMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.item.combination.CombinationItemType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents a special type of henna item used in the combination system.<br>
 * This class handles the specific logic for items that can be combined to produce unique effects.
 * @author Index
 */
public class CombinationHenna
{
	private final int _henna;
	private final int _itemOne;
	private final long _countOne;
	private final int _itemTwo;
	private final long _countTwo;
	private final long _commission;
	private final float _chance;
	private final Map<CombinationItemType, CombinationHennaReward> _rewards = new EnumMap<>(CombinationItemType.class);
	
	/**
	 * Creates a new {@code CombinationHenna} instance.<br>
	 * This constructor initializes the henna data from a {@code StatSet}.<br>
	 * It extracts values for items, counts, commission, and chance.
	 * @param set The {@code StatSet} containing all required configuration values.
	 */
	public CombinationHenna(StatSet set)
	{
		_henna = set.getInt("dyeId");
		_itemOne = set.getInt("itemOne", -1);
		_countOne = set.getLong("countOne", 1);
		_itemTwo = set.getInt("itemTwo", -1);
		_countTwo = set.getLong("countTwo", 1);
		_commission = set.getLong("commission", 0);
		_chance = set.getFloat("chance", 33);
	}
	
	/**
	 * Retrieves the henna value associated with this combination.<br>
	 * This method returns the internal {@code int} value stored in the object.
	 * @return The current henna value.
	 */
	public int getHenna()
	{
		return _henna;
	}
	
	/**
	 * Retrieves the ID of the first required item.<br>
	 * This value is used to identify which item must be provided for a combination.
	 * @return The {@code int} identifier for the first item.
	 */
	public int getItemOne()
	{
		return _itemOne;
	}
	
	/**
	 * Retrieves the required quantity for the first item.<br>
	 * This value is used during the combination process.
	 * @return The count of {@code itemOne}.
	 */
	public long getCountOne()
	{
		return _countOne;
	}
	
	/**
	 * Retrieves the ID of the second required item.<br>
	 * This value is used to identify which item must be provided for a combination.
	 * @return The {@code int} identifier for the second item.
	 */
	public int getItemTwo()
	{
		return _itemTwo;
	}
	
	/**
	 * Retrieves the required quantity for the second item.<br>
	 * This value is used during the combination process.
	 * @return The count of the second item as a {@code long}.
	 */
	public long getCountTwo()
	{
		return _countTwo;
	}
	
	/**
	 * Returns the commission cost for this combination.<br>
	 * The value is stored as a {@code long}.
	 * @return The commission amount.
	 */
	public long getCommission()
	{
		return _commission;
	}
	
	/**
	 * Retrieves the success probability for this combination.<br>
	 * The value is represented as a {@code float}.
	 * @return The chance of success.
	 */
	public float getChance()
	{
		return _chance;
	}
	
	/**
	 * Adds a new reward to the henna combination.<br>
	 * This method maps the {@code CombinationHennaReward} to its specific type.
	 * @param item The {@code CombinationHennaReward} object to be added.
	 */
	public void addReward(CombinationHennaReward item)
	{
		_rewards.put(item.getType(), item);
	}
	
	/**
	 * Retrieves the reward associated with a specific combination type.<br>
	 * This method looks up the {@code CombinationHennaReward} in the internal map.
	 * @param type The {@code CombinationItemType} to look up.
	 * @return The {@code CombinationHennaReward} for the given type, or {@code null} if not found.
	 */
	public CombinationHennaReward getReward(CombinationItemType type)
	{
		return _rewards.get(type);
	}
}
