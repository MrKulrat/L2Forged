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
import java.util.Map;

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
	private final SkillHolder _passiveSkillHolder;
	private final int _raceId;
	private final int _sexId;
	private final int _classId;
	public final List<ItemHolder> _activateCost;
	public final List<ItemHolder> _deactivateCost;
	private final ItemHolder _commission;
	public final List<ActivatableItem> _activatableItems;
	private final Map<Integer, EnchantStage> _enchantStages;
	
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
		this(styleId, name, 0, WeaponType.NONE, null, Collections.emptyList(), activateCost, deactivateCost, null, null, Collections.emptyMap());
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
		this(styleId, name, shiftWeaponId, weaponType, null, Collections.emptyList(), activateCost, deactivateCost, null, null, Collections.emptyMap());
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
		this(styleId, name, 0, WeaponType.NONE, skillHolder, Collections.emptyList(), activateCost, deactivateCost, null, null, Collections.emptyMap());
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
		this(styleId, name, shiftWeaponId, WeaponType.NONE, null, activatableItems, activateCost, deactivateCost, null, null, Collections.emptyMap());
	}
	
	/**
	 * Full constructor supporting all style types, passive effects on receipt, extraction commissions, and enchantment stages.
	 * @param styleId The unique identifier for the style.
	 * @param name The display name of the style.
	 * @param shiftWeaponId The visual ID of the weapon, armor, or headgear used for shifting.
	 * @param weaponType The weapon category when applicable.
	 * @param skillHolder The kill-effect skill holder when applicable.
	 * @param activatableItems Allowed race/sex/class entries for armor or headgear appearances.
	 * @param activateCost Items consumed when registering the style.
	 * @param deactivateCost Items returned to the player when extracting the style.
	 * @param passiveSkillHolder Passive skill granted upon owning the style.
	 * @param commission Fee charged when extracting the style.
	 * @param enchantStages Enchantment levels available for this style.
	 */
	public CharacterStyleDataHolder(int styleId, String name, int shiftWeaponId, WeaponType weaponType, SkillHolder skillHolder, List<ActivatableItem> activatableItems, List<ItemHolder> activateCost, List<ItemHolder> deactivateCost, SkillHolder passiveSkillHolder, ItemHolder commission, Map<Integer, EnchantStage> enchantStages)
	{
		_styleId = styleId;
		_name = name;
		_shiftWeaponId = shiftWeaponId;
		_weaponType = weaponType != null ? weaponType : WeaponType.NONE;
		_armorType = ArmorType.NONE;
		_skillHolder = skillHolder;
		_passiveSkillHolder = passiveSkillHolder;
		_raceId = 0;
		_sexId = 0;
		_classId = 0;
		_activateCost = List.copyOf(activateCost);
		_deactivateCost = List.copyOf(deactivateCost);
		_commission = commission;
		_activatableItems = List.copyOf(activatableItems);
		_enchantStages = enchantStages != null ? Map.copyOf(enchantStages) : Collections.emptyMap();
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
	 * Retrieves the passive skill granted while the player owns this style.
	 * @return the passive {@code SkillHolder}, or {@code null} if none.
	 */
	public SkillHolder getPassiveSkillHolder()
	{
		return _passiveSkillHolder;
	}
	
	/**
	 * Retrieves the extraction commission fee charged when extracting this style.
	 * @return the commission {@code ItemHolder}, or {@code null} if free or default.
	 */
	public ItemHolder getCommission()
	{
		return _commission;
	}
	
	/**
	 * Retrieves all defined enchantment stages keyed by target enchant level.
	 * @return an unmodifiable map of enchant stages.
	 */
	public Map<Integer, EnchantStage> getEnchantStages()
	{
		return _enchantStages;
	}
	
	/**
	 * Retrieves the enchantment stage data for the given target enchant level.
	 * @param level The target enchant level.
	 * @return the matching {@code EnchantStage}, or {@code null} if none.
	 */
	public EnchantStage getEnchantStage(int level)
	{
		return _enchantStages.get(level);
	}
	
	/**
	 * Retrieves the maximum supported enchant level for this style.
	 * @return the maximum enchant level, or {@code 0} if the style cannot be enchanted.
	 */
	public int getMaxEnchantLevel()
	{
		int max = 0;
		for (int lvl : _enchantStages.keySet())
		{
			if (lvl > max)
			{
				max = lvl;
			}
		}
		return max;
	}
	
	public record EnchantStage(int level, int skillId, int skillLevel, double successRate, int feeItemId, long feeItemCount, List<ItemHolder> costItems)
	{
		public EnchantStage
		{
			costItems = List.copyOf(costItems);
		}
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
