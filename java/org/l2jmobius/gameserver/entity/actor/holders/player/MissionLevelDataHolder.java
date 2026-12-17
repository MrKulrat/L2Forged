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

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.data.holders.MissionLevelHolder;
import org.l2jmobius.gameserver.data.xml.MissionLevel;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;

/**
 * This class stores the progress data for a {@code Player} regarding specific mission levels.<br>
 * It tracks which missions have been completed and manages associated player variables.
 * @author Index
 */
public class MissionLevelDataHolder
{
	private int _currentLevel = 0;
	private int _currentEXP = 0;
	private final List<Integer> _collectedNormalRewards = new ArrayList<>();
	private final List<Integer> _collectedKeyRewards = new ArrayList<>();
	private boolean _collectedSpecialReward = false;
	private boolean _collectedBonusReward = false;
	
	/**
	 * @implNote used only for missions where on bonus_reward_by_level_up;
	 * @apiNote store levels of taken bonus reward. If last reward be on 20 on 20, 21, 22... you will be get bonus reward;
	 */
	private final List<Integer> _listOfCollectedBonusRewards = new ArrayList<>();
	
	/**
	 * Creates a new instance of {@code MissionLevelDataHolder}.<br>
	 * This object stores the progress data for a player's mission level.
	 */
	public MissionLevelDataHolder()
	{
	}
	
	/**
	 * Creates a new {@code MissionLevelDataHolder} and populates its fields from a formatted string.<br>
	 * The input string should contain key-value pairs separated by semicolons.<br>
	 * It parses data for current level, experience, rewards, and bonus status.
	 * @param variable A semicolon-separated string containing the mission data to load.
	 */
	public MissionLevelDataHolder(String variable)
	{
		for (String data : variable.split(";"))
		{
			final List<String> values = new ArrayList<>(List.of(data.split(":")));
			final String key = values.get(0);
			values.remove(0);
			if (key.equals("CurrentLevel"))
			{
				_currentLevel = Integer.parseInt(values.get(0));
				continue;
			}
			
			if (key.equals("LevelXP"))
			{
				_currentEXP = Integer.parseInt(values.get(0));
				continue;
			}
			
			if (key.equals("SpecialReward"))
			{
				_collectedSpecialReward = Boolean.parseBoolean(values.get(0));
				continue;
			}
			
			if (key.equals("BonusReward"))
			{
				_collectedBonusReward = Boolean.parseBoolean(values.get(0));
				if (_collectedBonusReward && MissionLevel.getInstance().getMissionBySeason(MissionLevel.getInstance().getCurrentSeason()).getBonusRewardByLevelUp())
				{
					_collectedBonusReward = false;
				}
				continue;
			}
			
			final List<Integer> valuesData = new ArrayList<>();
			final String[] missions = values.isEmpty() ? new String[0] : values.get(0).split(",");
			for (String mission : missions)
			{
				valuesData.add(Integer.parseInt(mission));
			}
			
			if (key.equals("ListOfNormalRewards"))
			{
				_collectedNormalRewards.addAll(valuesData);
				continue;
			}
			
			if (key.equals("ListOfKeyRewards"))
			{
				_collectedKeyRewards.addAll(valuesData);
				continue;
			}
			
			if (key.equals("ListOfBonusRewards"))
			{
				_listOfCollectedBonusRewards.addAll(valuesData);
				if (!_collectedBonusReward && !_listOfCollectedBonusRewards.isEmpty() && !MissionLevel.getInstance().getMissionBySeason(MissionLevel.getInstance().getCurrentSeason()).getBonusRewardByLevelUp())
				{
					_collectedBonusReward = true;
				}
			}
		}
	}
	
