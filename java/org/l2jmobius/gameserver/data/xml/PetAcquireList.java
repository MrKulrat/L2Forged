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
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.network.holders.PetSkillAcquireHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of pet acquisition data from XML files.<br>
 * It maps specific conditions to the pets that can be obtained by players.
 * @author Berezkin Nikolay
 */
public class PetAcquireList implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(PetAcquireList.class.getName());
	
	private final Map<Integer, List<PetSkillAcquireHolder>> _skills = new HashMap<>();
	
	/**
	 * Initializes a new instance of the {@code PetAcquireList} class.<br>
	 * This constructor calls the {@code load()} method to populate data.
	 */
	protected PetAcquireList()
	{
		load();
	}
	
	/**
	 * Loads the pet skill data from the XML file.<br>
	 * This method clears existing skills and parses the {@code data/PetAcquireList.xml} file.<br>
	 * It logs a message indicating how many skills were loaded or if the system is disabled.
	 */
	@Override
	public void load()
	{
		_skills.clear();
		parseDatapackFile("data/PetAcquireList.xml");
		
		if (!_skills.isEmpty())
		{
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + _skills.size() + " pet skills.");
		}
		else
		{
			LOGGER.info(getClass().getSimpleName() + ": System is disabled.");
		}
	}
	
	/**
	 * Parses the provided {@code Document} to populate the skill lists.<br>
	 * This method reads data from the XML structure and maps it to internal holders.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					if ("pet".equalsIgnoreCase(d.getNodeName()))
					{
						NamedNodeMap attrs = d.getAttributes();
						Node att;
						final StatSet set = new StatSet();
						for (int i = 0; i < attrs.getLength(); i++)
						{
							att = attrs.item(i);
							set.set(att.getNodeName(), att.getNodeValue());
						}
						
						final int type = parseInteger(attrs, "type");
						final List<PetSkillAcquireHolder> list = new ArrayList<>();
						for (Node b = d.getFirstChild(); b != null; b = b.getNextSibling())
						{
							attrs = b.getAttributes();
							if ("skill".equalsIgnoreCase(b.getNodeName()))
							{
								final int skillId = parseInteger(attrs, "id");
								final int skillLvl = parseInteger(attrs, "lvl");
								final int reqLvl = parseInteger(attrs, "reqLvl");
								final int evolve = parseInteger(attrs, "evolve");
								
								// Handle multiple item values.
								final List<ItemHolder> items = new ArrayList<>();
								final String itemAttr = parseString(attrs, "item");
								final String itemAmountAttr = parseString(attrs, "itemAmount");
								if ((itemAttr != null) && (itemAmountAttr != null))
								{
									final String[] itemIds = itemAttr.split(";");
									final String[] itemAmounts = itemAmountAttr.split(";");
									final int idsLength = itemIds.length;
									if (idsLength == itemAmounts.length)
									{
										for (int i = 0; i < idsLength; i++)
										{
											final int itemId = Integer.parseInt(itemIds[i].trim());
											final long itemAmount = Long.parseLong(itemAmounts[i].trim());
											items.add(new ItemHolder(itemId, itemAmount));
										}
									}
									else
									{
										LOGGER.warning("Mismatch in item and itemAmount counts for skill ID: " + skillId);
									}
								}
								
								list.add(new PetSkillAcquireHolder(skillId, skillLvl, reqLvl, evolve, items));
							}
						}
						
						_skills.put(type, list);
					}
				}
			}
		}
	}
	
	/**
	 * Retrieves a list of skills for a specific pet type.<br>
	 * This method looks up the {@code type} in the internal skill map.
	 * @param type The unique identifier for the pet type.
	 * @return A {@code List} of {@code PetSkillAcquireHolder} objects, or {@code null} if no skills are found.
	 */
	public List<PetSkillAcquireHolder> getSkills(int type)
	{
		return _skills.get(type);
	}
	
	/**
	 * Retrieves all skills associated with pets.<br>
	 * This method returns the internal map of skill holders.
	 * @return a {@code Map} where the key is the pet type and the value is a {@code List} of {@code PetSkillAcquireHolder}.
	 */
	public Map<Integer, List<PetSkillAcquireHolder>> getAllSkills()
	{
		return _skills;
	}
	
	/**
	 * Retrieves the unique special skill ID for a specific pet type.<br>
	 * This method maps the {@code petType} to its corresponding skill code.
	 * @param petType The integer identifier of the pet type.
	 * @return The integer ID of the special skill associated with the given pet type.
	 */
	public int getSpecialSkillByType(int petType)
	{
		switch (petType)
		{
			case 15:
			{
				return 49001;
			}
			case 14:
			{
				return 49011;
			}
			case 12:
			{
				return 49021;
			}
			case 13:
			{
				return 49031;
			}
			case 17:
			{
				return 49041;
			}
			case 16:
			{
				return 49051;
			}
			default:
			{
				throw new IllegalStateException("Unexpected value: " + petType);
			}
		}
	}
	
	/**
	 * Provides the global instance of {@code PetAcquireList}.<br>
	 * This method follows the singleton pattern.<br>
	 * Use this to access the loaded pet skill data.
	 * @return The single instance of {@code PetAcquireList}.
	 */
	public static PetAcquireList getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final PetAcquireList INSTANCE = new PetAcquireList();
	}
}
