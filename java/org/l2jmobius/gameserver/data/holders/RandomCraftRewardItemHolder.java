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
 * This class holds the data for items received from random crafting rewards.<br>
 * It serves as a container to manage reward properties during the crafting process.
 * @author Mode
 */
public class RandomCraftRewardItemHolder
{
	private final int _id;
	private final long _count;
	private boolean _locked;
	private int _lockLeft;
	
	/**
	 * Creates a new instance of {@code RandomCraftRewardItemHolder}.<br>
	 * This constructor initializes the item properties for a reward.
	 * @param id The unique identifier for the item.
	 * @param count The total amount of the item.
	 * @param locked Whether the item is currently locked.
	 * @param lockLeft The number of remaining lock cycles.
	 */
	public RandomCraftRewardItemHolder(int id, long count, boolean locked, int lockLeft)
	{
		_id = id;
		_count = count;
		_locked = locked;
		_lockLeft = lockLeft;
	}
	
	/**
	 * Retrieves the unique identifier for this item.<br>
	 * This value corresponds to the {@code id} provided during construction.
	 * @return The {@code int} ID of the item.
	 */
	public int getItemId()
	{
		return _id;
	}
	
	/**
	 * Returns the total number of items.<br>
	 * This value represents the {@code _count} field.
	 * @return The count of items as a {@code long}.
	 */
	public long getItemCount()
	{
		return _count;
	}
	
	/**
	 * Checks if the item is currently locked.<br>
	 * Returns {@code true} if it is locked.<br>
	 * Returns {@code false} if it is not locked.
	 * @return The lock status of the item.
	 */
	public boolean isLocked()
	{
		return _locked;
	}
	
	/**
	 * Returns the number of remaining locks for this item.<br>
	 * This value represents how many times the item can still be locked.
	 * @return The current amount of {@code lockLeft}.
	 */
	public int getLockLeft()
	{
		return _lockLeft;
	}
	
	/**
	 * Sets the {@code _locked} status to {@code true}.<br>
	 * This method prevents the item from being modified.
	 */
	public void lock()
	{
		_locked = true;
	}
	
	/**
	 * Decreases the remaining lock count of this item.<br>
	 * If the count reaches {@code 0}, the locked status is set to {@code false}.
	 */
	public void decLock()
	{
		_lockLeft--;
		if (_lockLeft <= 0)
		{
			_locked = false;
		}
	}
}
