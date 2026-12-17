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
package org.l2jmobius.gameserver.entity.clan;

import org.l2jmobius.gameserver.entity.clan.enums.ClanRewardType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class represents the bonus rewards granted to a clan.<br>
 * It stores data related to {@code ClanRewardType} such as items or skills.
 * @author UnAfraid
 */
public class ClanRewardBonus
{
	private final ClanRewardType _type;
	private final int _level;
	private final int _requiredAmount;
	private SkillHolder _skillReward;
	
	/**
	 * Creates a new {@code ClanRewardBonus} object.<br>
	 * This constructor initializes the reward type, level, and amount requirements.
	 * @param type The {@code ClanRewardType} of the bonus.
	 * @param level The required level for this bonus.
	 * @param requiredAmount The total amount needed to claim the bonus.
	 */
	public ClanRewardBonus(ClanRewardType type, int level, int requiredAmount)
	{
		_type = type;
		_level = level;
		_requiredAmount = requiredAmount;
	}
	
	/**
	 * Retrieves the type of the clan reward.<br>
	 * This method returns the {@code ClanRewardType} associated with this bonus.
	 * @return the {@code ClanRewardType} of the reward.
	 */
	public ClanRewardType getType()
	{
		return _type;
	}
	
	/**
	 * Returns the level associated with this reward.<br>
	 * This value is used to determine when a bonus becomes available.
	 * @return the current level as an {@code int}
	 */
	public int getLevel()
	{
		return _level;
	}
	
	/**
	 * Retrieves the amount required to earn this reward.<br>
	 * This value is defined during the creation of the {@code ClanRewardBonus}.
	 * @return The integer value representing the required amount.
	 */
	public int getRequiredAmount()
	{
		return _requiredAmount;
	}
	
	/**
	 * Retrieves the {@code SkillHolder} associated with this reward.<br>
	 * Returns {@code null} if no skill reward is assigned.
	 * @return The {@code SkillHolder} object for the skill reward.
	 */
	public SkillHolder getSkillReward()
	{
		return _skillReward;
	}
	
	/**
	 * Sets the {@code SkillHolder} for this reward.<br>
	 * This method assigns a specific skill to the bonus.
	 * @param skillReward The {@code SkillHolder} to be assigned.
	 */
	public void setSkillReward(SkillHolder skillReward)
	{
		_skillReward = skillReward;
	}
}