	/**
	 * Retrieves all player mission data as a formatted string.<br>
	 * This method combines current level, experience, and reward lists into one string.<br>
	 * The output follows a specific key-value format separated by semicolons.
	 * @return A {@code String} containing the serialized mission information.
	 */
	public String getVariablesFromInfo()
	{
		StringBuilder sb = new StringBuilder();
		
		// CurrentLevel:5;LevelXP:10;ListOfBaseRewards:2,19,20;ListOfKeyRewards:;SpecialRewards:;BonusRewards:;ListOfBonusRewards:;
		sb.append("CurrentLevel").append(':').append(_currentLevel).append(';');
		sb.append("LevelXP").append(':').append(_currentEXP).append(';');
		sb.append("ListOfNormalRewards").append(':');
		sb.append(getStringFromList(_collectedNormalRewards));
		sb.append(';');
		sb.append("ListOfKeyRewards").append(':');
		sb.append(getStringFromList(_collectedKeyRewards));
		sb.append(';');
		sb.append("SpecialReward").append(':');
		sb.append(_collectedSpecialReward);
		sb.append(';');
		sb.append("BonusReward").append(':');
		sb.append(_collectedBonusReward);
		sb.append(';');
		sb.append("ListOfBonusRewards").append(':');
		sb.append(getStringFromList(_listOfCollectedBonusRewards));
		sb.append(';');
		return sb.toString();
	}
	
	/**
	 * Converts a list of integers into a comma-separated string.<br>
	 * This method joins each {@code Integer} in the provided {@code List} with a comma.<br>
	 * It ensures that no trailing comma is added to the final result.
	 * @param list The {@code List} of integers to convert.
	 * @return A {@code String} containing the joined values.
	 */
	private String getStringFromList(List<Integer> list)
	{
		final StringBuilder sb = new StringBuilder();
		for (int value : list)
		{
			sb.append(value);
			if (list.lastIndexOf(value) == (list.size() - 1))
			{
				break;
			}
			
			sb.append(',');
		}
		
		return sb.toString();
	}
	
	/**
	 * This method saves the current mission progress to the player's variables.<br>
	 * It uses the data from {@code getVariablesFromInfo()} to update the correct key.<br>
	 * The variable key depends on the current season of the {@code MissionLevel}.
	 * @param player The {@code Player} object whose variables will be updated.
	 */
	public void storeInfoInVariable(Player player)
	{
		player.getVariables().set(PlayerVariables.MISSION_LEVEL_PROGRESS + MissionLevel.getInstance().getCurrentSeason(), getVariablesFromInfo());
	}
	
	/**
	 * Updates the player's experience and level based on a given amount.<br>
	 * This method checks if the added {@code exp} is enough to reach the next level.<br>
	 * If the player levels up, the current level increases and the experience resets.<br>
	 * It handles multiple level ups in a single calculation.
	 * @param exp The amount of experience to add.
	 */
	public void calculateEXP(int exp)
	{
		final MissionLevelHolder holder = MissionLevel.getInstance().getMissionBySeason(MissionLevel.getInstance().getCurrentSeason());
		if (getCurrentLevel() >= holder.getMaxLevel())
		{
			return;
		}
		
		int giveEXP = exp;
		while (true)
		{
			try
			{
				// char have 20 exp, for next level 25, you will give 10 exp = 25 - (20 + 10) = -5; 5 going to current EXP and char get level up ;)
				final int currentLevel = getCurrentLevel();
				int takeEXP = holder.getXPForSpecifiedLevel(currentLevel + 1) - (getCurrentEXP() + giveEXP);
				if (takeEXP <= 0)
				{
					giveEXP = Math.abs(takeEXP);
					setCurrentLevel(currentLevel + 1);
					setCurrentEXP(0);
				}
				else
				{
					setCurrentEXP(getCurrentEXP() + giveEXP);
					break;
				}
			}
			catch (NullPointerException e)
			{
				break;
			}
		}
	}
	
	/**
	 * Retrieves the current level of the mission.<br>
	 * This value is stored in the {@code _currentLevel} field.
	 * @return The current mission level as an {@code int}.
	 */
	public int getCurrentLevel()
	{
		return _currentLevel;
	}
	
