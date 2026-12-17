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
package org.l2jmobius.gameserver.entity.item.holders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This class serves as a data container for {@code ElementalSpirit} templates.<br>
 * It stores configuration details used to initialize elemental spirit entities in the game world.
 * @author JoeAlisson
 */
public class ElementalSpiritTemplateHolder
{
	private final byte _type;
	private final byte _stage;
	private final int _npcId;
	private final int _maxCharacteristics;
	private final int _extractItem;
	
	private final Map<Integer, SpiritLevel> _levels;
	private List<ItemHolder> _itemsToEvolve;
	private List<ElementalSpiritAbsorbItemHolder> _absorbItems;
	
	/**
	 * Creates a new instance of {@code ElementalSpiritTemplateHolder}.<br>
	 * This constructor initializes the basic properties of an elemental spirit.
	 * @param type The category or type of the spirit.
	 * @param stage The current evolution stage.
	 * @param npcId The unique identifier for the NPC.
	 * @param extractItem The item ID received upon extraction.
	 * @param maxCharacteristics The maximum number of characteristics allowed.
	 */
	public ElementalSpiritTemplateHolder(byte type, byte stage, int npcId, int extractItem, int maxCharacteristics)
	{
		_type = type;
		_stage = stage;
		_npcId = npcId;
		_extractItem = extractItem;
		_maxCharacteristics = maxCharacteristics;
		_levels = new HashMap<>(10);
	}
	
	/**
	 * Adds new level statistics to the {@code ElementalSpiritTemplateHolder}.<br>
	 * This method stores the attributes for a specific level.
	 * @param level The level number to register.
	 * @param attack The attack value for this level.
	 * @param defense The defense value for this level.
	 * @param criticalRate The critical hit rate for this level.
	 * @param criticalDamage The critical damage amount for this level.
	 * @param maxExperience The maximum experience required for this level.
	 */
	public void addLevelInfo(int level, int attack, int defense, int criticalRate, int criticalDamage, long maxExperience)
	{
		final SpiritLevel spiritLevel = new SpiritLevel();
		spiritLevel.attack = attack;
		spiritLevel.defense = defense;
		spiritLevel.criticalRate = criticalRate;
		spiritLevel.criticalDamage = criticalDamage;
		spiritLevel.maxExperience = maxExperience;
		_levels.put(level, spiritLevel);
	}
	
	/**
	 * Adds a specific item to the evolution requirements.<br>
	 * This method creates a new {@code ItemHolder} and stores it in the internal list.
	 * @param itemId The unique identifier of the item.
	 * @param count The quantity of the item required for evolution.
	 */
	public void addItemToEvolve(Integer itemId, Integer count)
	{
		if (_itemsToEvolve == null)
		{
			_itemsToEvolve = new ArrayList<>(2);
		}
		
		_itemsToEvolve.add(new ItemHolder(itemId, count));
	}
	
	/**
	 * Retrieves the type of the elemental spirit.<br>
	 * This value identifies the specific category of the template.
	 * @return The {@code byte} type of the spirit.
	 */
	public byte getType()
	{
		return _type;
	}
	
	/**
	 * Retrieves the current stage of the elemental spirit.<br>
	 * This value represents the evolution level of the template.
	 * @return The {@code byte} value representing the current stage.
	 */
	public byte getStage()
	{
		return _stage;
	}
	
	/**
	 * Retrieves the unique identifier for the NPC.<br>
	 * This value is used to identify the specific entity type.
	 * @return the {@code int} ID of the NPC.
	 */
	public int getNpcId()
	{
		return _npcId;
	}
	
	/**
	 * Retrieves the maximum experience required for a specific level.<br>
	 * It looks up the {@code SpiritLevel} data associated with the provided level.<br>
	 * If the level does not exist, it returns {@code 0}.
	 * @param level The level to check.
	 * @return The maximum experience value as a {@code long}.
	 */
	public long getMaxExperienceAtLevel(int level)
	{
		final SpiritLevel spiritLevel = _levels.get(level);
		return spiritLevel == null ? 0 : spiritLevel.maxExperience;
	}
	
