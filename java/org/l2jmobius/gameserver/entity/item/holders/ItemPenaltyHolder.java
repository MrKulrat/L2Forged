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
package org.l2jmobius.gameserver.entity.item.holders;

import java.util.Date;

/**
 * This class stores penalty information associated with an item.<br>
 * It tracks specific restrictions or conditions applied to the {@code Item}.
 */
public class ItemPenaltyHolder
{
	private final int _itemObjectId;
	private final int _killerObjectId;
	private final Date _dateLost;
	
	/**
	 * Creates a new {@code ItemPenaltyHolder} instance.<br>
	 * This constructor stores the details of an item lost during combat.
	 * @param itemObjectId The unique ID of the item that was lost.
	 * @param killerObjectId The unique ID of the player who caused the loss.
	 * @param dateLost The timestamp of when the item was lost.
	 */
	public ItemPenaltyHolder(int itemObjectId, int killerObjectId, Date dateLost)
	{
		_itemObjectId = itemObjectId;
		_killerObjectId = killerObjectId;
		_dateLost = dateLost;
	}
	
	/**
	 * Retrieves the unique identifier of the item.<br>
	 * This value corresponds to the {@code _itemObjectId} field.
	 * @return The integer ID of the item.
	 */
	public int getItemObjectId()
	{
		return _itemObjectId;
	}
	
	/**
	 * Retrieves the unique identifier of the killer.<br>
	 * This value is stored within the {@code ItemPenaltyHolder}.
	 * @return The {@code int} ID of the killer.
	 */
	public int getKillerObjectId()
	{
		return _killerObjectId;
	}
	
	/**
	 * Retrieves the date when the item was lost.<br>
	 * This returns a {@code Date} object representing that specific time.
	 * @return The {@code Date} of the loss.
	 */
	public Date getDateLost()
	{
		return _dateLost;
	}
}
