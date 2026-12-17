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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.enums.EvolveLevel;
import org.l2jmobius.gameserver.data.holders.PetDataHolder;
import org.l2jmobius.gameserver.data.holders.PetLevelData;
import org.l2jmobius.gameserver.entity.actor.enums.player.MountType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class loads pet definitions from XML files and provides constant-time lookups by NPC id and summoning item id.<br>
 * It caches per-pet data at startup and resolves per-level stats with a maximum-level fallback at runtime.
 * @author Zoey76, Mobius
 */
public class PetData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(PetData.class.getName());
	
	// Pet Data Storage.
	private final Map<Integer, PetDataHolder> _pets = new ConcurrentHashMap<>();
	private final Map<Integer, PetDataHolder> _petsByItemId = new ConcurrentHashMap<>();
	private final Map<Integer, String> _petNames = new ConcurrentHashMap<>();
	
	/**
	 * Initializes a new instance of the {@code PetData} class.<br>
	 * This constructor calls the {@code load()} method to populate data.
	 */
	protected PetData()
	{
		load();
	}
	
	/**
	 * Loads all pet data from the configuration files.<br>
	 * This method clears existing caches and parses the directory {@code data/stats/pets}.<br>
	 * It logs the total number of pets loaded into the system.
	 */
	@Override
	public void load()
	{
		_pets.clear();
		_petsByItemId.clear();
		parseDatapackDirectory("data/stats/pets", false);
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT * FROM pets");
			ResultSet rs = ps.executeQuery())
		{
			while (rs.next())
			{
				String name = rs.getString("name");
				if (name == null)
				{
					name = "No name";
				}
				
				_petNames.put(rs.getInt("item_obj_id"), name);
			}
		}
		catch (Exception e)
		{
			LOGGER.warning(getClass().getSimpleName() + ": Problem loading pet names! " + e);
		}
		
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _pets.size() + " pets.");
	}
	
	/**
	 * Parses pet data from a {@code Document} and stores it in the internal maps.<br>
	 * This method iterates through all {@code pet} nodes to extract attributes like skills and stats.<br>
	 * It populates both the NPC ID and item ID indexes for quick lookup later.
	 * @param document The {@code Document} containing the XML data to be parsed.
	 * @param file The {@code File} object representing the source of the XML data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		NamedNodeMap attrs;
		for (Node petNode = document.getFirstChild().getFirstChild(); petNode != null; petNode = petNode.getNextSibling())
		{
			if (petNode.getNodeName().equals("pet"))
			{
				final NamedNodeMap petAttrs = petNode.getAttributes();
				final int npcId = parseInteger(petAttrs, "id");
				final int itemId = parseInteger(petAttrs, "itemId");
				Integer index = parseInteger(petAttrs, "index");
				Integer defaultPetType = parseInteger(petAttrs, "defaultPetType");
				final EvolveLevel evolveLevel = parseEnum(petAttrs, EvolveLevel.class, "evolveLevel");
				Integer petType = parseInteger(petAttrs, "type");
				if (defaultPetType == null)
				{
					defaultPetType = 0;
				}
				
				if (index == null)
				{
					index = 0;
				}
				
				if (petType == null)
				{
					petType = 0;
				}
				
				// Index attribute is ignored for now.
				final PetDataHolder data = new PetDataHolder(npcId, itemId, defaultPetType, evolveLevel, index, petType);
				for (Node propertyNode = petNode.getFirstChild(); propertyNode != null; propertyNode = propertyNode.getNextSibling())
				{
					final String propertyName = propertyNode.getNodeName();
					if (propertyName.equals("set"))
					{
						attrs = propertyNode.getAttributes();
						final String type = attrs.getNamedItem("name").getNodeValue();
						switch (type)
						{
							case "food":
							{
								for (String foodId : attrs.getNamedItem("val").getNodeValue().split(";"))
								{
									data.addFood(Integer.parseInt(foodId));
								}
								break;
							}
							case "load":
							{
								data.setLoad(parseInteger(attrs, "val"));
								break;
							}
							case "hungry_limit":
							{
								data.setHungryLimit(parseInteger(attrs, "val"));
								break;
							}
							case "sync_level":
							{
								data.setSyncLevel(parseInteger(attrs, "val") == 1);
								break;
							}
							default:
							{
								// Evolve attribute is ignored.
								break;
							}
						}
					}
					else if (propertyName.equals("skills"))
					{
						for (Node skillNode = propertyNode.getFirstChild(); skillNode != null; skillNode = skillNode.getNextSibling())
						{
							if (skillNode.getNodeName().equals("skill"))
							{
								attrs = skillNode.getAttributes();
								data.addNewSkill(parseInteger(attrs, "skillId"), parseInteger(attrs, "skillLevel"), parseInteger(attrs, "minLevel"));
							}
						}
					}
					else if (propertyName.equals("stats"))
					{
						for (Node statNode = propertyNode.getFirstChild(); statNode != null; statNode = statNode.getNextSibling())
						{
							if (statNode.getNodeName().equals("stat"))
							{
								final int level = Integer.parseInt(statNode.getAttributes().getNamedItem("level").getNodeValue());
								final StatSet set = new StatSet();
								for (Node beanNode = statNode.getFirstChild(); beanNode != null; beanNode = beanNode.getNextSibling())
								{
									if (beanNode.getNodeName().equals("set"))
									{
										attrs = beanNode.getAttributes();
										final String beanName = attrs.getNamedItem("name").getNodeValue();
										if ("speed_on_ride".equals(beanName))
										{
											set.set("walkSpeedOnRide", attrs.getNamedItem("walk").getNodeValue());
											set.set("runSpeedOnRide", attrs.getNamedItem("run").getNodeValue());
											set.set("slowSwimSpeedOnRide", attrs.getNamedItem("slowSwim").getNodeValue());
											set.set("fastSwimSpeedOnRide", attrs.getNamedItem("fastSwim").getNodeValue());
											final Node slowFly = attrs.getNamedItem("slowFly");
											if (slowFly != null)
											{
												set.set("slowFlySpeedOnRide", slowFly.getNodeValue());
											}
											
											final Node fastFly = attrs.getNamedItem("fastFly");
											if (fastFly != null)
											{
												set.set("fastFlySpeedOnRide", fastFly.getNodeValue());
											}
										}
										else
										{
											set.set(beanName, attrs.getNamedItem("val").getNodeValue());
										}
									}
								}
								
								data.addNewStat(level, new PetLevelData(set));
							}
						}
					}
				}
				
				_pets.put(npcId, data);
				_petsByItemId.put(itemId, data);
			}
		}
	}
	
	/**
	 * Retrieves the {@code PetDataHolder} associated with a specific item ID.<br>
	 * This method looks up the data in the internal cache.
	 * @param itemId The unique identifier of the summoning item.
	 * @return The {@code PetDataHolder} for the given item, or {@code null} if not found.
	 */
	public PetDataHolder getPetDataHolderByItemId(int itemId)
	{
		return _petsByItemId.get(itemId);
	}
	
	/**
	 * Retrieves the statistics for a specific pet at a given level.<br>
	 * If the requested {@code petLevel} exceeds the maximum allowed level, it returns data for the maximum level.
	 * @param petId The unique identifier of the pet.
	 * @param petLevel The level of the pet to retrieve data for.
	 * @return The {@code PetLevelData} for the requested pet and level, or {@code null} if the pet is not found.
	 */
	public PetLevelData getPetLevelData(int petId, int petLevel)
	{
		final PetDataHolder petData = _pets.get(petId);
		if (petData != null)
		{
			final int maxLevel = petData.getMaxLevel();
			if (petLevel > maxLevel)
			{
				return petData.getPetLevelData(maxLevel);
			}
			
			return petData.getPetLevelData(petLevel);
		}
		
		return null;
	}
	
	/**
	 * Retrieves the {@code PetDataHolder} associated with a specific pet ID.<br>
	 * This method looks up the data in the internal cache.<br>
	 * It logs an info message if no data is found for the given ID.
	 * @param petId The unique identifier of the pet to retrieve.
	 * @return The {@code PetDataHolder} object, or {@code null} if it does not exist.
	 */
	public PetDataHolder getPetData(int petId)
	{
		final PetDataHolder data = _pets.get(petId);
		if (data == null)
		{
			LOGGER.info(getClass().getSimpleName() + ": Missing pet data for NPC id: " + petId + ".");
		}
		
		return data;
	}
	
	/**
	 * Retrieves the minimum level required for a specific pet.<br>
	 * This method looks up the pet data using the provided {@code petId}.
	 * @param petId The unique identifier of the pet.
	 * @return The minimum level as an {@code int}.
	 */
	public int getPetMinLevel(int petId)
	{
		return _pets.get(petId).getMinLevel();
	}
	
	/**
	 * Retrieves the item ID associated with a specific NPC.<br>
	 * This method looks up the pet data using the provided {@code npcId}.
	 * @param npcId The unique identifier of the NPC.
	 * @return The integer item ID for the pet.
	 */
	public int getPetItemsByNpc(int npcId)
	{
		return _pets.get(npcId).getItemId();
	}
	
	/**
	 * Checks if a specific NPC can be used as a mount.<br>
	 * This method verifies the {@code npcId} against known mount types.
	 * @param npcId The unique identifier of the NPC to check.
	 * @return {@code true} if the NPC is mountable, otherwise {@code false}.
	 */
	public static boolean isMountable(int npcId)
	{
		return MountType.findByNpcId(npcId) != MountType.NONE;
	}
	
	/**
	 * Retrieves the type of a pet based on its index.<br>
	 * This method searches for a pet holder that matches the provided {@code index}.<br>
	 * If no matching pet is found, it returns {@code 0}.
	 * @param index The unique index to search for.
	 * @return The type of the pet at the given index, or {@code 0} if not found.
	 */
	public int getTypeByIndex(int index)
	{
		final Entry<Integer, PetDataHolder> first = _pets.entrySet().stream().filter(it -> it.getValue().getIndex() == index).findFirst().orElse(null);
		return first == null ? 0 : first.getValue().getType();
	}
	
	/**
	 * Retrieves a specific {@code PetDataHolder} based on evolution criteria.<br>
	 * This method filters pets by their item ID, evolution level, and index.
	 * @param itemId The unique identifier of the item.
	 * @param evolveLevel The current evolution level of the pet.
	 * @param index The specific index used to distinguish between multiple entries.
	 * @return The matching {@code PetDataHolder} or {@code null} if no match is found.
	 */
	public PetDataHolder getPetDataHolderByEvolve(int itemId, EvolveLevel evolveLevel, int index)
	{
		final Optional<Entry<Integer, PetDataHolder>> firstByItem = _pets.entrySet().stream().filter(it -> (it.getValue().getItemId() == itemId) && (it.getValue().getIndex() == index) && (it.getValue().getEvolveLevel() == evolveLevel)).findFirst();
		return firstByItem.map(Entry::getValue).orElse(null);
	}
	
	/**
	 * Retrieves a {@code PetDataHolder} based on an item ID and evolution level.<br>
	 * This method searches for the first matching pet in the internal data map.
	 * @param itemId The unique identifier of the item.
	 * @param evolveLevel The specific evolution level to filter by.
	 * @return The matching {@code PetDataHolder} or {@code null} if no match is found.
	 */
	public PetDataHolder getPetDataHolderByEvolve(int itemId, EvolveLevel evolveLevel)
	{
		final Optional<Entry<Integer, PetDataHolder>> firstByItem = _pets.entrySet().stream().filter(it -> (it.getValue().getItemId() == itemId) && (it.getValue().getEvolveLevel() == evolveLevel)).findFirst();
		return firstByItem.map(Entry::getValue).orElse(null);
	}
	
	/**
	 * Retrieves a list of {@code PetDataHolder} objects based on an item ID and evolution level.<br>
	 * This method filters all loaded pets to find matches for the specific criteria.
	 * @param itemId The unique identifier of the item.
	 * @param evolveLevel The required evolution level.
	 * @return A {@code List} containing the matching {@code PetDataHolder} objects.
	 */
	public List<PetDataHolder> getPetDataHoldersByEvolve(int itemId, EvolveLevel evolveLevel)
	{
		return _pets.values().stream().filter(petData -> (petData.getItemId() == itemId) && (petData.getEvolveLevel() == evolveLevel)).toList();
	}
	
	/**
	 * Updates the name of a specific pet.<br>
	 * This method stores the new {@code String} name associated with the provided {@code objectId}.
	 * @param objectId The unique identifier for the pet.
	 * @param name The new name to assign to the pet.
	 */
	public void setPetName(int objectId, String name)
	{
		_petNames.put(objectId, name);
	}
	
	/**
	 * Retrieves the name of a pet based on its unique identifier.<br>
	 * Returns a default value if no name is found for the given {@code objectId}.
	 * @param objectId The unique ID of the pet object.
	 * @return The name of the pet as a {@code String}.
	 */
	public String getPetName(int objectId)
	{
		return _petNames.getOrDefault(objectId, "No name");
	}
	
	/**
	 * Retrieves a formatted string based on the pet name associated with an object ID.<br>
	 * This method looks up the skill information for the pet and returns its details.<br>
	 * If no matching skill is found, it returns an empty string.
	 * @param objectId The unique identifier of the object to look up.
	 * @return A formatted string containing the skill ID, level, and name ID, or an empty string if not found.
	 */
	public String getNameByItemObjectId(int objectId)
	{
		final String name = getPetName(objectId);
		final SkillHolder type = PetTypeData.getInstance().getSkillByName(name);
		if (type == null)
		{
			return "";
		}
		
		return type.getSkillId() + ";" + type.getSkillLevel() + ";" + PetTypeData.getInstance().getIdByName(name);
	}
	
	/**
	 * Provides the singleton instance of {@code PetData}.<br>
	 * Use this method to access the global pet data manager.
	 * @return The singleton instance of {@code PetData}.
	 */
	public static PetData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final PetData INSTANCE = new PetData();
	}
}
