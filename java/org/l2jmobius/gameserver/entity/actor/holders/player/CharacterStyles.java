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
package org.l2jmobius.gameserver.entity.actor.holders.player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.gameserver.data.enums.CharacterStyleCategoryType;
import org.l2jmobius.gameserver.data.holders.CharacterStyleDataHolder;
import org.l2jmobius.gameserver.data.xml.CharacterStylesData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;

/**
 * Manages the appearance styles of a {@code Player}.<br>
 * It tracks the registered styles per category and which one is active.<br>
 * The state lives in player variables rather than its own table.
 * @author L2jMobius
 */
public class CharacterStyles
{
	private final Player _player;
	private final Set<Integer> _appliedPassiveSkillIds = ConcurrentHashMap.newKeySet();
	
	/**
	 * Creates a new {@code CharacterStyles} for a specific player.
	 * @param player The {@code Player} object associated with this instance.
	 */
	public CharacterStyles(Player player)
	{
		_player = player;
	}
	
	/**
	 * Updates the list of character styles for a specific category.<br>
	 * This method can either add or remove a style ID from the player's variables.
	 * @param type The {@code CharacterStyleCategoryType} to modify.
	 * @param styleId The unique identifier of the style.
	 * @param favorite Determines if the change applies to favorites or available styles.
	 * @param add Set to {@code true} to add the style, or {@code false} to remove it.
	 */
	public void modify(CharacterStyleCategoryType type, int styleId, boolean favorite, boolean add)
	{
		final String key = (favorite ? PlayerVariables.FAVORITE_CHARACTER_STYLES : PlayerVariables.AVAILABLE_CHARACTER_STYLES) + type;
		final List<Integer> styles = _player.getVariables().getIntegerList(key);
		boolean changed = false;
		if (add)
		{
			if (!styles.contains(styleId))
			{
				styles.add(styleId);
				changed = true;
			}
		}
		else
		{
			for (int i = 0; i < styles.size(); i++)
			{
				if (styles.get(i) == styleId)
				{
					styles.remove(i);
					changed = true;
					break;
				}
			}
		}
		
		if (changed)
		{
			_player.getVariables().setIntegerList(key, styles);
		}
	}
	
	/**
	 * Retrieves the list of favorite character styles for a specific category.
	 * @param type The category type used to identify the style group.
	 * @return A {@code List} of integers representing the favorite styles.
	 */
	public List<Integer> getFavorites(CharacterStyleCategoryType type)
	{
		return _player.getVariables().getIntegerList(PlayerVariables.FAVORITE_CHARACTER_STYLES + type);
	}
	
	/**
	 * Retrieves the current enchant level of a registered style for this player.
	 * @param type The category of the style.
	 * @param styleId The style identifier.
	 * @return The stored enchant level, or {@code 0} if unenchanted.
	 */
	public int getEnchantLevel(CharacterStyleCategoryType type, int styleId)
	{
		return _player.getVariables().getInt(PlayerVariables.CHARACTER_STYLE_ENCHANT + type + "_" + styleId, 0);
	}
	
	/**
	 * Stores the enchant level of a registered style for this player.
	 * @param type The category of the style.
	 * @param styleId The style identifier.
	 * @param level The enchant level to store; values {@code <= 0} clear the variable.
	 */
	public void setEnchantLevel(CharacterStyleCategoryType type, int styleId, int level)
	{
		if (level <= 0)
		{
			clearEnchantLevel(type, styleId);
			return;
		}
		_player.getVariables().set(PlayerVariables.CHARACTER_STYLE_ENCHANT + type + "_" + styleId, level);
	}
	
	/**
	 * Clears the stored enchant level of a style for this player.
	 * @param type The category of the style.
	 * @param styleId The style identifier.
	 */
	public void clearEnchantLevel(CharacterStyleCategoryType type, int styleId)
	{
		_player.getVariables().remove(PlayerVariables.CHARACTER_STYLE_ENCHANT + type + "_" + styleId);
	}
	
	/**
	 * Synchronizes passive skills granted by all registered ornaments (Effect on Receipt), keeping only the highest level per skill ID.
	 */
	public void applyPassiveEffects()
	{
		applyPassiveEffects(true);
	}
	
