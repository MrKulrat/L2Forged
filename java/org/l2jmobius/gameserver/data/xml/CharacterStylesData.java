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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.enums.CharacterStyleCategoryType;
import org.l2jmobius.gameserver.data.holders.CharacterStyleDataHolder;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the loading and management of character style data from XML files.<br>
 * It provides a centralized repository for mapping styles to various game entities like items and skills.
 * @author Brado, Galagard
 */
public class CharacterStylesData implements IXmlReader
{
	private final Map<CharacterStyleCategoryType, List<CharacterStyleDataHolder>> STYLES = new ConcurrentHashMap<>();
	private final Map<CharacterStyleCategoryType, ItemHolder> SWAP_COST_HOLDER = new HashMap<>();
	
	private final ConcurrentMap<Integer, Integer> _cachedWeaponMap = new ConcurrentHashMap<>();
	private final ConcurrentMap<Integer, SkillHolder> _cachedKillEffectMap = new ConcurrentHashMap<>();
	private final ConcurrentMap<Integer, SkillHolder> _cachedOrnamentMap = new ConcurrentHashMap<>();
	private final ConcurrentMap<Integer, Integer> _cachedArmorMap = new ConcurrentHashMap<>();
	
	/**
	 * Initializes a new instance of {@code CharacterStylesData}.<br>
	 * This constructor calls the {@code load()} method.<br>
	 * It also triggers the {@code buildCacheMaps()} method.
	 */
	public CharacterStylesData()
	{
		load();
		buildCacheMaps();
		
		// for (CharacterStyleDataHolder style : getStylesByCategory(CharacterStyleCategoryType.APPEARANCE_ARMOR))
		// {
		// LOGGER.info("Style " + style._styleId + " (" + style._name + ") has " + style._activatableItems.size() + " activatable items");
		// if (!style._activatableItems.isEmpty())
		// {
		// for (int i = 0; i < Math.min(3, style._activatableItems.size()); i++)
		// {
		// CharacterStyleDataHolder.ActivatableItem item = style._activatableItems.get(i);
		// LOGGER.info(" -> raceId=" + item.raceId + ", sexId=" + item.sexId + ", classId=" + item.classId);
		// }
		// }
		// }
	}
	
	/**
	 * Loads the character style data from the default XML file.<br>
	 * This method clears existing data and parses {@code data/CharacterStylesData.xml}.<br>
	 * It logs the total number of styles loaded to the console.
	 */
	@Override
	public void load()
	{
		STYLES.clear();
		SWAP_COST_HOLDER.clear();
		parseDatapackFile("data/CharacterStylesData.xml");
		
		final String className = getClass().getSimpleName();
		LOGGER.info(className + ": Loaded " + STYLES.size() + " Character Styles.");
		for (CharacterStyleCategoryType type : STYLES.keySet())
		{
			LOGGER.info(className + ":   " + type + " -> " + STYLES.get(type).size() + " styles.");
		}
	}
	
	/**
	 * Loads a specific datapack from the file system.<br>
	 * This method uses the provided {@code relativePath} to locate and parse the data.
	 * @param relativePath The path to the datapack file.
	 */
	public void loadDatapack(String relativePath)
	{
		parseDatapackFile(relativePath);
	}
	
