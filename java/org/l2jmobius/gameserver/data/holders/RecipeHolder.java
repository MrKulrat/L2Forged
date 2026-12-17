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
 * This class represents a single entry within a {@code RecipeList}.<br>
 * It stores the specific item and quantity required for a crafting recipe.
 */
public class RecipeHolder
{
	/** The Identifier of the item needed in the RecipeHolder */
	private final int _itemId;
	
	/** The item quantity needed in the RecipeHolder */
	private final int _quantity;
	
	/**
	 * Creates a new {@code RecipeHolder} instance.<br>
	 * This represents one line in a recipe list.
	 * @param itemId The unique identifier for the required item.
	 * @param quantity The amount of the item needed.
	 */
	public RecipeHolder(int itemId, int quantity)
	{
		_itemId = itemId;
		_quantity = quantity;
	}
	
	/**
	 * Retrieves the unique identifier for the item.<br>
	 * This value corresponds to the {@code _itemId} field.
	 * @return The integer ID of the item.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Returns the amount of items required for this recipe.<br>
	 * This value is retrieved from the internal {@code _quantity} field.
	 * @return The quantity as an {@code int}.
	 */
	public int getQuantity()
	{
		return _quantity;
	}
}
