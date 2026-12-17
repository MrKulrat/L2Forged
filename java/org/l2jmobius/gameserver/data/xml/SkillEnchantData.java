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
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.w3c.dom.Document;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.holders.EnchantItemExpHolder;
import org.l2jmobius.gameserver.data.holders.EnchantStarHolder;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillEnchantHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of skill enchantment data from XML files.<br>
 * It populates {@code SkillEnchantHolder} objects to define how skills are modified by enchantments.
 * @author Serenitty
 */
public class SkillEnchantData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(SkillEnchantData.class.getName());
	
	private final Map<Integer, EnchantStarHolder> _enchantStarMap = new HashMap<>();
	private final Map<Integer, SkillEnchantHolder> _skillEnchantMap = new ConcurrentHashMap<>();
	private final Map<Integer, Map<Integer, EnchantItemExpHolder>> _enchantItemMap = new HashMap<>();
	
	private final Map<Integer, Integer> _chanceEnchantMap = new HashMap<>();
	
	/**
	 * Creates a new instance of {@code SkillEnchantData}.<br>
	 * This constructor automatically calls the {@code load()} method.<br>
	 * It initializes all necessary data maps for skill enchantments.
	 */
	public SkillEnchantData()
	{
		load();
	}
	
	/**
	 * Loads the skill enchantment data from the XML file.<br>
	 * This method populates all internal maps with data from {@code data/SkillEnchantData.xml}.<br>
	 * It logs the total number of star levels, enchant items, and skill enchants loaded.
	 */
	@Override
	public void load()
	{
		parseDatapackFile("data/SkillEnchantData.xml");
		final String simpleName = getClass().getSimpleName();
		LOGGER.info(simpleName + ": Loaded " + _enchantStarMap.size() + " star levels.");
		LOGGER.info(simpleName + ": Loaded " + _enchantItemMap.size() + " enchant items.");
		LOGGER.info(simpleName + ": Loaded " + _skillEnchantMap.size() + " skill enchants.");
	}
	
	/**
	 * Parses the XML document to populate skill enchantment data.<br>
	 * This method reads skills, stars, chances, and items from the provided file.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} object representing the source of the XML data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document, "list", listNode ->
		{
			forEach(listNode, "skills", skills -> forEach(skills, "skill", skill ->
			{
				final StatSet set = new StatSet(parseAttributes(skill));
				final int id = set.getInt("id");
				final int starLevel = set.getInt("starLevel");
				final int maxEnchantLevel = set.getInt("maxEnchantLevel");
				_skillEnchantMap.put(id, new SkillEnchantHolder(id, starLevel, maxEnchantLevel));
			}));
			forEach(listNode, "stars", stars -> forEach(stars, "star", star ->
			{
				final StatSet set = new StatSet(parseAttributes(star));
				final int level = set.getInt("level");
				final EnchantStarHolder starHolder = new EnchantStarHolder(set);
				_enchantStarMap.put(level, starHolder);
			}));
			forEach(listNode, "chances", itemsPoints -> forEach(itemsPoints, "chance", item ->
			{
				final StatSet set = new StatSet(parseAttributes(item));
				final int enchantLevel = set.getInt("enchantLevel");
				final int chance = set.getInt("chance");
				_chanceEnchantMap.put(enchantLevel, chance);
			}));
			forEach(listNode, "itemsPoints", itemsPoints -> forEach(itemsPoints, "star", star ->
			{
				final StatSet set = new StatSet(parseAttributes(star));
				final int level = set.getInt("level");
				final Map<Integer, EnchantItemExpHolder> itemMap = new HashMap<>();
				forEach(star, "item", item ->
				{
					final StatSet statSet = new StatSet(parseAttributes(item));
					final int id = statSet.getInt("id");
					itemMap.put(id, new EnchantItemExpHolder(statSet));
				});
				_enchantItemMap.put(level, itemMap);
			}));
		});
	}
	
	/**
	 * Retrieves the {@code EnchantStarHolder} for a specific level.<br>
	 * This method looks up the data based on the provided integer value.
	 * @param level The level to look up.
	 * @return The {@code EnchantStarHolder} associated with the level, or {@code null} if not found.
	 */
	public EnchantStarHolder getEnchantStar(int level)
	{
		return _enchantStarMap.get(level);
	}
	
	/**
	 * Retrieves the {@code SkillEnchantHolder} associated with a specific ID.<br>
	 * This method looks up the data in the internal skill enchant map.
	 * @param id The unique identifier for the skill enchant.
	 * @return The {@code SkillEnchantHolder} object, or {@code null} if no match is found.
	 */
	public SkillEnchantHolder getSkillEnchant(int id)
	{
		return _skillEnchantMap.get(id);
	}
	
	/**
	 * Retrieves a specific enchantment item holder based on its level and ID.<br>
	 * This method looks up the data in the internal map structure.
	 * @param level The enchantment level to search for.
	 * @param id The unique identifier of the enchantment item.
	 * @return The {@code EnchantItemExpHolder} corresponding to the provided parameters.
	 */
	public EnchantItemExpHolder getEnchantItem(int level, int id)
	{
		return _enchantItemMap.get(level).get(id);
	}
	
	/**
	 * Retrieves a map of enchantment items for a specific level.<br>
	 * This method looks up the data based on the provided {@code level}.
	 * @param level The level to retrieve the enchantment items for.
	 * @return A {@code Map} containing {@code EnchantItemExpHolder} objects, or {@code null} if no data exists.
	 */
	public Map<Integer, EnchantItemExpHolder> getEnchantItem(int level)
	{
		return _enchantItemMap.get(level);
	}
	
	/**
	 * Replaces an existing skill enchant with a new one.<br>
	 * This method copies the star level and max level from the old ID to the new ID.<br>
	 * It only proceeds if the {@code oldId} exists and the {@code newId} does not already exist.
	 * @param oldId The ID of the existing skill enchant to be replaced.
	 * @param newId The ID of the new skill enchant to create.
	 */
	public void addReplacedSkillEnchant(int oldId, int newId)
	{
		if (!_skillEnchantMap.containsKey(oldId) || _skillEnchantMap.containsKey(newId))
		{
			return;
		}
		
		final SkillEnchantHolder oldHolder = _skillEnchantMap.get(oldId);
		_skillEnchantMap.put(newId, new SkillEnchantHolder(newId, oldHolder.getStarLevel(), oldHolder.getMaxEnchantLevel()));
	}
	
	/**
	 * Retrieves the enchantment chance for a specific {@code Skill}.<br>
	 * It calculates the level based on the skill's sub-level.<br>
	 * Returns 0 if the calculated level exceeds the maximum allowed level.
	 * @param skill The {@code Skill} to check for enchantment chances.
	 * @return The enchantment chance as an {@code int}.
	 */
	public int getChanceEnchantMap(Skill skill)
	{
		final int enchantLevel = skill.getSubLevel() == 0 ? 1 : (skill.getSubLevel() + 1) - 1000;
		if (enchantLevel > getSkillEnchant(skill.getId()).getMaxEnchantLevel())
		{
			return 0;
		}
		
		return _chanceEnchantMap.get(enchantLevel);
	}
	
	/**
	 * Provides access to the singleton instance of {@code SkillEnchantData}.<br>
	 * Use this method to retrieve the global data container for skill enchantments.
	 * @return The single shared instance of {@code SkillEnchantData}.
	 */
	public static SkillEnchantData getInstance()
	{
		return SkillEnchantData.SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final SkillEnchantData INSTANCE = new SkillEnchantData();
	}
}
