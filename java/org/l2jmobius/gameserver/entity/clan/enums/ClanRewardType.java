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
package org.l2jmobius.gameserver.entity.clan.enums;

import java.util.function.Function;

import org.l2jmobius.gameserver.data.xml.ClanRewardData;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.clan.ClanRewardBonus;

/**
 * Defines the different types of rewards that can be granted to a {@code Clan}.<br>
 * This enumeration is used to categorize various bonuses and items provided by the reward system.
 * @author UnAfraid
 */
public enum ClanRewardType
{
	MEMBERS_ONLINE(0, Clan::getPreviousMaxOnlinePlayers),
	HUNTING_MONSTERS(1, Clan::getPreviousHuntingPoints);
	
	private final int _clientId;
	private final int _mask;
	private final Function<Clan, Integer> _pointsFunction;
	
	/**
	 * Creates a new {@code ClanRewardType} with specific reward logic.<br>
	 * This constructor initializes the internal ID and point calculation function.
	 * @param clientId The unique identifier for this reward type.
	 * @param pointsFunction A {@code Function} used to calculate points from a {@code Clan} object.
	 */
	ClanRewardType(int clientId, Function<Clan, Integer> pointsFunction)
	{
		_clientId = clientId;
		_mask = 1 << clientId;
		_pointsFunction = pointsFunction;
	}
	
	/**
	 * Returns the unique identifier for this reward type.<br>
	 * This value is used to distinguish between different types of rewards.
	 * @return The {@code int} ID of the reward type.
	 */
	public int getClientId()
	{
		return _clientId;
	}
	
	/**
	 * Returns the unique bitmask for this reward type.<br>
	 * This value is used to identify specific rewards in calculations.
	 * @return The integer mask associated with this {@code ClanRewardType}.
	 */
	public int getMask()
	{
		return _mask;
	}
	
	/**
	 * Retrieves the best reward a clan can currently claim.<br>
	 * It checks all rewards for this {@code ClanRewardType}.<br>
	 * The method finds the highest level bonus that meets the required points.
	 * @param clan The {@code Clan} object to check for points.
	 * @return The highest {@code ClanRewardBonus} available, or {@code null} if none are met.
	 */
	public ClanRewardBonus getAvailableBonus(Clan clan)
	{
		ClanRewardBonus availableBonus = null;
		for (ClanRewardBonus bonus : ClanRewardData.getInstance().getClanRewardBonuses(this))
		{
			if (bonus.getRequiredAmount() <= _pointsFunction.apply(clan))
			{
				if ((availableBonus == null) || (availableBonus.getLevel() < bonus.getLevel()))
				{
					availableBonus = bonus;
				}
			}
		}
		
		return availableBonus;
	}
	
	/**
	 * Retrieves the default bitmask for all reward types.<br>
	 * This method combines the masks of every {@code ClanRewardType}.<br>
	 * It is used to identify all possible reward categories.
	 * @return The combined integer mask representing all rewards.
	 */
	public static int getDefaultMask()
	{
		int mask = 0;
		for (ClanRewardType type : values())
		{
			mask |= type.getMask();
		}
		
		return mask;
	}
}
