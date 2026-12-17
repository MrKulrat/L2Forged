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
 * This class acts as a data holder for the {@code GreaterMagicLamp} item.<br>
 * It stores specific statistics and properties associated with this object.
 * @author L2CCCP
 */
public class GreaterMagicLampHolder
{
	private final int _itemId;
	private final long _count;
	
	/**
	 * Creates a new instance of {@code GreaterMagicLampHolder}.<br>
	 * This constructor initializes the item ID and count from the provided data.
	 * @param params The {@code StatSet} containing the required configuration values.
	 */
	public GreaterMagicLampHolder(StatSet params)
	{
		_itemId = params.getInt("item");
		_count = params.getLong("count");
	}
	
	/**
	 * Retrieves the unique identifier for this item.<br>
	 * This value corresponds to the internal database ID.
	 * @return The {@code int} ID of the item.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Retrieves the total number of items.<br>
	 * This method returns the current count stored in this {@code GreaterMagicLampHolder}.
	 * @return The number of items as a {@code long}.
	 */
	public long getCount()
	{
		return _count;
	}
}
