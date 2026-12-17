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

import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class acts as a data holder for enchantment experience values.<br>
 * It stores the progress required to level up enchantments on items.
 * @author Serenitty
 */
public class EnchantItemExpHolder
{
	private final int _id;
	private final int _exp;
	private final int _starLevel;
	
	/**
	 * Creates a new {@code EnchantItemExpHolder} instance.<br>
	 * This constructor initializes the holder using values from a {@code StatSet}.<br>
	 * It sets default values if specific keys are missing.
	 * @param set The {@code StatSet} containing the item data.
	 */
	public EnchantItemExpHolder(StatSet set)
	{
		_id = set.getInt("id", 1);
		_exp = set.getInt("exp", 1);
		_starLevel = set.getInt("starLevel", 1);
	}
	
	/**
	 * Retrieves the current star level of the enchantment.<br>
	 * This value represents the progression tier of the item.
	 * @return The integer value of the {@code _starLevel}.
	 */
	public int getStarLevel()
	{
		return _starLevel;
	}
	
	/**
	 * Retrieves the unique identifier for this enchantment item.<br>
	 * This value is used to identify the specific record in the database.
	 * @return The {@code int} ID of the enchantment item.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the experience value of the enchantment.<br>
	 * This method returns the current {@code exp} stored in this holder.
	 * @return The experience value as an {@code int}.
	 */
	public int getExp()
	{
		return _exp;
	}
}
