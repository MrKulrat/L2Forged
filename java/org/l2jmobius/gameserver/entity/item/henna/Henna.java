/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.entity.item.henna;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.BaseStat;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Represents the {@code Henna} item object in the game.<br>
 * This class handles the logic and properties associated with henna items.
 * @author Zoey76
 */
public class Henna
{
	private final int _dyeId;
	private final int _dyeItemId;
	private final int _patternLevel;
	private final Map<BaseStat, Integer> _baseStats = new EnumMap<>(BaseStat.class);
	private final int _wearFee;
	private final int _l2CoinFee;
	private final int _wearCount;
	private final int _l2CancelCoinFee;
	private final int _cancelFee;
	private final int _cancelCount;
	private final int _duration;
	private final List<Skill> _skills;
	private final Set<Integer> _wearClass;
	
	/**
	 * Creates a new {@code Henna} instance using the provided data.<br>
	 * This constructor initializes all internal fields from a {@code StatSet}.<br>
	 * It sets values for dyes, stats, fees, and durations.
	 * @param set The {@code StatSet} containing the configuration data.
	 */
	public Henna(StatSet set)
	{
		_dyeId = set.getInt("dyeId");
		_dyeItemId = set.getInt("dyeItemId");
		_patternLevel = set.getInt("patternLevel", -1);
		_baseStats.put(BaseStat.STR, set.getInt("str", 0));
		_baseStats.put(BaseStat.CON, set.getInt("con", 0));
		_baseStats.put(BaseStat.DEX, set.getInt("dex", 0));
		_baseStats.put(BaseStat.INT, set.getInt("int", 0));
		_baseStats.put(BaseStat.MEN, set.getInt("men", 0));
		_baseStats.put(BaseStat.WIT, set.getInt("wit", 0));
		_wearFee = set.getInt("wear_fee");
		_l2CoinFee = set.getInt("l2coin_fee", 0);
		_wearCount = set.getInt("wear_count");
		_cancelFee = set.getInt("cancel_fee");
		_l2CancelCoinFee = set.getInt("cancel_l2coin_fee", 0);
		_cancelCount = set.getInt("cancel_count");
		_duration = set.getInt("duration", -1);
		_skills = new ArrayList<>();
		_wearClass = new HashSet<>();
	}
	
	/**
	 * Retrieves the unique identifier for the dye.<br>
	 * This value is used to identify which specific dye is being applied.
	 * @return The {@code int} ID of the dye.
	 */
	public int getDyeId()
	{
		return _dyeId;
	}
	
	/**
	 * Returns the unique identifier for the dye item.<br>
	 * This value corresponds to the {@code _dyeItemId} field.
	 * @return The ID of the dye item as an {@code int}.
	 */
	public int getDyeItemId()
	{
		return _dyeItemId;
	}
	
	/**
	 * Retrieves the value of a specific base statistic.<br>
	 * It checks if the {@code BaseStat} exists in the internal map.<br>
	 * If the stat is not found, it returns {@code 0}.
	 * @param stat The {@code BaseStat} type to look up.
	 * @return The integer value of the requested statistic.
	 */
	public int getBaseStats(BaseStat stat)
	{
		return !_baseStats.containsKey(stat) ? 0 : _baseStats.get(stat).intValue();
	}
	
	/**
	 * Retrieves the map of base statistics for this {@code Henna}.<br>
	 * Each {@code BaseStat} is mapped to its corresponding integer value.
	 * @return a {@code Map} containing all {@code BaseStat} entries.
	 */
	public Map<BaseStat, Integer> getBaseStats()
	{
		return _baseStats;
	}
	
	/**
	 * Returns the cost to wear this {@code Henna}.<br>
	 * This value represents the fee in currency.
	 * @return The amount of the wear fee.
	 */
	public int getWearFee()
	{
		return _wearFee;
	}
	
	/**
	 * Retrieves the cost in {@code L2Coin} required to use this item.<br>
	 * This value is stored as an integer.
	 * @return The amount of {@code L2Coin} needed.
	 */
	public int getL2CoinFee()
	{
		return _l2CoinFee;
	}
	
	/**
	 * Returns the total number of times this item can be worn.<br>
	 * This value is retrieved from the internal {@code _wearCount} field.
	 * @return The maximum wear count as an {@code int}.
	 */
	public int getWearCount()
	{
		return _wearCount;
	}
	
	/**
	 * Returns the cost to cancel this {@code Henna}.<br>
	 * This value is stored in the internal fee variable.
	 * @return The cancellation fee as an {@code int}.
	 */
	public int getCancelFee()
	{
		return _cancelFee;
	}
	
	/**
	 * Retrieves the fee in {@code L2Coin} required to cancel a Henna.<br>
	 * This value is stored in the internal field {@code _l2CancelCoinFee}.
	 * @return The amount of {@code L2Coin} needed for cancellation.
	 */
	public int getCancelL2CoinFee()
	{
		return _l2CancelCoinFee;
	}
	
	/**
	 * Retrieves the number of times this {@code Henna} has been cancelled.<br>
	 * This value is used to track usage limits.
	 * @return The current cancel count as an {@code int}.
	 */
	public int getCancelCount()
	{
		return _cancelCount;
	}
	
	/**
	 * Retrieves the duration of the henna effect.<br>
	 * This value represents how long the effect lasts.
	 * @return The total duration as an {@code int}.
	 */
	public int getDuration()
	{
		return _duration;
	}
	
	/**
	 * Adds a list of skills to the current {@code Henna} object.<br>
	 * This method updates the internal skill collection.
	 * @param skillList The list of {@code Skill} objects to add.
	 */
	public void setSkills(List<Skill> skillList)
	{
		_skills.addAll(skillList);
	}
	
	/**
	 * Retrieves the list of skills associated with this {@code Henna}.<br>
	 * This method returns all active skills provided to the object.
	 * @return a {@code List} containing all {@code Skill} objects.
	 */
	public List<Skill> getSkills()
	{
		return _skills;
	}
	
	/**
	 * Retrieves the set of allowed classes for this {@code Henna}.<br>
	 * This list determines which character classes can wear the item.
	 * @return a {@code Set} of {@code Integer} IDs representing the allowed classes.
	 */
	public Set<Integer> getAllowedWearClass()
	{
		return _wearClass;
	}
	
	/**
	 * Checks if the {@code Player} is allowed to wear this item.<br>
	 * It returns {@code true} if all classes are allowed or if the player's class level is in the allowed set.
	 * @param player The {@code Player} object to check.
	 * @return {@code true} if the player can wear the item, {@code false} otherwise.
	 */
	public boolean isAllowedClass(Player player)
	{
		return _wearClass.isEmpty() || _wearClass.contains(player.getPlayerClass().level());
	}
	
	/**
	 * Updates the list of allowed wear classes.<br>
	 * This method adds all IDs from the provided list to the internal set.
	 * @param wearClassIds The list of {@code Integer} IDs to add.
	 */
	public void setWearClassIds(List<Integer> wearClassIds)
	{
		_wearClass.addAll(wearClassIds);
	}
	
	/**
	 * Retrieves the current pattern level of the {@code Henna}.<br>
	 * This value represents the complexity or tier of the design.
	 * @return The integer value of the pattern level.
	 */
	public int getPatternLevel()
	{
		return _patternLevel;
	}
}
