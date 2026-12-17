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
package org.l2jmobius.gameserver.data.xml;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.holders.RecipeHolder;
import org.l2jmobius.gameserver.data.holders.RecipeStatHolder;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.recipe.RecipeList;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of recipe data from XML files.<br>
 * It maps raw configuration data into {@code RecipeHolder} objects for use in the game server.
 * @author Zoey76, BazookaRpm
 */
public class RecipeData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(RecipeData.class.getName());
	
	private final Map<Integer, RecipeList> _recipes = new ConcurrentHashMap<>();
	
	/**
	 * Creates a new instance of the {@code RecipeData} class.<br>
	 * This constructor automatically calls the {@code load()} method to initialize data.
	 */
	protected RecipeData()
	{
		load();
	}
	
	/**
	 * Loads the recipe data from the XML file.<br>
	 * This method clears existing data and parses {@code data/Recipes.xml}.<br>
	 * It logs the total number of loaded recipes to the console.
	 */
	@Override
	public void load()
	{
		_recipes.clear();
		parseDatapackFile("data/Recipes.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _recipes.size() + " recipes.");
	}
	
	/**
	 * Parses the provided {@code Document} to populate the internal recipe data.<br>
	 * This method reads XML nodes to create and store {@code RecipeList} objects.<br>
	 * It handles ingredients, production stats, and success rates from the file.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} source of the parsed data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		// TODO: Cleanup checks enforced by XSD.
		final List<RecipeHolder> recipePartList = new ArrayList<>();
		final List<RecipeStatHolder> recipeStatUseList = new ArrayList<>();
		final List<RecipeStatHolder> recipeAltStatChangeList = new ArrayList<>();
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				RECIPES_FILE: for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					if ("item".equalsIgnoreCase(d.getNodeName()))
					{
						recipePartList.clear();
						recipeStatUseList.clear();
						recipeAltStatChangeList.clear();
						final NamedNodeMap attrs = d.getAttributes();
						Node att;
						int id = -1;
						boolean haveRare = false;
						
						att = attrs.getNamedItem("id");
						if (att == null)
						{
							LOGGER.severe(getClass().getSimpleName() + ": Missing id for recipe item, skipping");
							continue;
						}
						
						id = Integer.parseInt(att.getNodeValue());
						final StatSet set = new StatSet();
						set.set("id", id);
						
						att = attrs.getNamedItem("recipeId");
						if (att == null)
						{
							LOGGER.severe(getClass().getSimpleName() + ": Missing recipeId for recipe item id: " + id + ", skipping");
							continue;
						}
						
						set.set("recipeId", Integer.parseInt(att.getNodeValue()));
						
						att = attrs.getNamedItem("name");
						if (att == null)
						{
							LOGGER.severe(getClass().getSimpleName() + ": Missing name for recipe item id: " + id + ", skipping");
							continue;
						}
						
						set.set("recipeName", att.getNodeValue());
						
						att = attrs.getNamedItem("craftLevel");
						if (att == null)
						{
							LOGGER.severe(getClass().getSimpleName() + ": Missing level for recipe item id: " + id + ", skipping");
							continue;
						}
						
						set.set("craftLevel", Integer.parseInt(att.getNodeValue()));
						
						att = attrs.getNamedItem("type");
						if (att == null)
						{
							LOGGER.severe(getClass().getSimpleName() + ": Missing type for recipe item id: " + id + ", skipping");
							continue;
						}
						
						set.set("isDwarvenRecipe", att.getNodeValue().equalsIgnoreCase("dwarven"));
						
						att = attrs.getNamedItem("successRate");
						if (att == null)
						{
							LOGGER.severe(getClass().getSimpleName() + ": Missing successRate for recipe item id: " + id + ", skipping");
							continue;
						}
						
						set.set("successRate", Integer.parseInt(att.getNodeValue()));
						
						for (Node c = d.getFirstChild(); c != null; c = c.getNextSibling())
						{
							final String cName = c.getNodeName();
							switch (cName)
							{
								case "statUse":
								{
									final NamedNodeMap cAttrs = c.getAttributes();
									final String statName = cAttrs.getNamedItem("name").getNodeValue();
									final int value = Integer.parseInt(cAttrs.getNamedItem("value").getNodeValue());
									try
									{
										recipeStatUseList.add(new RecipeStatHolder(statName, value));
									}
									catch (Exception e)
									{
										LOGGER.severe(getClass().getSimpleName() + ": Error in StatUse parameter for recipe item id: " + id + ", skipping");
										continue RECIPES_FILE;
									}
									break;
								}
								case "altStatChange":
								{
									final NamedNodeMap cAttrs = c.getAttributes();
									final String statName = cAttrs.getNamedItem("name").getNodeValue();
									final int value = Integer.parseInt(cAttrs.getNamedItem("value").getNodeValue());
									try
									{
										recipeAltStatChangeList.add(new RecipeStatHolder(statName, value));
									}
									catch (Exception e)
									{
										LOGGER.severe(getClass().getSimpleName() + ": Error in AltStatChange parameter for recipe item id: " + id + ", skipping");
										continue RECIPES_FILE;
									}
									break;
								}
								case "ingredient":
								{
									final NamedNodeMap cAttrs = c.getAttributes();
									final int ingId = Integer.parseInt(cAttrs.getNamedItem("id").getNodeValue());
									final int ingCount = Integer.parseInt(cAttrs.getNamedItem("count").getNodeValue());
									recipePartList.add(new RecipeHolder(ingId, ingCount));
									break;
								}
								case "production":
								{
									final NamedNodeMap cAttrs = c.getAttributes();
									set.set("itemId", Integer.parseInt(cAttrs.getNamedItem("id").getNodeValue()));
									set.set("count", Integer.parseInt(cAttrs.getNamedItem("count").getNodeValue()));
									break;
								}
								case "productionRare":
								{
									final NamedNodeMap cAttrs = c.getAttributes();
									set.set("rareItemId", Integer.parseInt(cAttrs.getNamedItem("id").getNodeValue()));
									set.set("rareCount", Integer.parseInt(cAttrs.getNamedItem("count").getNodeValue()));
									set.set("rarity", Integer.parseInt(cAttrs.getNamedItem("rarity").getNodeValue()));
									haveRare = true;
									break;
								}
							}
						}
						
						final RecipeList recipeList = new RecipeList(set, haveRare);
						for (RecipeHolder recipePart : recipePartList)
						{
							recipeList.addRecipe(recipePart);
						}
						
						for (RecipeStatHolder recipeStatUse : recipeStatUseList)
						{
							recipeList.addStatUse(recipeStatUse);
						}
						
						for (RecipeStatHolder recipeAltStatChange : recipeAltStatChangeList)
						{
							recipeList.addAltStatChange(recipeAltStatChange);
						}
						
						_recipes.put(id, recipeList);
					}
				}
			}
		}
	}
	
	/**
	 * Retrieves a specific recipe list from the internal data map.<br>
	 * This method uses the provided unique identifier to find the matching {@code RecipeList}.
	 * @param listId The unique integer ID of the recipe list to retrieve.
	 * @return The {@code RecipeList} associated with the given ID, or {@code null} if it does not exist.
	 */
	public RecipeList getRecipeList(int listId)
	{
		return _recipes.get(listId);
	}
	
	/**
	 * Retrieves a {@code RecipeList} based on a specific item ID.<br>
	 * It searches through all loaded recipes to find a match.
	 * @param itemId The unique identifier of the item to search for.
	 * @return The matching {@code RecipeList} or {@code null} if no recipe is found.
	 */
	public RecipeList getRecipeByItemId(int itemId)
	{
		for (RecipeList find : _recipes.values())
		{
			if (find.getRecipeId() == itemId)
			{
				return find;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves all recipe IDs from the loaded data.<br>
	 * This method iterates through every {@code RecipeList} in the internal map.<br>
	 * It collects each unique ID into a single array.
	 * @return An {@code int[]} containing all available recipe IDs.
	 */
	public int[] getAllItemIds()
	{
		final int[] idList = new int[_recipes.size()];
		int i = 0;
		for (RecipeList rec : _recipes.values())
		{
			idList[i++] = rec.getRecipeId();
		}
		
		return idList;
	}
	
	/**
	 * Retrieves a list of recipes based on the provided ID.<br>
	 * This method checks if the {@code RecipeList} exists and is not empty.<br>
	 * If no valid recipes are found, it notifies the {@code Player} and disables crafting.
	 * @param player The {@code Player} who is requesting the recipe list.
	 * @param id The unique identifier for the recipe list.
	 * @return The {@code RecipeList} if found, or {@code null} if it does not exist.
	 */
	public RecipeList getValidRecipeList(Player player, int id)
	{
		final RecipeList recipeList = _recipes.get(id);
		if ((recipeList == null) || (recipeList.getRecipes().length == 0))
		{
			player.sendMessage("No recipe for: " + id);
			player.setCrafting(false);
			return null;
		}
		
		return recipeList;
	}
	
	/**
	 * Provides access to the singleton instance of {@code RecipeData}.<br>
	 * Use this method to get the global data container for recipes.
	 * @return The single shared instance of {@code RecipeData}.
	 */
	public static RecipeData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	/**
	 * The Class SingletonHolder.
	 */
	private static class SingletonHolder
	{
		protected static final RecipeData INSTANCE = new RecipeData();
	}
}
