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
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.item.henna.DyePotential;
import org.l2jmobius.gameserver.entity.item.henna.DyePotentialFee;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of henna pattern potential data from XML files.<br>
 * It maps specific patterns to their corresponding {@code DyePotential} effects and fees.
 * @author Serenitty
 */
public class HennaPatternPotentialData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(HennaPatternPotentialData.class.getName());
	
	private final Map<Integer, Integer> _potenExpTable = new HashMap<>();
	private final Map<Integer, DyePotentialFee> _potenFees = new HashMap<>();
	private final Map<Integer, DyePotential> _potentials = new HashMap<>();
	private final List<ItemHolder> _enchancedReset = new ArrayList<>();
	
	private int MAX_POTEN_LEVEL = 0;
	private int MAX_POTEN_EXP = 0;
	
	/**
	 * Initializes a new instance of {@code HennaPatternPotentialData}.<br>
	 * This constructor calls the {@code load()} method to populate data.
	 */
	protected HennaPatternPotentialData()
	{
		load();
	}
	
	/**
	 * Loads the henna pattern potential data from the XML file.<br>
	 * This method clears existing maps and parses the required datapack.
	 */
	@Override
	public void load()
	{
		_potenFees.clear();
		_potenExpTable.clear();
		_potentials.clear();
		_enchancedReset.clear();
		parseDatapackFile("data/stats/hennaPatternPotential.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _potenFees.size() + " dye pattern fee data.");
	}
	
	/**
	 * Parses the provided {@code Document} to populate data structures.<br>
	 * This method reads enchant fees, experience points, and hidden potentials from the XML file.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} object representing the source of the XML data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		for (Node m = document.getFirstChild(); m != null; m = m.getNextSibling())
		{
			if ("list".equals(m.getNodeName()))
			{
				for (Node k = m.getFirstChild(); k != null; k = k.getNextSibling())
				{
					switch (k.getNodeName())
					{
						case "enchantFees":
						{
							for (Node n = k.getFirstChild(); n != null; n = n.getNextSibling())
							{
								if ("fee".equals(n.getNodeName()))
								{
									NamedNodeMap attrs = n.getAttributes();
									Node att;
									final StatSet set = new StatSet();
									for (int i = 0; i < attrs.getLength(); i++)
									{
										att = attrs.item(i);
										set.set(att.getNodeName(), att.getNodeValue());
									}
									
									final int step = parseInteger(attrs, "step");
									int itemId = 0;
									long itemCount = 0;
									long adenaFee = 0;
									int dailyCount = 0;
									final Map<Integer, Double> enchantExp = new HashMap<>();
									final List<ItemHolder> items = new ArrayList<>();
									for (Node b = n.getFirstChild(); b != null; b = b.getNextSibling())
									{
										attrs = b.getAttributes();
										switch (b.getNodeName())
										{
											case "requiredItem":
											{
												itemId = parseInteger(attrs, "id");
												itemCount = parseLong(attrs, "count", 1L);
												adenaFee = parseLong(attrs, "adenaFee", 0L);
												items.add(new ItemHolder(itemId, itemCount));
												break;
											}
											case "dailyCount":
											{
												dailyCount = Integer.parseInt(b.getTextContent());
												break;
											}
											case "enchantExp":
											{
												enchantExp.put(parseInteger(attrs, "count"), parseDouble(attrs, "chance"));
												break;
											}
										}
									}
									
									_potenFees.put(step, new DyePotentialFee(step, items, adenaFee, dailyCount, enchantExp));
								}
							}
							break;
						}
						case "resetCount":
						{
							for (Node n = k.getFirstChild(); n != null; n = n.getNextSibling())
							{
								if ("reset".equalsIgnoreCase(n.getNodeName()))
								{
									final StatSet set = new StatSet(parseAttributes(n));
									final int itemId = set.getInt("itemid");
									final int itemCount = set.getInt("count");
									if (ItemData.getInstance().getTemplate(itemId) == null)
									{
										LOGGER.info(getClass().getSimpleName() + ": Item with id " + itemId + " does not exist.");
									}
									else
									{
										_enchancedReset.add(new ItemHolder(itemId, itemCount));
									}
								}
							}
							break;
						}
						case "experiencePoints":
						{
							for (Node n = k.getFirstChild(); n != null; n = n.getNextSibling())
							{
								if ("hiddenPower".equals(n.getNodeName()))
								{
									NamedNodeMap attrs = n.getAttributes();
									Node att;
									final StatSet set = new StatSet();
									for (int i = 0; i < attrs.getLength(); i++)
									{
										att = attrs.item(i);
										set.set(att.getNodeName(), att.getNodeValue());
									}
									
									final int level = parseInteger(attrs, "level");
									final int exp = parseInteger(attrs, "exp");
									_potenExpTable.put(level, exp);
									if (MAX_POTEN_LEVEL < level)
									{
										MAX_POTEN_LEVEL = level;
									}
									
									if (MAX_POTEN_EXP < exp)
									{
										MAX_POTEN_EXP = exp;
									}
								}
							}
							break;
						}
						case "hiddenPotentials":
						{
							for (Node n = k.getFirstChild(); n != null; n = n.getNextSibling())
							{
								if ("poten".equals(n.getNodeName()))
								{
									NamedNodeMap attrs = n.getAttributes();
									Node att;
									final StatSet set = new StatSet();
									for (int i = 0; i < attrs.getLength(); i++)
									{
										att = attrs.item(i);
										set.set(att.getNodeName(), att.getNodeValue());
									}
									
									final int id = parseInteger(attrs, "id");
									final int slotId = parseInteger(attrs, "slotId");
									final int maxSkillLevel = parseInteger(attrs, "maxSkillLevel");
									final int skillId = parseInteger(attrs, "skillId");
									_potentials.put(id, new DyePotential(id, slotId, skillId, maxSkillLevel));
								}
							}
							break;
						}
					}
				}
			}
		}
	}
	
	/**
	 * Retrieves the fee for a specific potential step.<br>
	 * This method looks up the {@code DyePotentialFee} associated with the provided step.
	 * @param step The step number to check.
	 * @return The {@code DyePotentialFee} for the given step or {@code null}.
	 */
	public DyePotentialFee getFee(int step)
	{
		return _potenFees.get(step);
	}
	
	/**
	 * Returns the maximum possible enchantment step for a potential.<br>
	 * This value is determined by the size of the {@code _potenFees} map.
	 * @return The total number of available enchantment steps.
	 */
	public int getMaxPotenEnchantStep()
	{
		return _potenFees.size();
	}
	
	/**
	 * Retrieves the list of items used for enchantment resets.<br>
	 * This method returns all {@code ItemHolder} objects stored in the internal reset list.
	 * @return A {@code List} of {@code ItemHolder} objects.
	 */
	public List<ItemHolder> getEnchantReset()
	{
		return _enchancedReset;
	}
	
	/**
	 * Retrieves the experience required for a specific level.<br>
	 * This value is fetched from the internal {@code _potenExpTable}.
	 * @param level The target level to check.
	 * @return The experience amount for the given {@code level}.
	 */
	public int getExpForLevel(int level)
	{
		return _potenExpTable.get(level);
	}
	
	/**
	 * Returns the maximum possible potential level.<br>
	 * This value is retrieved from the internal configuration.
	 * @return The maximum potential level as an {@code int}.
	 */
	public int getMaxPotenLevel()
	{
		return MAX_POTEN_LEVEL;
	}
	
	/**
	 * Returns the maximum experience required for potential.<br>
	 * This value is retrieved from the {@code MAX_POTEN_EXP} field.
	 * @return The maximum potential experience as an {@code int}.
	 */
	public int getMaxPotenExp()
	{
		return MAX_POTEN_EXP;
	}
	
	/**
	 * Retrieves a {@code DyePotential} object based on its unique ID.<br>
	 * This method looks up the potential in the internal data map.
	 * @param potenId The unique identifier for the potential to retrieve.
	 * @return The {@code DyePotential} associated with the given ID, or {@code null} if not found.
	 */
	public DyePotential getPotential(int potenId)
	{
		return _potentials.get(potenId);
	}
	
	/**
	 * Retrieves a {@code Skill} based on the provided potential ID, slot, and level.<br>
	 * This method checks if the potential exists and matches the specified {@code slotId}.<br>
	 * It returns {@code null} if the potential is not found or the slot does not match.
	 * @param potenId The unique identifier for the potential.
	 * @param slotId The specific slot index to check.
	 * @param level The level of the skill to retrieve.
	 * @return The corresponding {@code Skill} object or {@code null}.
	 */
	public Skill getPotentialSkill(int potenId, int slotId, int level)
	{
		final DyePotential potential = _potentials.get(potenId);
		if (potential == null)
		{
			return null;
		}
		
		if (potential.getSlotId() == slotId)
		{
			return potential.getSkill(level);
		}
		
		return null;
	}
	
	/**
	 * Retrieves all skill IDs associated with a specific slot.<br>
	 * This method filters the available {@code DyePotential} objects.<br>
	 * It returns a list of IDs matching the provided {@code slotId}.
	 * @param slotId The unique identifier for the slot to check.
	 * @return A {@code Collection<Integer>} containing all skill IDs for the given slot.
	 */
	public Collection<Integer> getSkillIdsBySlotId(int slotId)
	{
		final List<Integer> skillIds = new ArrayList<>();
		for (DyePotential potential : _potentials.values())
		{
			if (potential.getSlotId() == slotId)
			{
				skillIds.add(potential.getSkillId());
			}
		}
		
		return skillIds;
	}
	
	/**
	 * Provides the global instance of {@code HennaPatternPotentialData}.<br>
	 * This method follows the singleton pattern.
	 * @return The single instance of {@code HennaPatternPotentialData}.
	 */
	public static HennaPatternPotentialData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final HennaPatternPotentialData INSTANCE = new HennaPatternPotentialData();
	}
}
