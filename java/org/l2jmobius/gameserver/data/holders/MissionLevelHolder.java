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

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;

/**
 * This class acts as a data container for mission level information.<br>
 * It stores and manages the progression levels associated with specific missions.<br>
 * It is used by the game server to track player advancement within various tasks.
 * @author Index
 */
public class MissionLevelHolder
{
	private int _maxLevel;
	private final int _bonusLevel;
	private final Map<Integer, Integer> _xpForLevel = new HashMap<>();
	private final Map<Integer, ItemHolder> _normalReward = new HashMap<>();
	private final Map<Integer, ItemHolder> _keyReward = new HashMap<>();
	private final ItemHolder _specialReward;
	private final ItemHolder _bonusReward;
	private final boolean _bonusRewardIsAvailable;
	private final boolean _bonusRewardByLevelUp;
	
	/**
	 * Initializes a new {@code MissionLevelHolder} with specific level and reward data.<br>
	 * This constructor sets up all required maps and rewards for the mission levels.
	 * @param maxLevel The maximum level reachable in this mission.
	 * @param bonusLevel The level at which a bonus is granted.
	 * @param xpForLevel A map containing the experience points required for each level.
	 * @param normalReward A map of items awarded for completing normal levels.
	 * @param keyReward A map of items awarded for completing key levels.
	 * @param specialReward The item granted as a special reward.
	 * @param bonusReward The item granted as a bonus reward.
	 * @param bonusRewardByLevelUp Determines if the bonus is given upon leveling up.
	 * @param bonusRewardIsAvailable Determines if the bonus reward can be claimed.
	 */
	public MissionLevelHolder(int maxLevel, int bonusLevel, Map<Integer, Integer> xpForLevel, Map<Integer, ItemHolder> normalReward, Map<Integer, ItemHolder> keyReward, ItemHolder specialReward, ItemHolder bonusReward, boolean bonusRewardByLevelUp, boolean bonusRewardIsAvailable)
	{
		_maxLevel = maxLevel;
		_bonusLevel = bonusLevel;
		_xpForLevel.putAll(xpForLevel);
		_normalReward.putAll(normalReward);
		_keyReward.putAll(keyReward);
		_specialReward = specialReward;
		_bonusReward = bonusReward;
		_bonusRewardByLevelUp = bonusRewardByLevelUp;
		_bonusRewardIsAvailable = bonusRewardIsAvailable;
	}
	
	/**
	 * Retrieves the maximum level for this mission.<br>
	 * This value is stored in the {@code _maxLevel} field.
	 * @return The maximum level as an {@code int}.
	 */
	public int getMaxLevel()
	{
		return _maxLevel;
	}
	
	/**
	 * Sets the maximum level for this mission.<br>
	 * This updates the {@code _maxLevel} field.
	 * @param maxLevel The new maximum level to set.
	 */
	public void setMaxLevel(int maxLevel)
	{
		_maxLevel = maxLevel;
	}
	
	/**
	 * Retrieves the bonus level for this mission.<br>
	 * This value is used to determine when a bonus reward is granted.
	 * @return The current {@code int} value of the bonus level.
	 */
	public int getBonusLevel()
	{
		return _bonusLevel;
	}
	
	/**
	 * Retrieves the map of experience points required for each level.<br>
	 * The keys represent the level numbers.<br>
	 * The values represent the total experience needed.
	 * @return a {@code Map<Integer, Integer>} containing the experience requirements.
	 */
	public Map<Integer, Integer> getXPForLevel()
	{
		return _xpForLevel;
	}
	
	/**
	 * Retrieves the experience points required for a specific level.<br>
	 * If {@code level} is 0, it returns the value for level 1.
	 * @param level The target level to check.
	 * @return The amount of experience points for that level.
	 */
	public int getXPForSpecifiedLevel(int level)
	{
		return _xpForLevel.get(level == 0 ? level + 1 : level);
	}
	
	/**
	 * Retrieves the map of normal rewards for each level.<br>
	 * The keys represent the level numbers.<br>
	 * The values are {@code ItemHolder} objects.
	 * @return a {@code Map} containing the level and its corresponding {@code ItemHolder}.
	 */
	public Map<Integer, ItemHolder> getNormalRewards()
	{
		return _normalReward;
	}
	
	/**
	 * Retrieves the map of rewards associated with keys.<br>
	 * The map uses level numbers as keys.
	 * @return a {@code Map} containing integer levels and their corresponding {@code ItemHolder} objects.
	 */
	public Map<Integer, ItemHolder> getKeyRewards()
	{
		return _keyReward;
	}
	
	/**
	 * Retrieves the special reward for this mission level.<br>
	 * This method returns the {@code ItemHolder} associated with the special reward.
	 * @return the {@code ItemHolder} of the special reward.
	 */
	public ItemHolder getSpecialReward()
	{
		return _specialReward;
	}
	
	/**
	 * Retrieves the bonus reward for this mission level.<br>
	 * This method returns the {@code ItemHolder} associated with the bonus.
	 * @return the {@code ItemHolder} of the bonus reward.
	 */
	public ItemHolder getBonusReward()
	{
		return _bonusReward;
	}
	
	/**
	 * Checks if the bonus reward is granted upon leveling up.<br>
	 * This method returns the current status of the level up reward flag.
	 * @return {@code true} if the reward is given on level up, {@code false} otherwise.
	 */
	public boolean getBonusRewardByLevelUp()
	{
		return _bonusRewardByLevelUp;
	}
	
	/**
	 * Checks if the bonus reward is currently available.<br>
	 * This method returns the status of the bonus reward flag.
	 * @return {@code true} if the bonus reward is available, {@code false} otherwise.
	 */
	public boolean getBonusRewardIsAvailable()
	{
		return _bonusRewardIsAvailable;
	}
}
