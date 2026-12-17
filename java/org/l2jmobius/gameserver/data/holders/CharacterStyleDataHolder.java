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
package org.l2jmobius.gameserver.data.holders;

import java.util.Collections;
import java.util.List;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.item.type.ArmorType;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class acts as a data container for information regarding a character's visual style.<br>
 * It stores specific attributes related to the appearance of a {@code Player}.
 * @author Brado, Galagard
 */
public final class CharacterStyleDataHolder
{
	public final int _styleId;
	public final String _name;
	public final WeaponType _weaponType;
	public final ArmorType _armorType;
	public final int _shiftWeaponId;
	private final SkillHolder _skillHolder;
	private final int _raceId;
	private final int _sexId;
	private final int _classId;
	public final List<ItemHolder> _activateCost;
	public final List<ItemHolder> _deactivateCost;
	public final List<ActivatableItem> _activatableItems;
	
	/**
	 * Creates a new instance of {@code CharacterStyleDataHolder}.<br>
	 * This constructor initializes the style with default values for types and IDs.
	 * @param styleId The unique identifier for the character style.
	 * @param name The display name of the character style.
	 * @param activateCost A list of {@code ItemHolder} objects required to activate the style.
	 * @param deactivateCost A list of {@code ItemHolder} objects required to deactivate the style.
	 */
	public CharacterStyleDataHolder(int styleId, String name, List<ItemHolder> activateCost, List<ItemHolder> deactivateCost)
	{
		_styleId = styleId;
		_name = name;
		_armorType = ArmorType.NONE;
		_shiftWeaponId = 0;
		_skillHolder = null;
		_weaponType = WeaponType.NONE;
		_sexId = 0;
		_raceId = 0;
		_classId = 0;
		_activateCost = List.copyOf(activateCost);
		_deactivateCost = List.copyOf(deactivateCost);
		_activatableItems = Collections.emptyList();
	}
	
	/**
	 * Creates a new instance of {@code CharacterStyleDataHolder}.<br>
	 * This constructor initializes the style with specific weapon and cost data.
	 * @param styleId The unique identifier for the character style.
	 * @param name The display name of the style.
	 * @param shiftWeaponId The ID of the weapon used when shifting.
	 * @param weaponType The category of the primary weapon.
	 * @param activateCost A list of items required to activate the style.
	 * @param deactivateCost A list of items required to deactivate the style.
	 */
	public CharacterStyleDataHolder(int styleId, String name, int shiftWeaponId, WeaponType weaponType, List<ItemHolder> activateCost, List<ItemHolder> deactivateCost)
	{
		_styleId = styleId;
		_name = name;
		_armorType = ArmorType.NONE;
		_shiftWeaponId = shiftWeaponId;
		_skillHolder = null;
		_weaponType = weaponType;
		_sexId = 0;
		_raceId = 0;
		_classId = 0;
		_activateCost = List.copyOf(activateCost);
		_deactivateCost = List.copyOf(deactivateCost);
		_activatableItems = Collections.emptyList();
	}
	
	/**
	 * Creates a new instance of {@code CharacterStyleDataHolder}.<br>
	 * This constructor initializes the style with specific costs and skills.
	 * @param styleId The unique identifier for the character style.
	 * @param name The display name of the character style.
	 * @param skillHolder The {@code SkillHolder} associated with this style.
	 * @param activateCost A list of {@code ItemHolder} objects required to activate the style.
	 * @param deactivateCost A list of {@code ItemHolder} objects required to deactivate the style.
	 */
	public CharacterStyleDataHolder(int styleId, String name, SkillHolder skillHolder, List<ItemHolder> activateCost, List<ItemHolder> deactivateCost)
	{
		_styleId = styleId;
		_name = name;
		_shiftWeaponId = 0;
		_weaponType = WeaponType.NONE;
		_armorType = ArmorType.NONE;
		_skillHolder = skillHolder;
		_sexId = 0;
		_raceId = 0;
		_classId = 0;
		_activateCost = List.copyOf(activateCost);
		_deactivateCost = List.copyOf(deactivateCost);
		_activatableItems = Collections.emptyList();
	}
	