	/**
	 * Parses the provided {@code Document} to populate character style data.<br>
	 * This method reads categories and styles from an XML file structure.<br>
	 * It populates internal maps with style information and costs.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		final Node root = document.getDocumentElement();
		if (root == null)
		{
			return;
		}
		
		forEach(root, "category", categoryNode ->
		{
			final NamedNodeMap catAttr = categoryNode.getAttributes();
			final String typeStr = parseString(catAttr, "type", null);
			if ((typeStr == null) || typeStr.isEmpty())
			{
				return;
			}
			
			final CharacterStyleCategoryType type = CharacterStyleCategoryType.from(typeStr);
			final List<CharacterStyleDataHolder> stylesList = STYLES.computeIfAbsent(type, k -> new ArrayList<>());
			
			final Integer styleCostId = parseInteger(catAttr, "swapCostId", 0);
			final Long styleCostCount = parseLong(catAttr, "swapCostCount", 0L);
			if ((styleCostId != null) && (styleCostCount != null) && (styleCostId > 0) && (styleCostCount > 0))
			{
				SWAP_COST_HOLDER.put(type, new ItemHolder(styleCostId, styleCostCount));
			}
			
			forEach(categoryNode, "style", styleNode ->
			{
				final NamedNodeMap sAttr = styleNode.getAttributes();
				final Integer styleId = parseInteger(sAttr, "styleId");
				if (styleId == null)
				{
					return;
				}
				
				final String name = parseString(sAttr, "name", "");
				final Integer shiftWeaponId = parseInteger(sAttr, "shiftWeaponId", 0);
				final WeaponType weaponType = parseEnum(sAttr, WeaponType.class, "weaponType", WeaponType.NONE);
				final Integer skillId = parseInteger(sAttr, "skillId", 0);
				final Integer skillLevel = parseInteger(sAttr, "skillLevel", 0);
				
				final List<ItemHolder> activateCost = new ArrayList<>();
				final List<ItemHolder> deactivateCost = new ArrayList<>();
				parseCost(styleNode, "activateCost", activateCost);
				parseCost(styleNode, "deactivateCost", deactivateCost);
				
				final List<CharacterStyleDataHolder.ActivatableItem> activatableItems = new ArrayList<>();
				if (type == CharacterStyleCategoryType.APPEARANCE_ARMOR)
				{
					forEach(styleNode, "activatableItems", aiNode -> forEach(aiNode, "item", itemNode ->
					{
						final NamedNodeMap aAttr = itemNode.getAttributes();
						final int rId = parseInteger(aAttr, "raceId", 0);
						final int sId = parseInteger(aAttr, "sexId", 0);
						final int cId = parseInteger(aAttr, "classId", 0);
						activatableItems.add(new CharacterStyleDataHolder.ActivatableItem(rId, sId, cId));
					}));
				}
				
				CharacterStyleDataHolder holder;
				switch (type)
				{
					case APPEARANCE_WEAPON:
					{
						holder = new CharacterStyleDataHolder(styleId, name, shiftWeaponId, weaponType, activateCost, deactivateCost);
						break;
					}
					case KILL_EFFECT:
					case ORNAMENT:
					{
						holder = new CharacterStyleDataHolder(styleId, name, new SkillHolder(skillId, skillLevel), activateCost, deactivateCost);
						break;
					}
					case APPEARANCE_ARMOR:
					{
						holder = new CharacterStyleDataHolder(styleId, name, shiftWeaponId, activatableItems, activateCost, deactivateCost);
						break;
					}
					default:
					{
						holder = new CharacterStyleDataHolder(styleId, name, activateCost, deactivateCost);
						break;
					}
				}
				stylesList.add(holder);
			});
		});
	}
	
	/**
	 * Parses item costs from an XML node and adds them to a list.<br>
	 * It looks for specific tags defined by the {@code costTag} parameter.<br>
	 * Each found item is added as a new {@code ItemHolder} to the {@code targetList}.
	 * @param parentNode The {@code Node} containing the cost information.
	 * @param costTag The name of the XML tag to search for.
	 * @param targetList The {@code List} where the parsed {@code ItemHolder} objects will be stored.
	 */
	private void parseCost(Node parentNode, String costTag, List<ItemHolder> targetList)
	{
		forEach(parentNode, costTag, costNode -> forEach(costNode, "item", itemNode ->
		{
			final NamedNodeMap iAttr = itemNode.getAttributes();
			final Integer itemId = parseInteger(iAttr, "id");
			final Long count = parseLong(iAttr, "count", 1L);
			if (itemId != null)
			{
				targetList.add(new ItemHolder(itemId, count));
			}
		}));
	}
	
	/**
	 * Initializes the internal cache maps for weapon, armor, and kill effect styles.<br>
	 * This method clears existing data and populates {@code _cachedWeaponMap}, {@code _cachedArmorMap}, and {@code _cachedKillEffectMap}.<br>
	 * It iterates through all {@code CharacterStyleCategoryType} values to build these caches.
	 */
	public void buildCacheMaps()
	{
		_cachedWeaponMap.clear();
		_cachedArmorMap.clear();
		_cachedKillEffectMap.clear();
		_cachedOrnamentMap.clear();
		
		for (Entry<CharacterStyleCategoryType, List<CharacterStyleDataHolder>> entry : STYLES.entrySet())
		{
			final CharacterStyleCategoryType type = entry.getKey();
			for (CharacterStyleDataHolder holder : entry.getValue())
			{
				final int visualId = holder.getShiftWeaponId();
				if (visualId > 0)
				{
					if (type == CharacterStyleCategoryType.APPEARANCE_ARMOR) // Category 3
					{
						_cachedArmorMap.put(holder.getStyleId(), visualId);
					}
					else if (type == CharacterStyleCategoryType.APPEARANCE_WEAPON) // Category 0
					{
						_cachedWeaponMap.put(holder.getStyleId(), visualId);
					}
				}
				
				if (type == CharacterStyleCategoryType.KILL_EFFECT)
				{
					final SkillHolder skillHolder = holder.getSkillHolder();
					if (skillHolder != null)
					{
						_cachedKillEffectMap.put(holder.getStyleId(), skillHolder);
					}
				}
				else if (type == CharacterStyleCategoryType.ORNAMENT)
				{
					final SkillHolder skillHolder = holder.getSkillHolder();
					if (skillHolder != null)
					{
						_cachedOrnamentMap.put(holder.getStyleId(), skillHolder);
					}
				}
			}
		}
	}
	
