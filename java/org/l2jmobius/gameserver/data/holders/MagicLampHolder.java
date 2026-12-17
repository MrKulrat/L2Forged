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

/**
 * This class acts as a data container for {@code MagicLamp} objects.<br>
 * It stores the necessary properties and state associated with a magic lamp in the game world.
 * @author L2CCCP
 */
public class MagicLampHolder
{
	private final MagicLampDataHolder _lamp;
	private int _count;
	private long _exp;
	private long _sp;
	
	/**
	 * Creates a new instance of {@code MagicLampHolder}.<br>
	 * This constructor initializes the holder with specific lamp data.
	 * @param lamp The {@code MagicLampDataHolder} containing the lamp information.
	 */
	public MagicLampHolder(MagicLampDataHolder lamp)
	{
		_lamp = lamp;
	}
	
	/**
	 * Increases the count of the magic lamp.<br>
	 * This method also adds the experience and spirit points from the {@code MagicLampDataHolder}.
	 */
	public void inc()
	{
		_count++;
		_exp += _lamp.getExp();
		_sp += _lamp.getSp();
	}
	
	/**
	 * Retrieves the type of the magic lamp.<br>
	 * This method returns the {@code LampType} associated with this holder.
	 * @return the {@code LampType} of the lamp
	 */
	public LampType getType()
	{
		return _lamp.getType();
	}
	
	/**
	 * Retrieves the current count of items.<br>
	 * This value represents the total number stored in this {@code MagicLampHolder}.
	 * @return The current count as an {@code int}.
	 */
	public int getCount()
	{
		return _count;
	}
	
	/**
	 * Retrieves the current experience points of the magic lamp.<br>
	 * This value is stored as a {@code long}.
	 * @return The total experience points.
	 */
	public long getExp()
	{
		return _exp;
	}
	
	/**
	 * Retrieves the current SP value of the magic lamp.<br>
	 * This method returns the amount of soul points stored.
	 * @return The current {@code long} value of SP.
	 */
	public long getSp()
	{
		return _sp;
	}
}
