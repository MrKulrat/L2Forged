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

import org.l2jmobius.gameserver.data.xml.RecipeData;

/**
 * Represents the logic for manufacturing an item based on a specific recipe.<br>
 * This class handles the requirements and results of creating new items in the game world.
 */
public class ManufactureItem
{
	private final int _recipeId;
	private final long _cost;
	private final boolean _isDwarven;
	
	/**
	 * Creates a new {@code ManufactureItem} instance.<br>
	 * This constructor initializes the recipe and cost values.<br>
	 * It also determines if the recipe is dwarven based on the provided ID.
	 * @param recipeId The unique identifier for the crafting recipe.
	 * @param cost The total cost required to manufacture the item.
	 */
	public ManufactureItem(int recipeId, long cost)
	{
		_recipeId = recipeId;
		_cost = cost;
		_isDwarven = RecipeData.getInstance().getRecipeList(_recipeId).isDwarvenRecipe();
	}
	
	/**
	 * Retrieves the unique identifier for this recipe.<br>
	 * This value corresponds to the ID defined in {@code RecipeData}.
	 * @return The {@code int} recipe ID.
	 */
	public int getRecipeId()
	{
		return _recipeId;
	}
	
	/**
	 * Retrieves the total cost of manufacturing this item.<br>
	 * This value represents the amount required to complete the recipe.
	 * @return The cost as a {@code long}.
	 */
	public long getCost()
	{
		return _cost;
	}
	
	/**
	 * Checks if the recipe is of dwarven origin.<br>
	 * Returns {@code true} if it is a dwarven recipe.<br>
	 * Returns {@code false} otherwise.
	 * @return The dwarf status of the recipe.
	 */
	public boolean isDwarven()
	{
		return _isDwarven;
	}
}
