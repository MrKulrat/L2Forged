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
package org.l2jmobius.gameserver.entity.actor.request;

import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * Handles the request for a player to use a blessing item.<br>
 * This class processes the logic required when an actor interacts with a blessing object.
 * @author Mobius
 */
public class BlessingItemRequest extends AbstractRequest
{
	private volatile int _blessScrollId;
	
	/**
	 * Creates a new request to use a blessing scroll.<br>
	 * This constructor initializes the request for a specific {@code Player}.<br>
	 * It stores the unique identifier of the item being used.
	 * @param player The {@code Player} who is making the request.
	 * @param itemId The unique ID of the blessing item.
	 */
	public BlessingItemRequest(Player player, int itemId)
	{
		super(player);
		_blessScrollId = itemId;
	}
	
	/**
	 * Retrieves the unique identifier for the blessing scroll.<br>
	 * This value was provided during the request creation.
	 * @return The {@code int} ID of the blessing scroll.
	 */
	public int getBlessScrollId()
	{
		return _blessScrollId;
	}
	
	/**
	 * Checks if the item is currently being used.<br>
	 * This method always returns {@code false}.
	 * @param objectId The unique identifier of the target object.
	 * @return {@code false} regardless of the input.
	 */
	@Override
	public boolean isUsing(int objectId)
	{
		return false;
	}
}