	/**
	 * Synchronizes passive skills granted by all registered ornaments (Effect on Receipt), keeping only the highest level per skill ID.
	 * @param notify Whether to recalculate stats and send the updated skill list when changes occur.
	 */
	public void applyPassiveEffects(boolean notify)
	{
		final Map<Integer, Integer> desiredSkills = new HashMap<>();
		for (CharacterStyleCategoryType category : CharacterStyleCategoryType.values())
		{
			for (int styleId : getAvailable(category))
			{
				final CharacterStyleDataHolder holder = CharacterStylesData.getInstance().getSpecificStyleByCategoryAndId(category, styleId);
				if (holder == null)
				{
					continue;
				}
				
				final SkillHolder passiveSkill = holder.getPassiveSkillHolder();
				if (passiveSkill != null)
				{
					desiredSkills.merge(passiveSkill.getSkillId(), passiveSkill.getSkillLevel(), Math::max);
				}
				
				final int enchantLevel = getEnchantLevel(category, styleId);
				if (enchantLevel > 0)
				{
					final CharacterStyleDataHolder.EnchantStage stage = holder.getEnchantStage(enchantLevel);
					if ((stage != null) && (stage.skillId() > 0) && (stage.skillLevel() > 0))
					{
						desiredSkills.merge(stage.skillId(), stage.skillLevel(), Math::max);
					}
				}
			}
		}
		
		boolean changed = false;
		for (int appliedSkillId : List.copyOf(_appliedPassiveSkillIds))
		{
			if (!desiredSkills.containsKey(appliedSkillId))
			{
				final Skill existing = _player.getKnownSkill(appliedSkillId);
				if (existing != null)
				{
					_player.removeSkill(existing, false);
					changed = true;
				}
				_appliedPassiveSkillIds.remove(appliedSkillId);
			}
		}
		
		for (Entry<Integer, Integer> entry : desiredSkills.entrySet())
		{
			final int skillId = entry.getKey();
			final int level = entry.getValue();
			final Skill existing = _player.getKnownSkill(skillId);
			if ((existing == null) || (_appliedPassiveSkillIds.contains(skillId) && (existing.getLevel() != level)) || (existing.getLevel() < level))
			{
				final Skill skill = SkillData.getInstance().getSkill(skillId, level);
				if (skill != null)
				{
					_player.addSkill(skill, false);
					_appliedPassiveSkillIds.add(skillId);
					changed = true;
				}
			}
			else if (existing.getLevel() >= level)
			{
				_appliedPassiveSkillIds.add(skillId);
			}
		}
		
		if (changed && notify)
		{
			_player.getStat().recalculateStats(true);
			_player.sendSkillList();
		}
	}
	
	/**
	 * Retrieves the list of available character styles for a specific category.<br>
	 * This method fetches integer values from the player variables based on the provided {@code CharacterStyleCategoryType}.
	 * @param type The category type used to identify the style group.
	 * @return A {@code List} of integers representing the available styles.
	 */
	public List<Integer> getAvailable(CharacterStyleCategoryType type)
	{
		return _player.getVariables().getIntegerList(PlayerVariables.AVAILABLE_CHARACTER_STYLES + type);
	}
	
	/**
	 * Sets the active character style for a specific category.<br>
	 * This method updates the style ID based on the provided category type.<br>
	 * It handles special logic for weapon appearances involving dual inventory slots.
	 * @param type The {@code CharacterStyleCategoryType} to update.
	 * @param styleId The unique identifier for the style to be applied.
	 */
	public void setActive(CharacterStyleCategoryType type, int styleId)
	{
		if (type == CharacterStyleCategoryType.APPEARANCE_WEAPON)
		{
			_player.getVariables().set(PlayerVariables.ACTIVE_CHARACTER_STYLE + type + "_" + _player.getDualInventorySlotPresetId(), styleId);
		}
		else
		{
			_player.getVariables().set(PlayerVariables.ACTIVE_CHARACTER_STYLE + type, styleId);
		}
	}
	
	/**
	 * Retrieves the active character style ID for a specific category and slot.<br>
	 * This method looks up the value from the player's variables.<br>
	 * It returns 0 if no specific style is set.
	 * @param type The {@code CharacterStyleCategoryType} to check.
	 * @param inventorySlot The specific inventory slot index.
	 * @return The integer ID of the active character style.
	 */
	public int getActiveId(CharacterStyleCategoryType type, int inventorySlot)
	{
		int styleId = _player.getVariables().getInt(PlayerVariables.ACTIVE_CHARACTER_STYLE + type + "_" + inventorySlot, 0);
		if (styleId == 0)
		{
			styleId = _player.getVariables().getInt(PlayerVariables.ACTIVE_CHARACTER_STYLE + type, 0);
		}
		
		return styleId;
	}
	
	/**
	 * Retrieves the unique identifier for a character style based on its category.<br>
	 * This method checks the player variables to find the active style ID.<br>
	 * It handles specific logic for dual inventory slots when applicable.
	 * @param type The {@code CharacterStyleCategoryType} to query.
	 * @return The integer ID of the active character style, or 0 if none is found.
	 */
	public int getActiveId(CharacterStyleCategoryType type)
	{
		if (type == CharacterStyleCategoryType.APPEARANCE_WEAPON)
		{
			return _player.getVariables().getInt(PlayerVariables.ACTIVE_CHARACTER_STYLE + type + "_" + _player.getDualInventorySlotPresetId());
		}
		
		return _player.getVariables().getInt(PlayerVariables.ACTIVE_CHARACTER_STYLE + type, 0);
	}
}
