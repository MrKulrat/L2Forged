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
 * This class acts as a data container for {@code EnchantStar} information.<br>
 * It stores the specific statistics associated with an enchantment star.
 * @author Serenitty
 */
public class EnchantStarHolder
{
	private final int _level;
	private final int _expMax;
	private final int _expOnFail;
	private final long _feeAdena;
	
	/**
	 * Creates a new {@code EnchantStarHolder} instance.<br>
	 * This constructor initializes the holder using data from a {@code StatSet}.
	 * @param set The {@code StatSet} containing the required values.
	 */
	public EnchantStarHolder(StatSet set)
	{
		_level = set.getInt("level");
		_expMax = set.getInt("expMax");
		_expOnFail = set.getInt("expOnFail");
		_feeAdena = set.getLong("feeAdena");
	}
	
	/**
	 * Retrieves the current level of the enchantment star.<br>
	 * This value is stored within the {@code EnchantStarHolder}.
	 * @return The integer level of the enchantment star.
	 */
	public int getLevel()
	{
		return _level;
	}
	
	/**
	 * Returns the maximum experience required for this enchantment star.<br>
	 * This value is used to determine when a level up occurs.
	 * @return The maximum experience as an {@code int}.
	 */
	public int getExpMax()
	{
		return _expMax;
	}
	
	/**
	 * Returns the amount of experience lost when an enchantment fails.<br>
	 * This value is used to calculate penalties for failed attempts.
	 * @return The experience penalty as an {@code int}.
	 */
	public int getExpOnFail()
	{
		return _expOnFail;
	}
	
	/**
	 * Retrieves the cost of an enchantment star.<br>
	 * The value is returned in {@code adena}.
	 * @return the amount of {@code adena} required for the fee.
	 */
	public long getFeeAdena()
	{
		return _feeAdena;
	}
}
