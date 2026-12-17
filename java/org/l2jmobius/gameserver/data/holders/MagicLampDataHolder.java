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

import org.l2jmobius.gameserver.data.enums.LampType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class acts as a data container for {@code MagicLamp} information.<br>
 * It stores various attributes and properties related to different types of magic lamps.
 * @author L2CCCP, Serenitty
 */
public class MagicLampDataHolder
{
	private final LampType _type;
	private final long _exp;
	private final long _sp;
	private final double _chance;
	private final int _fromLevel;
	private final int _toLevel;
	
	/**
	 * Creates a new {@code MagicLampDataHolder} instance.<br>
	 * This constructor initializes the lamp data using values from a {@code StatSet}.
	 * @param params The {@code StatSet} containing the configuration values.
	 */
	public MagicLampDataHolder(StatSet params)
	{
		_type = params.getEnum("type", LampType.class);
		_exp = params.getLong("exp");
		_sp = params.getLong("sp");
		_chance = params.getDouble("chance");
		_fromLevel = params.getInt("minLevel");
		_toLevel = params.getInt("maxLevel");
	}
	
	/**
	 * Retrieves the type of the magic lamp.<br>
	 * This method returns the {@code LampType} associated with this holder.
	 * @return the {@code LampType} of the lamp.
	 */
	public LampType getType()
	{
		return _type;
	}
	
	/**
	 * Retrieves the experience points for the magic lamp.<br>
	 * This value is stored as a {@code long}.
	 * @return The current experience amount.
	 */
	public long getExp()
	{
		return _exp;
	}
	
	/**
	 * Retrieves the current SP value.<br>
	 * This value represents the soul points associated with the lamp.
	 * @return The amount of SP as a {@code long}.
	 */
	public long getSp()
	{
		return _sp;
	}
	
	/**
	 * Retrieves the success chance for this lamp.<br>
	 * The value is returned as a {@code double}.
	 * @return the current chance value.
	 */
	public double getChance()
	{
		return _chance;
	}
	
	/**
	 * Retrieves the starting level for this magic lamp.<br>
	 * This value represents the minimum level required to use the item.
	 * @return The starting level as an {@code int}.
	 */
	public int getFromLevel()
	{
		return _fromLevel;
	}
	
	/**
	 * Retrieves the maximum level for this magic lamp.<br>
	 * This value represents the upper limit of the level range.
	 * @return The {@code int} value representing the to-level.
	 */
	public int getToLevel()
	{
		return _toLevel;
	}
}
