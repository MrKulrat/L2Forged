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
package org.l2jmobius.gameserver.entity.item.recipe;

import org.l2jmobius.gameserver.entity.item.instance.Item;

/**
 * This class represents basic item data for counting or checking purposes.<br>
 * It stores the {@code itemId}, {@code quantity}, {@code ownerId}, and {@code referencePrice} without an {@code objectId}.<br>
 * Use this class to maintain a list of items associated with an owner when you do not need to modify the actual inventory.
 */
public class RecipeItemInfo
{
	private final int _itemId;
	private int _quantity;
	private final long _referencePrice;
	private final String _itemName;
	
	/**
	 * Creates a new {@code RecipeItemInfo} object.<br>
	 * This constructor initializes the item data from an existing {@code Item}.<br>
	 * It stores the ID, name, and price of the provided item.
	 * @param item The {@code Item} used to populate the information.
	 * @param quantity The amount of the item to store.
	 */
	public RecipeItemInfo(Item item, int quantity)
	{
		super();
		_itemId = item.getId();
		_quantity = quantity;
		_itemName = item.getTemplate().getName();
		_referencePrice = item.getReferencePrice();
	}
	
	/**
	 * Retrieves the current amount of the item.<br>
	 * This value represents how many units are associated with this {@code RecipeItemInfo}.
	 * @return The quantity as an {@code int}.
	 */
	public int getQuantity()
	{
		return _quantity;
	}
	
	/**
	 * Updates the amount of items for this recipe.<br>
	 * This method sets the {@code _quantity} field to a new value.
	 * @param quantity The new number of items to set.
	 */
	public void setQuantity(int quantity)
	{
		_quantity = quantity;
	}
	
	/**
	 * Retrieves the reference price of the item.<br>
	 * This value is used for calculations and comparisons.
	 * @return the {@code long} value representing the reference price.
	 */
	public long getReferencePrice()
	{
		return _referencePrice;
	}
	
	/**
	 * Retrieves the unique identifier for the item.<br>
	 * This value corresponds to the {@code itemId} of the recipe component.
	 * @return The integer ID of the item.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Retrieves the display name of the item.<br>
	 * This returns the {@code String} value stored in the internal field.
	 * @return The name of the item.
	 */
	public String getItemName()
	{
		return _itemName;
	}
}
