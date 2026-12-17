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
package org.l2jmobius.gameserver.network.serverpackets.dailymission;

import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.holders.MissionLevelHolder;
import org.l2jmobius.gameserver.data.xml.MissionLevel;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.MissionLevelDataHolder;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends a list of rewards to the client for specific mission levels.<br>
 * It is used to inform the player about what they can earn as they progress through daily missions.
 * @author Index
 */
public class ExMissionLevelRewardList extends ServerPacket
{
	private final int _year;
	private final int _month;
	private final int _maxNormalLevel;
	private final MissionLevelHolder _holder;
	private final MissionLevelDataHolder _info;
	private final List<Integer> _collectedNormalRewards;
	private final List<Integer> _collectedKeyRewards;
	private final List<Integer> _collectedBonusRewards;
	
	/**
	 * Creates a new reward list for the current mission season.<br>
	 * This constructor initializes data based on the provided {@code Player}.<br>
	 * It retrieves progress and rewards from the player's mission data.
	 * @param player The {@code Player} whose mission progress will be used.
	 */
	public ExMissionLevelRewardList(Player player)
	{
		final MissionLevel missionData = MissionLevel.getInstance();
		final int currentSeason = missionData.getCurrentSeason();
		final String currentSeasonString = String.valueOf(currentSeason);
		_year = Integer.parseInt(currentSeasonString.substring(0, 4));
		_month = Integer.parseInt(currentSeasonString.substring(4, 6));
		_holder = missionData.getMissionBySeason(currentSeason);
		_maxNormalLevel = _holder.getBonusLevel(); // After normal rewards there will be bonus.
		_info = player.getMissionLevelProgress();
		_collectedNormalRewards = _info.getCollectedNormalRewards();
		_collectedKeyRewards = _info.getCollectedKeyRewards();
		_collectedBonusRewards = _info.getListOfCollectedBonusRewards();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_MISSION_LEVEL_REWARD_LIST.writeId(this, buffer);
		final int currentLevel = _info.getCurrentLevel();
		if (currentLevel == 0)
		{
			buffer.writeInt(1); // 0 -> does not work, -1 -> game crushed
			buffer.writeInt(3); // Type
			buffer.writeInt(-1); // Level
			buffer.writeInt(0); // State
		}
		else
		{
			sendAvailableRewardsList(buffer, _info);
		}
		
		buffer.writeInt(currentLevel); // Level
		buffer.writeInt(getPercent(_info)); // PointPercent
		buffer.writeInt(_year); // SeasonYear
		buffer.writeInt(_month); // SeasonMonth
		buffer.writeInt(getAvailableRewards(_info)); // TotalRewardsAvailable
		if (_holder.getBonusRewardIsAvailable() && _holder.getBonusRewardByLevelUp())
		{
			boolean check = false;
			for (int level = _maxNormalLevel; level <= _holder.getMaxLevel(); level++)
			{
				if ((level <= currentLevel) && !_collectedBonusRewards.contains(level))
				{
					check = true;
					break;
				}
			}
			
			buffer.writeInt(check); // ExtraRewardsAvailable
		}
		else
		{
			if (_holder.getBonusRewardIsAvailable() && _info.getCollectedSpecialReward() && !_info.getCollectedBonusReward())
			{
				buffer.writeInt(1); // ExtraRewardsAvailable
			}
			else
			{
				buffer.writeInt(0); // ExtraRewardsAvailable
			}
		}
		
		buffer.writeInt(0); // RemainSeasonTime / does not work? / not used?
		buffer.writeByte(0); // 464 - AccountLevelJumped
	}
	
	/**
	 * Calculates the number of rewards a player is eligible to claim.<br>
	 * It checks normal, key, and bonus rewards based on the current level.<br>
	 * The method ensures that already collected rewards are not counted twice.
	 * @param info The {@code MissionLevelDataHolder} containing the player's progress.
	 * @return The total count of available rewards as an {@code int}.
	 */
	private int getAvailableRewards(MissionLevelDataHolder info)
	{
		int availableRewards = 0;
		for (int level : _holder.getNormalRewards().keySet())
		{
			if ((level <= info.getCurrentLevel()) && !_collectedNormalRewards.contains(level))
			{
				availableRewards++;
			}
		}
		
		for (int level : _holder.getKeyRewards().keySet())
		{
			if ((level <= info.getCurrentLevel()) && !_collectedKeyRewards.contains(level))
			{
				availableRewards++;
			}
		}
		
		if (_holder.getBonusRewardIsAvailable() && _holder.getBonusRewardByLevelUp() && info.getCollectedSpecialReward())
		{
			final List<Integer> collectedBonusRewards = info.getListOfCollectedBonusRewards();
			for (int level = _maxNormalLevel; level <= _holder.getMaxLevel(); level++)
			{
				if ((level <= info.getCurrentLevel()) && !collectedBonusRewards.contains(level))
				{
					availableRewards++;
					break;
				}
			}
		}
		else if (_holder.getBonusRewardIsAvailable() && _holder.getBonusRewardByLevelUp() && (info.getCurrentLevel() >= _maxNormalLevel))
		{
			availableRewards++;
		}
		else if (_holder.getBonusRewardIsAvailable() && (info.getCurrentLevel() >= _holder.getMaxLevel()) && !info.getCollectedBonusReward() && info.getCollectedSpecialReward())
		{
			availableRewards++;
		}
		else if ((info.getCurrentLevel() >= _holder.getMaxLevel()) && !info.getCollectedBonusReward())
		{
			availableRewards++;
		}
		
		return availableRewards;
	}
	
