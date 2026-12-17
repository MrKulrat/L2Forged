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

import org.l2jmobius.gameserver.entity.Location;

/**
 * This class acts as a data holder for shared teleport information.<br>
 * It stores the {@code Location} associated with a specific teleport point.
 * @author NasSeKa
 */
public class SharedTeleportHolder
{
	private final int _id;
	private final String _name;
	private int _count;
	private final Location _location;
	
	/**
	 * Creates a new instance of {@code SharedTeleportHolder}.<br>
	 * This constructor initializes the teleport data and its world coordinates.
	 * @param id The unique identifier for the teleport.
	 * @param name The display name of the teleport.
	 * @param count The initial number of available uses.
	 * @param x The X coordinate of the destination.
	 * @param y The Y coordinate of the destination.
	 * @param z The Z coordinate of the destination.
	 */
	public SharedTeleportHolder(int id, String name, int count, int x, int y, int z)
	{
		_id = id;
		_name = name;
		_count = count;
		_location = new Location(x, y, z);
	}
	
	/**
	 * Retrieves the unique identifier for this {@code SharedTeleportHolder}.<br>
	 * This value is assigned when the object is created.
	 * @return The {@code int} id of the teleport holder.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the name of the shared teleport.<br>
	 * This value is used to identify the teleport in the game.
	 * @return The {@code String} name of the teleport.
	 */
	public String getName()
	{
		return _name;
	}
	
	/**
	 * Retrieves the current number of uses available for this teleport.<br>
	 * This value will never be less than {@code 0}.
	 * @return The total count of remaining uses.
	 */
	public int getCount()
	{
		return Math.max(0, _count);
	}
	
	/**
	 * Reduces the current count by {@code 1}.<br>
	 * This method updates the internal state of the {@code SharedTeleportHolder}.
	 */
	public void decrementCount()
	{
		_count -= 1;
	}
	
	/**
	 * Retrieves the current location of this teleport.<br>
	 * This method returns the {@code Location} object associated with the holder.
	 * @return The {@code Location} of the teleport.
	 */
	public Location getLocation()
	{
		return _location;
	}
}
