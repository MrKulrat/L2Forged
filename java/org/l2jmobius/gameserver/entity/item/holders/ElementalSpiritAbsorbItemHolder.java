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

/**
 * This class handles the data and logic for items that absorb elemental spirits.<br>
 * It manages how these specific items interact with the game world.
 * @author JoeAlisson
 */
public class ElementalSpiritAbsorbItemHolder
{
	private final int _id;
	private final int _experience;
	
	/**
	 * Creates a new instance of {@code ElementalSpiritAbsorbItemHolder}.<br>
	 * This constructor initializes the item ID and the experience amount.
	 * @param itemId The unique identifier for the item.
	 * @param experience The amount of experience associated with the item.
	 */
	public ElementalSpiritAbsorbItemHolder(int itemId, int experience)
	{
		_id = itemId;
		_experience = experience;
	}
	
	/**
	 * Returns the unique identifier for this item.<br>
	 * This value is retrieved from the internal {@code _id} field.
	 * @return The {@code int} ID of the item.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the amount of experience associated with this item.<br>
	 * This value is stored as an {@code int}.
	 * @return The total experience value.
	 */
	public int getExperience()
	{
		return _experience;
	}
}
