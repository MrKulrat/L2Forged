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
package org.l2jmobius.gameserver.entity.actor.holders.player;

/**
 * This class holds data related to the purging of a {@code Player}.<br>
 * It is used to manage information during the cleanup process.
 * @author Berezkin Nikolay, Serenitty
 */
public class PlayerPurgeHolder
{
	private final int _points;
	private final int _keys;
	private int _remainingKeys;
	
	/**
	 * Creates a new instance of {@code PlayerPurgeHolder}.<br>
	 * This constructor initializes the player's purge data.
	 * @param points The total number of points assigned to the player.
	 * @param keys The total number of keys assigned to the player.
	 * @param remainingKeys The number of keys currently left for use.
	 */
	public PlayerPurgeHolder(int points, int keys, int remainingKeys)
	{
		_points = points;
		_keys = keys;
		_remainingKeys = remainingKeys;
	}
	
	/**
	 * Retrieves the points associated with this holder.<br>
	 * This method returns {@code 0} if there are no remaining keys.<br>
	 * Otherwise, it returns the value of {@code _points}.
	 * @return The number of points available.
	 */
	public int getPoints()
	{
		if (_remainingKeys == 0)
		{
			return 0;
		}
		
		return _points;
	}
	
	/**
	 * Retrieves the total number of keys.<br>
	 * This value represents the initial key count.
	 * @return The total number of {@code keys}.
	 */
	public int getKeys()
	{
		return _keys;
	}
	
	/**
	 * Returns the number of keys currently remaining.<br>
	 * If both {@code _keys} and {@code _remainingKeys} are 0, it resets to 40.
	 * @return The current count of remaining keys.
	 */
	public int getRemainingKeys()
	{
		if ((_keys == 0) && (_remainingKeys == 0))
		{
			_remainingKeys = 40;
		}
		
		return _remainingKeys;
	}
}