	/**
	 * Retrieves the highest level reached by this spirit.<br>
	 * It calculates the total number of levels stored in the internal map.
	 * @return The maximum level as an {@code int}.
	 */
	public int getMaxLevel()
	{
		return _levels.size();
	}
	
	/**
	 * Retrieves the attack value for a specific level.<br>
	 * This method looks up the {@code SpiritLevel} data associated with the provided level.
	 * @param level The level to check.
	 * @return The attack value as an {@code int}.
	 */
	public int getAttackAtLevel(int level)
	{
		return _levels.get(level).attack;
	}
	
	/**
	 * Retrieves the defense value for a specific level.<br>
	 * This method looks up the {@code SpiritLevel} data associated with the provided level.
	 * @param level The level to check.
	 * @return The defense value as an {@code int}.
	 */
	public int getDefenseAtLevel(int level)
	{
		return _levels.get(level).defense;
	}
	
	/**
	 * Retrieves the critical rate for a specific level.<br>
	 * This value is stored within the {@code SpiritLevel} data.
	 * @param level The level to check.
	 * @return The critical rate as an {@code int}.
	 */
	public int getCriticalRateAtLevel(int level)
	{
		return _levels.get(level).criticalRate;
	}
	
	/**
	 * Retrieves the critical damage value for a specific level.<br>
	 * This method looks up the data in the internal levels map.
	 * @param level The level to check.
	 * @return The critical damage as an {@code int}.
	 */
	public int getCriticalDamageAtLevel(int level)
	{
		return _levels.get(level).criticalDamage;
	}
	
	/**
	 * Retrieves the maximum number of characteristics allowed.<br>
	 * This value is defined during the initialization of the {@code ElementalSpiritTemplateHolder}.
	 * @return The maximum characteristic count as an {@code int}.
	 */
	public int getMaxCharacteristics()
	{
		return _maxCharacteristics;
	}
	
	/**
	 * Retrieves the list of items required for evolution.<br>
	 * Returns an empty {@code List} if no items are defined.
	 * @return a {@code List} of {@code ItemHolder} objects.
	 */
	public List<ItemHolder> getItemsToEvolve()
	{
		return _itemsToEvolve == null ? Collections.emptyList() : _itemsToEvolve;
	}
	
	/**
	 * Adds a new item to the list of absorbable items.<br>
	 * This method creates an {@code ElementalSpiritAbsorbItemHolder} object.<br>
	 * It stores the specific item and its associated experience value.
	 * @param itemId The unique identifier for the item.
	 * @param experience The amount of experience gained from this item.
	 */
	public void addAbsorbItem(Integer itemId, Integer experience)
	{
		if (_absorbItems == null)
		{
			_absorbItems = new ArrayList<>();
		}
		
		_absorbItems.add(new ElementalSpiritAbsorbItemHolder(itemId, experience));
	}
	
	/**
	 * Retrieves the list of items used for absorption.<br>
	 * Returns an empty list if no items are present.
	 * @return a {@code List} of {@code ElementalSpiritAbsorbItemHolder} objects.
	 */
	public List<ElementalSpiritAbsorbItemHolder> getAbsorbItems()
	{
		return _absorbItems == null ? Collections.emptyList() : _absorbItems;
	}
	
	/**
	 * Retrieves the ID of the item used for extraction.<br>
	 * This value is stored in the {@code _extractItem} field.
	 * @return The unique identifier for the extract item as an {@code int}.
	 */
	public int getExtractItem()
	{
		return _extractItem;
	}
	
	private static class SpiritLevel
	{
		public SpiritLevel()
		{
		}
		
		long maxExperience;
		int criticalDamage;
		int criticalRate;
		int defense;
		int attack;
	}
}