	/**
	 * Calculates the total number of rewards earned based on the player's current level.<br>
	 * This includes normal, key, and bonus rewards.
	 * @param info The {@code MissionLevelDataHolder} containing the player's progress.
	 * @return The total count of rewards collected.
	 */
	private int getTotalRewards(MissionLevelDataHolder info)
	{
		int totalRewards = 0;
		final int currentLevel = info.getCurrentLevel();
		for (int level : _holder.getNormalRewards().keySet())
		{
			if (level <= currentLevel)
			{
				totalRewards++;
			}
		}
		
		for (int level : _holder.getKeyRewards().keySet())
		{
			if (level <= currentLevel)
			{
				totalRewards++;
			}
		}
		
		final boolean collectedSpecialReward = info.getCollectedSpecialReward();
		final boolean bonusRewardIsAvailable = _holder.getBonusRewardIsAvailable();
		final boolean maxNormalLevelLeqCurrentLevel = (_maxNormalLevel <= currentLevel);
		
		if (_holder.getBonusRewardByLevelUp() && collectedSpecialReward && bonusRewardIsAvailable && (maxNormalLevelLeqCurrentLevel))
		{
			for (int level = _maxNormalLevel; level <= _holder.getMaxLevel(); level++)
			{
				if (level <= currentLevel)
				{
					totalRewards++;
					break;
				}
			}
		}
		else if (collectedSpecialReward && bonusRewardIsAvailable && (maxNormalLevelLeqCurrentLevel))
		{
			totalRewards++;
		}
		else if (maxNormalLevelLeqCurrentLevel)
		{
			totalRewards++;
		}
		
		return totalRewards;
	}
	
	/**
	 * Calculates the completion percentage of the current mission level.<br>
	 * It compares the player's current experience against the required amount.<br>
	 * If the player has reached the maximum level, it returns {@code 100}.
	 * @param info The data holder containing the player's current progress.
	 * @return The completion percentage as an {@code int}.
	 */
	private int getPercent(MissionLevelDataHolder info)
	{
		final int currentLevel = info.getCurrentLevel();
		if (currentLevel >= _holder.getMaxLevel())
		{
			return 100;
		}
		
		return (int) (((double) info.getCurrentEXP() / (double) _holder.getXPForSpecifiedLevel(currentLevel)) * 100.0);
	}
	
	/**
	 * Writes the list of available rewards to the provided buffer.<br>
	 * This method processes normal, key, and bonus rewards based on player progress.<br>
	 * It checks which rewards are unlocked and whether they have been collected.
	 * @param buffer The {@code WriteBuffer} used to store the outgoing packet data.
	 * @param info The {@code MissionLevelDataHolder} containing current player mission stats.
	 */
	private void sendAvailableRewardsList(WriteBuffer buffer, MissionLevelDataHolder info)
	{
		buffer.writeInt(getTotalRewards(info)); // PkMissionLevelReward
		for (int level : _holder.getNormalRewards().keySet())
		{
			if (level <= info.getCurrentLevel())
			{
				buffer.writeInt(1); // Type
				buffer.writeInt(level); // Level
				buffer.writeInt(_collectedNormalRewards.contains(level) ? 2 : 1); // State
			}
		}
		
		for (int level : _holder.getKeyRewards().keySet())
		{
			if (level <= info.getCurrentLevel())
			{
				buffer.writeInt(2); // Type
				buffer.writeInt(level); // Level
				buffer.writeInt(_collectedKeyRewards.contains(level) ? 2 : 1); // State
			}
		}
		
		final boolean collectedSpecialReward = info.getCollectedSpecialReward();
		final boolean bonusRewardIsAvailable = _holder.getBonusRewardIsAvailable();
		final int currentLevel = info.getCurrentLevel();
		
		if (_holder.getBonusRewardByLevelUp() && collectedSpecialReward && bonusRewardIsAvailable && (_maxNormalLevel <= currentLevel))
		{
			buffer.writeInt(3); // Type
			int sendLevel = 0;
			for (int level = _maxNormalLevel; level <= _holder.getMaxLevel(); level++)
			{
				if ((level <= currentLevel) && !_collectedBonusRewards.contains(level))
				{
					sendLevel = level;
					break;
				}
			}
			
			buffer.writeInt(sendLevel == 0 ? _holder.getMaxLevel() : sendLevel); // Level
			buffer.writeInt(2); // State
		}
		else if (collectedSpecialReward && bonusRewardIsAvailable && (_maxNormalLevel <= currentLevel))
		{
			buffer.writeInt(3); // Type
			buffer.writeInt(_holder.getMaxLevel()); // Level
			buffer.writeInt(2); // State
		}
		else if (_maxNormalLevel <= currentLevel)
		{
			buffer.writeInt(3); // Type
			buffer.writeInt(_holder.getMaxLevel()); // Level
			buffer.writeInt(!collectedSpecialReward); // State
		}
	}
}
