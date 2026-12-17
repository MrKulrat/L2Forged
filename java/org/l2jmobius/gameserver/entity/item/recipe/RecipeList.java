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

import org.l2jmobius.gameserver.data.holders.RecipeHolder;
import org.l2jmobius.gameserver.data.holders.RecipeStatHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class represents a collection of recipes used by Dwarves to craft items.<br>
 * Each {@code RecipeList} consists of multiple {@code RecipeHolder} objects, where each holder defines a specific item and its required quantity.
 */
public class RecipeList
{
	/** The table containing all RecipeHolder (1 line of the recipe : Item-Quantity needed) of the RecipeList */
	private RecipeHolder[] _recipes;
	
	/** The table containing all RecipeStatHolder for the statUse parameter of the RecipeList */
	private RecipeStatHolder[] _statUse;
	
	/** The table containing all RecipeStatHolder for the altStatChange parameter of the RecipeList */
	private RecipeStatHolder[] _altStatChange;
	
	/** The Identifier of the Instance */
	private final int _id;
	
	/** The crafting level needed to use this RecipeList */
	private final int _level;
	
	/** The Identifier of the RecipeList */
	private final int _recipeId;
	
	/** The name of the RecipeList */
	private final String _recipeName;
	
	/** The crafting success rate when using the RecipeList */
	private final int _successRate;
	
	/** The Identifier of the Item crafted with this RecipeList */
	private final int _itemId;
	
	/** The quantity of Item crafted when using this RecipeList */
	private final int _count;
	
	/** The Identifier of the Rare Item crafted with this RecipeList */
	private int _rareItemId;
	
	/** The quantity of Rare Item crafted when using this RecipeList */
	private int _rareCount;
	
	/** The chance of Rare Item crafted when using this RecipeList */
	private int _rarity;
	
	/** If this a common or a dwarven recipe */
	private final boolean _isDwarvenRecipe;
	
	/**
	 * Creates a new {@code RecipeList} instance using the provided data.<br>
	 * It initializes all fields from the {@code StatSet}.<br>
	 * If {@code haveRare} is {@code true}, it also loads rare item properties.
	 * @param set The {@code StatSet} containing the recipe data.
	 * @param haveRare A boolean indicating if rare item data exists in the set.
	 */
	public RecipeList(StatSet set, boolean haveRare)
	{
		_recipes = new RecipeHolder[0];
		_statUse = new RecipeStatHolder[0];
		_altStatChange = new RecipeStatHolder[0];
		_id = set.getInt("id");
		_level = set.getInt("craftLevel");
		_recipeId = set.getInt("recipeId");
		_recipeName = set.getString("recipeName");
		_successRate = set.getInt("successRate");
		_itemId = set.getInt("itemId");
		_count = set.getInt("count");
		if (haveRare)
		{
			_rareItemId = set.getInt("rareItemId");
			_rareCount = set.getInt("rareCount");
			_rarity = set.getInt("rarity");
		}
		
		_isDwarvenRecipe = set.getBoolean("isDwarvenRecipe");
	}
	
	/**
	 * Adds a new {@code RecipeHolder} to the internal list of recipes.<br>
	 * This method updates the {@code _recipes} array by creating a larger copy.
	 * @param recipe The {@code RecipeHolder} object to be added.
	 */
	public void addRecipe(RecipeHolder recipe)
	{
		final int len = _recipes.length;
		final RecipeHolder[] tmp = new RecipeHolder[len + 1];
		System.arraycopy(_recipes, 0, tmp, 0, len);
		tmp[len] = recipe;
		_recipes = tmp;
	}
	
	/**
	 * Adds a new {@code RecipeStatHolder} to the list of stats used by this recipe.<br>
	 * This method updates the internal array of statistics.
	 * @param statUse The {@code RecipeStatHolder} object to add.
	 */
	public void addStatUse(RecipeStatHolder statUse)
	{
		final int len = _statUse.length;
		final RecipeStatHolder[] tmp = new RecipeStatHolder[len + 1];
		System.arraycopy(_statUse, 0, tmp, 0, len);
		tmp[len] = statUse;
		_statUse = tmp;
	}
	