	/**
	 * Updates the player's current mission level.<br>
	 * This method sets the {@code _currentLevel} field to a new value.
	 * @param currentLevel The new level to assign to the player.
	 */
	public void setCurrentLevel(int currentLevel)
	{
		_currentLevel = currentLevel;
	}
	
	/**
	 * Retrieves the current experience points.<br>
	 * This value is stored in the {@code _currentEXP} field.
	 * @return The current amount of experience as an {@code int}.
	 */
	public int getCurrentEXP()
	{
		return _currentEXP;
	}
	
	/**
	 * Updates the current experience points for the mission.<br>
	 * This method sets the {@code _currentEXP} field to a new value.
	 * @param currentEXP The new amount of experience to set.
	 */
	public void setCurrentEXP(int currentEXP)
	{
		_currentEXP = currentEXP;
	}
	
	/**
	 * Retrieves the list of normal rewards collected by the player.<br>
	 * This method returns all reward positions stored in the internal list.
	 * @return a {@code List<Integer>} containing the collected normal rewards.
	 */
	public List<Integer> getCollectedNormalRewards()
	{
		return _collectedNormalRewards;
	}
	
	/**
	 * Adds a reward position to the list of collected normal rewards.<br>
	 * This updates the internal state for the {@code MissionLevelDataHolder}.
	 * @param pos The position value to add.
	 */
	public void addToCollectedNormalRewards(int pos)
	{
		_collectedNormalRewards.add(pos);
	}
	
	/**
	 * Retrieves the list of rewards collected using keys.<br>
	 * This method returns all key-based rewards for the current mission level.
	 * @return a {@code List<Integer>} containing the collected key rewards.
	 */
	public List<Integer> getCollectedKeyRewards()
	{
		return _collectedKeyRewards;
	}
	
	/**
	 * Adds a specific reward position to the list of collected key rewards.<br>
	 * This method updates the internal state for mission progress.
	 * @param pos The position value to add to the collection.
	 */
	public void addToCollectedKeyReward(int pos)
	{
		_collectedKeyRewards.add(pos);
	}
	
	/**
	 * Checks if the special reward has been collected.<br>
	 * This method returns the current status of the special reward.
	 * @return {@code true} if the reward was collected, {@code false} otherwise.
	 */
	public boolean getCollectedSpecialReward()
	{
		return _collectedSpecialReward;
	}
	
	/**
	 * Updates the status of the special reward.<br>
	 * This method sets whether the player has received a special reward.
	 * @param collectedSpecialReward The new status to set for the special reward.
	 */
	public void setCollectedSpecialReward(boolean collectedSpecialReward)
	{
		_collectedSpecialReward = collectedSpecialReward;
	}
	
	/**
	 * Checks if the player has collected a bonus reward.<br>
	 * This is used for missions that grant rewards based on level progression.
	 * @return {@code true} if the bonus reward was collected, {@code false} otherwise.
	 */
	public boolean getCollectedBonusReward()
	{
		return _collectedBonusReward;
	}
	
	/**
	 * Updates the status of the bonus reward.<br>
	 * This method sets whether a player has received a bonus reward.
	 * @param collectedBonusReward The new status to set as {@code true} or {@code false}.
	 */
	public void setCollectedBonusReward(boolean collectedBonusReward)
	{
		_collectedBonusReward = collectedBonusReward;
	}
	
	/**
	 * Retrieves the list of levels where bonus rewards were collected.<br>
	 * This is used for missions that grant bonuses based on level progression.
	 * @return a {@code List<Integer>} containing the collected bonus reward levels.
	 */
	public List<Integer> getListOfCollectedBonusRewards()
	{
		return _listOfCollectedBonusRewards;
	}
	
	/**
	 * Adds a specific level to the list of collected bonus rewards.<br>
	 * This method tracks which levels have triggered a bonus reward.
	 * @param pos The level value to add to the collection.
	 */
	public void addToListOfCollectedBonusRewards(int pos)
	{
		_listOfCollectedBonusRewards.add(pos);
	}
}