	/**
	 * Retrieves the visual identifier for a weapon based on a style ID.<br>
	 * This method looks up the value in the internal cache.<br>
	 * It returns {@code 0} if no mapping is found.
	 * @param styleId The unique identifier of the character style.
	 * @return The integer visual ID of the weapon, or {@code 0} if not found.
	 */
	public int getWeaponVisualId(int styleId)
	{
		return _cachedWeaponMap.getOrDefault(styleId, 0);
	}
	
	/**
	 * Retrieves the visual ID for armor associated with a specific style.<br>
	 * This method looks up the value in the internal cache.
	 * @param styleId The unique identifier of the character style.
	 * @return The armor visual ID, or 0 if no mapping exists.
	 */
	public int getArmorVisualId(int styleId)
	{
		return _cachedArmorMap.getOrDefault(styleId, 0);
	}
	
	/**
	 * Retrieves the weapon style associated with a specific style ID.<br>
	 * This method looks up the value in the internal cache.<br>
	 * It returns {@code 0} if no matching style is found.
	 * @param styleId The unique identifier for the character style.
	 * @return The integer representing the weapon style or {@code 0}.
	 */
	public int getWeaponStyleByStyleId(int styleId)
	{
		return _cachedWeaponMap.getOrDefault(styleId, 0);
	}
	
	/**
	 * Retrieves the kill effect style associated with a specific ID.<br>
	 * This method looks up the data in the internal cache.
	 * @param styleId The unique identifier for the style.
	 * @return The {@code SkillHolder} corresponding to the provided {@code styleId}, or {@code null} if not found.
	 */
	public SkillHolder getKillEffectStyleByStyleId(int styleId)
	{
		return _cachedKillEffectMap.get(styleId);
	}
	
	/**
	 * Retrieves the ornament skill associated with a specific style ID.
	 * @param styleId The unique identifier for the ornament style.
	 * @return The {@code SkillHolder} corresponding to the provided {@code styleId}, or {@code null} if not found.
	 */
	public SkillHolder getOrnamentSkillByStyleId(int styleId)
	{
		return _cachedOrnamentMap.get(styleId);
	}
	
	/**
	 * Retrieves the armor style ID associated with a specific style.<br>
	 * This method looks up the value in the internal cache map.<br>
	 * It returns {@code 0} if the style ID is not found.
	 * @param styleId The unique identifier for the character style.
	 * @return The armor style ID or {@code 0} if it does not exist.
	 */
	public int getArmorStyleByStyleId(int styleId)
	{
		return _cachedArmorMap.getOrDefault(styleId, 0);
	}
	
	/**
	 * Retrieves a list of styles based on the provided category.<br>
	 * If no styles exist for the category, an empty list is returned.
	 * @param category The {@code CharacterStyleCategoryType} to filter by.
	 * @return A {@code List} of {@code CharacterStyleDataHolder} objects.
	 */
	public List<CharacterStyleDataHolder> getStylesByCategory(CharacterStyleCategoryType category)
	{
		return STYLES.getOrDefault(category, Collections.emptyList());
	}
	
	/**
	 * Retrieves a specific character style based on its category and unique ID.<br>
	 * This method searches through all styles in the provided {@code category}.<br>
	 * It returns the matching {@code CharacterStyleDataHolder} if found.
	 * @param category The {@code CharacterStyleCategoryType} to search within.
	 * @param styleId The unique integer identifier for the style.
	 * @return The matching {@code CharacterStyleDataHolder} or {@code null} if no match exists.
	 */
	public CharacterStyleDataHolder getSpecificStyleByCategoryAndId(CharacterStyleCategoryType category, int styleId)
	{
		for (CharacterStyleDataHolder holder : getStylesByCategory(category))
		{
			if (holder._styleId == styleId)
			{
				return holder;
			}
		}
		return null;
	}
	
	/**
	 * Retrieves the item used for swapping costs based on a specific category.<br>
	 * This method looks up the {@code ItemHolder} associated with the provided {@code CharacterStyleCategoryType}.
	 * @param category The category type to look up.
	 * @return The {@code ItemHolder} for the given category, or {@code null} if not found.
	 */
	public ItemHolder getSwapCostItemByCategory(CharacterStyleCategoryType category)
	{
		return SWAP_COST_HOLDER.get(category);
	}
	
	/**
	 * Provides access to the singleton instance of {@code CharacterStylesData}.<br>
	 * Use this method to retrieve the global data manager for character styles.
	 * @return The single shared instance of {@code CharacterStylesData}.
	 */
	public static CharacterStylesData getInstance()
	{
		return Singleton.INSTANCE;
	}
	
	private static class Singleton
	{
		protected static final CharacterStylesData INSTANCE = new CharacterStylesData();
	}
}