	/**
	 * Creates a new {@code CharacterStyleDataHolder} with specific style details.<br>
	 * This constructor initializes the basic identity and costs for a character style.
	 * @param styleId The unique identifier for the style.
	 * @param name The display name of the style.
	 * @param shiftWeaponId The ID of the weapon used for shifting.
	 * @param activatableItems A list of items that can be activated with this style.
	 * @param activateCost A list of items required to activate the style.
	 * @param deactivateCost A list of items required to deactivate the style.
	 */
	public CharacterStyleDataHolder(int styleId, String name, int shiftWeaponId, List<ActivatableItem> activatableItems, List<ItemHolder> activateCost, List<ItemHolder> deactivateCost)
	{
		_styleId = styleId;
		_name = name;
		_shiftWeaponId = shiftWeaponId;
		_skillHolder = null;
		_weaponType = WeaponType.NONE;
		_armorType = ArmorType.NONE;
		_raceId = 0;
		_sexId = 0;
		_classId = 0;
		_activateCost = List.copyOf(activateCost);
		_deactivateCost = List.copyOf(deactivateCost);
		_activatableItems = List.copyOf(activatableItems);
	}
	
	/**
	 * Retrieves the weapon type associated with this character style.<br>
	 * This method returns the {@code WeaponType} defined in the data holder.
	 * @return the {@code WeaponType} of the character style.
	 */
	public WeaponType getWeaponType()
	{
		return _weaponType;
	}
	
	/**
	 * Retrieves the armor type associated with this character style.
	 * @return the {@code ArmorType} of the style.
	 */
	public ArmorType getArmorType()
	{
		return _armorType;
	}
	
	/**
	 * Retrieves the {@code SkillHolder} associated with this character style.<br>
	 * This object contains specific skill data for the style.
	 * @return the {@code SkillHolder} instance.
	 */
	public SkillHolder getSkillHolder()
	{
		return _skillHolder;
	}
	
	/**
	 * Retrieves the unique identifier for the shift weapon.<br>
	 * This value is used to identify which weapon is associated with this style.
	 * @return The {@code int} ID of the shift weapon.
	 */
	public int getShiftWeaponId()
	{
		return _shiftWeaponId;
	}
	
	/**
	 * Retrieves the unique identifier for this character style.<br>
	 * This value is used to identify the specific style in the system.
	 * @return The {@code int} ID of the character style.
	 */
	public int getStyleId()
	{
		return _styleId;
	}
	
	/**
	 * Retrieves the unique identifier for the race.<br>
	 * This value corresponds to the {@code _raceId} field.
	 * @return The integer ID of the race.
	 */
	public int raceId()
	{
		return _raceId;
	}
	
	/**
	 * Retrieves the unique identifier for the character's sex.<br>
	 * This value is used to determine gender-specific attributes.
	 * @return The {@code int} value of the sex ID.
	 */
	public int sexId()
	{
		return _sexId;
	}
	
	/**
	 * Retrieves the unique identifier for the character class.<br>
	 * This value corresponds to the {@code _classId} field.
	 * @return The integer ID of the character class.
	 */
	public int classId()
	{
		return _classId;
	}
	
	/**
	 * Retrieves the list of items required to activate this style.
	 * @return a {@code List} of {@code ItemHolder} objects representing the activation costs.
	 */
	public List<ItemHolder> getActivateCosts()
	{
		return _activateCost;
	}
	
	/**
	 * Retrieves the list of items required to deactivate a style.<br>
	 * This method returns the {@code _deactivateCost} collection.
	 * @return A {@code List} of {@code ItemHolder} objects representing the costs.
	 */
	public List<ItemHolder> getDeactivateCosts()
	{
		return _deactivateCost;
	}
	
	/**
	 * Checks if a {@code Player} is allowed to use this style.<br>
	 * A style that lists activatable items is offered only to the race, sex and class combinations it names.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the style can be used, {@code false} otherwise.
	 */
	public boolean canUse(Player player)
	{
		if (_activatableItems.isEmpty())
		{
			return true;
		}
		
		final int playerRaceId = player.getRace().ordinal();
		final int playerSexId = player.getAppearance().isFemale() ? 1 : 0;
		final int playerClassId = player.getBaseClass();
		
		for (ActivatableItem item : _activatableItems)
		{
			if ((item.raceId == playerRaceId) && (item.sexId == playerSexId) && (item.classId == playerClassId))
			{
				return true;
			}
		}
		
		return false;
	}
	
	public static class ActivatableItem
	{
		public final int raceId;
		public final int sexId;
		public final int classId;
		
		public ActivatableItem(int raceId, int sexId, int classId)
		{
			this.raceId = raceId;
			this.sexId = sexId;
			this.classId = classId;
		}
	}
	
	/**
	 * Returns a string representation of the {@code CharacterStyleDataHolder}.<br>
	 * This includes the style ID, name, shift weapon ID, and costs.
	 * @return A string describing the current object state.
	 */
	@Override
	public String toString()
	{
		return "Style{id=" + _styleId + ", name='" + _name + '\'' + ", shiftWeaponId=" + _shiftWeaponId + ", activateCost=" + _activateCost + ", deactivateCost=" + _deactivateCost + ", activatableItems=" + _activatableItems + '}';
	}
}
