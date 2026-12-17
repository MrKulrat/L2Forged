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

import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;

/**
 * This class handles the calculation of fees associated with dyeing items.<br>
 * It determines the cost required to apply a dye based on specific item properties.
 * @author Serenitty
 */
public class DyePotentialFee
{
	private final int _step;
	private final List<ItemHolder> _items;
	private final int _dailyCount;
	private final Map<Integer, Double> _enchantExp;
	private final long _adenaFee;
	
	/**
	 * Creates a new {@code DyePotentialFee} object.<br>
	 * This constructor initializes the fee settings for dyeing items.
	 * @param step The current progression step.
	 * @param items A list of {@code ItemHolder} objects involved in the process.
	 * @param adenaFee The cost in adena required for this action.
	 * @param dailyCount The maximum number of times this can be performed per day.
	 * @param enchantExp A map linking enchantment levels to their respective experience values.
	 */
	public DyePotentialFee(int step, List<ItemHolder> items, long adenaFee, int dailyCount, Map<Integer, Double> enchantExp)
	{
		_step = step;
		_items = items;
		_adenaFee = adenaFee;
		_dailyCount = dailyCount;
		_enchantExp = enchantExp;
	}
	
	/**
	 * Retrieves the current step value.<br>
	 * This represents a specific stage in the process.
	 * @return the {@code int} value of the step.
	 */
	public int getStep()
	{
		return _step;
	}
	
	/**
	 * Retrieves the list of items associated with this fee.
	 * @return a {@code List} of {@code ItemHolder} objects.
	 */
	public List<ItemHolder> getItems()
	{
		return _items;
	}
	
	/**
	 * Retrieves the cost in adena for this dye potential.<br>
	 * This value is used to calculate the total fee required.
	 * @return The amount of adena required as a {@code long}.
	 */
	public long getAdenaFee()
	{
		return _adenaFee;
	}
	
	/**
	 * Retrieves the maximum number of daily attempts allowed.<br>
	 * This value is stored in the {@code _dailyCount} field.
	 * @return The total count for the day as an {@code int}.
	 */
	public int getDailyCount()
	{
		return _dailyCount;
	}
	
	/**
	 * Retrieves the enchantment experience values.<br>
	 * This map links an integer key to a {@code Double} value.
	 * @return A {@code Map<Integer, Double>} containing the experience data.
	 */
	public Map<Integer, Double> getEnchantExp()
	{
		return _enchantExp;
	}
}
