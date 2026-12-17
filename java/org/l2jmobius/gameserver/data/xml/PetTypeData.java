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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Logger;

import org.w3c.dom.Document;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and storage of pet type data from XML files.<br>
 * It provides a structured way to access various attributes for different types of pets.
 * @author Mobius
 */
public class PetTypeData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(PetTypeData.class.getName());
	
	private final Map<Integer, SkillHolder> _skills = new HashMap<>();
	private final Map<Integer, String> _names = new HashMap<>();
	
	/**
	 * Initializes a new instance of {@code PetTypeData}.<br>
	 * This constructor automatically calls the {@code load()} method.<br>
	 * It prepares the data for use by the game server.
	 */
	protected PetTypeData()
	{
		load();
	}
	
	/**
	 * Loads the pet type data from the configuration file.<br>
	 * This method clears existing skills and parses {@code data/PetTypes.xml}.<br>
	 * It logs the total number of loaded pet types to the logger.
	 */
	@Override
	public void load()
	{
		_skills.clear();
		parseDatapackFile("data/PetTypes.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _skills.size() + " pet types.");
	}
	
	/**
	 * Parses the provided {@code Document} to load pet data.<br>
	 * This method reads the XML structure and populates internal maps.<br>
	 * It extracts IDs, names, and skill information from each entry.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} associated with the parsed data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document, "list", listNode -> forEach(listNode, "pet", petNode ->
		{
			final StatSet set = new StatSet(parseAttributes(petNode));
			final int id = set.getInt("id");
			_skills.put(id, new SkillHolder(set.getInt("skillId", 0), set.getInt("skillLvl", 0)));
			_names.put(id, set.getString("name"));
		}));
	}
	
	/**
	 * Finds a {@code SkillHolder} based on the provided name.<br>
	 * This method checks if the input string starts with any registered prefix.<br>
	 * It returns the first matching skill found in the data.
	 * @param name The name or prefix to search for.
	 * @return The matching {@code SkillHolder} object, or {@code null} if no match is found.
	 */
	public SkillHolder getSkillByName(String name)
	{
		for (Entry<Integer, String> entry : _names.entrySet())
		{
			if (name.startsWith(entry.getValue()))
			{
				return _skills.get(entry.getKey());
			}
		}
		
		return null;
	}
	
	/**
	 * Finds the unique identifier for a pet based on its name.<br>
	 * This method searches for names that end with the provided string.<br>
	 * It returns {@code 0} if no match is found or if the input is {@code null}.
	 * @param name The name to search for.
	 * @return The integer ID of the pet, or {@code 0} if not found.
	 */
	public int getIdByName(String name)
	{
		if (name == null)
		{
			return 0;
		}
		
		final int spaceIndex = name.indexOf(' ');
		final String searchName;
		if (spaceIndex != -1)
		{
			searchName = name.substring(spaceIndex + 1);
		}
		else
		{
			searchName = name;
		}
		
		for (Entry<Integer, String> entry : _names.entrySet())
		{
			if (searchName.endsWith(entry.getValue()))
			{
				return entry.getKey();
			}
		}
		
		return 0;
	}
	
	/**
	 * Retrieves the name prefix associated with a specific ID.<br>
	 * This method looks up the value in the internal names map.
	 * @param id The unique identifier for the pet type.
	 * @return The name prefix as a {@code String}, or {@code null} if not found.
	 */
	public String getNamePrefix(Integer id)
	{
		return _names.get(id);
	}
	
	/**
	 * Generates a random name from the available pet names.<br>
	 * It filters out any entries with an ID of 100 or less.
	 * @return A {@code String} representing the randomly selected name.
	 */
	public String getRandomName()
	{
		String result = null;
		final List<Entry<Integer, String>> entryList = new ArrayList<>(_names.entrySet());
		while (result == null)
		{
			final Entry<Integer, String> temp = entryList.get(Rnd.get(entryList.size()));
			if (temp.getKey() > 100)
			{
				result = temp.getValue();
			}
		}
		
		return result;
	}
	
	/**
	 * Selects a random skill from the available skills.<br>
	 * It ensures that the selected {@code SkillHolder} has a valid ID.
	 * @return An {@code Entry} containing the skill ID and its corresponding {@code SkillHolder}.
	 */
	public Entry<Integer, SkillHolder> getRandomSkill()
	{
		Entry<Integer, SkillHolder> result = null;
		final List<Entry<Integer, SkillHolder>> entryList = new ArrayList<>(_skills.entrySet());
		while (result == null)
		{
			final Entry<Integer, SkillHolder> temp = entryList.get(Rnd.get(entryList.size()));
			if (temp.getValue().getSkillId() > 0)
			{
				result = temp;
			}
		}
		
		return result;
	}
	
	/**
	 * Provides the global instance of {@code PetTypeData}.<br>
	 * This method follows the singleton pattern.<br>
	 * Use this to access pet data throughout the application.
	 * @return The single instance of {@code PetTypeData}.
	 */
	public static PetTypeData getInstance()
	{
		return PetTypeData.SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final PetTypeData INSTANCE = new PetTypeData();
	}
}