	/**
	 * Adds a new alternative statistic change to the recipe list.<br>
	 * This method updates the internal {@code _altStatChange} array.
	 * @param statChange The {@code RecipeStatHolder} to be added.
	 */
	public void addAltStatChange(RecipeStatHolder statChange)
	{
		final int len = _altStatChange.length;
		final RecipeStatHolder[] tmp = new RecipeStatHolder[len + 1];
		System.arraycopy(_altStatChange, 0, tmp, 0, len);
		tmp[len] = statChange;
		_altStatChange = tmp;
	}
	
	/**
	 * Returns the unique identifier of this {@code RecipeList}.<br>
	 * This value is used to distinguish between different instances.
	 * @return the unique identifier as an {@code int}.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Returns the crafting level required for this {@code RecipeList}.<br>
	 * This value is used to check if a player meets the requirements.
	 * @return The required crafting level as an {@code int}.
	 */
	public int getLevel()
	{
		return _level;
	}
	
	/**
	 * Retrieves the unique identifier for this {@code RecipeList}.<br>
	 * This ID is used to distinguish between different recipes.
	 * @return The {@code int} value of the recipe ID.
	 */
	public int getRecipeId()
	{
		return _recipeId;
	}
	
	/**
	 * Returns the name of the {@code RecipeList}.<br>
	 * This value is stored in the {@code _recipeName} field.
	 * @return The name of the recipe as a {@code String}.
	 */
	public String getRecipeName()
	{
		return _recipeName;
	}
	
	/**
	 * Returns the success rate for this recipe.<br>
	 * This value represents the chance of successfully crafting an item.
	 * @return The success rate as an {@code int}.
	 */
	public int getSuccessRate()
	{
		return _successRate;
	}
	
	/**
	 * Returns the unique identifier of the item crafted by this recipe.<br>
	 * This value corresponds to the {@code _itemId} field.
	 * @return The ID of the crafted item as an {@code int}.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Returns the total count of items crafted.<br>
	 * This value is retrieved from the internal {@code _count} field.
	 * @return The number of items produced by this recipe.
	 */
	public int getCount()
	{
		return _count;
	}
	
	/**
	 * Retrieves the identifier for a rare item.<br>
	 * This value is used to determine which specific item is produced in rare cases.
	 * @return The {@code int} ID of the rare item.
	 */
	public int getRareItemId()
	{
		return _rareItemId;
	}
	
	/**
	 * Retrieves the count of rare items.<br>
	 * This value is used to determine the quantity of rare components.
	 * @return the number of rare items as an {@code int}.
	 */
	public int getRareCount()
	{
		return _rareCount;
	}
	
	/**
	 * Returns the rarity level of this recipe.<br>
	 * This value determines how uncommon the item is to craft.
	 * @return The rarity value as an {@code int}.
	 */
	public int getRarity()
	{
		return _rarity;
	}
	
	/**
	 * Checks if the recipe is a Dwarven type.<br>
	 * Returns {@code true} if it is a Dwarven recipe.<br>
	 * Returns {@code false} otherwise.
	 * @return The result of the check.
	 */
	public boolean isDwarvenRecipe()
	{
		return _isDwarvenRecipe;
	}
	
	/**
	 * Retrieves all the recipes associated with this {@code RecipeList}.<br>
	 * Each entry represents one line of the crafting requirements.
	 * @return an array of {@code RecipeHolder} objects.
	 */
	public RecipeHolder[] getRecipes()
	{
		return _recipes;
	}
	
	/**
	 * Retrieves the list of statistics used for this recipe.<br>
	 * This method returns an array of {@code RecipeStatHolder} objects.
	 * @return an array of {@code RecipeStatHolder} containing the stat use data.
	 */
	public RecipeStatHolder[] getStatUse()
	{
		return _statUse;
	}
	
	/**
	 * Retrieves the list of alternative stat changes for this recipe.<br>
	 * These stats are applied when a recipe is successfully crafted.
	 * @return an array of {@code RecipeStatHolder} objects representing the alt stat changes.
	 */
	public RecipeStatHolder[] getAltStatChange()
	{
		return _altStatChange;
	}
}
