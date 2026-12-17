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
package org.l2jmobius.gameserver.managers;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.l2jmobius.gameserver.config.GrandBossConfig;
import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * Manages the logic and state for battles involving the Balok boss.<br>
 * It handles specific mechanics and interactions during these encounters.
 * @author Serenitty, Index
 */
public class BattleWithBalokManager
{
	private final Map<Integer, Integer> _playerPoints = new ConcurrentHashMap<>();
	private boolean _inBattle = false;
	private int _reward = 0;
	private int _globalPoints = 0;
	private int _globalStage = 0;
	private int _globalStatus = 0;
	
	/**
	 * Initializes a new instance of the {@code BattleWithBalokManager}.<br>
	 * This constructor sets up the default state for the battle manager.
	 */
	public BattleWithBalokManager()
	{
	}
	
	/**
	 * Updates the score for a specific player.<br>
	 * The amount of points depends on whether the monster is a scorpion.<br>
	 * If {@code isScorpion} is {@code true}, it grants more points than if it is {@code false}.
	 * @param player The {@code Player} who earned the points.
	 * @param isScorpion A boolean indicating if the monster was a scorpion.
	 */
	public void addPointsForPlayer(Player player, boolean isScorpion)
	{
		final int pointsToAdd = isScorpion ? GrandBossConfig.BALOK_POINTS_PER_MONSTER * 10 : GrandBossConfig.BALOK_POINTS_PER_MONSTER;
		final int objectId = player.getObjectId();
		final int currentPoints = _playerPoints.computeIfAbsent(objectId, _ -> 0);
		int sum = pointsToAdd + currentPoints;
		_playerPoints.put(objectId, sum);
	}
	
	/**
	 * Retrieves the highest scoring players from the battle.<br>
	 * The results are sorted by points in descending order.
	 * @param count The number of top players to return.
	 * @return A {@code Map<Integer, Integer>} containing player IDs and their scores.
	 */
	public Map<Integer, Integer> getTopPlayers(int count)
	{
		return _playerPoints.entrySet().stream().sorted(Entry.comparingByValue(Comparator.reverseOrder())).limit(count).collect(Collectors.toMap(Entry::getKey, Entry::getValue, (e1, _) -> e1, LinkedHashMap::new));
	}
	
	/**
	 * Retrieves the current rank of a specific player.<br>
	 * This method calculates the position based on total points earned.<br>
	 * If the player has no recorded points, it returns {@code 0}.
	 * @param player The {@code Player} object to check.
	 * @return The numerical rank of the player starting from {@code 1}.
	 */
	public int getPlayerRank(Player player)
	{
		final int objectId = player.getObjectId();
		if (!_playerPoints.containsKey(objectId))
		{
			return 0;
		}
		
		final Map<Integer, Integer> sorted = _playerPoints.entrySet().stream().sorted(Entry.comparingByValue(Comparator.reverseOrder())).collect(Collectors.toMap(Entry::getKey, Entry::getValue, (e1, _) -> e1, LinkedHashMap::new));
		return sorted.keySet().stream().toList().indexOf(objectId) + 1;
	}
	
	/**
	 * Retrieves the current monster points for a specific player.<br>
	 * If the player has no points, it returns {@code 0}.
	 * @param player The {@code Player} object to check.
	 * @return The total number of monster points earned by the player.
	 */
	public int getMonsterPoints(Player player)
	{
		return _playerPoints.computeIfAbsent(player.getObjectId(), _ -> 0);
	}
	
	/**
	 * Retrieves the current reward amount.<br>
	 * This value is used to determine what players receive after a battle.
	 * @return The current {@code int} reward value.
	 */
	public int getReward()
	{
		return _reward;
	}
	
	/**
	 * Sets the reward amount for the battle.<br>
	 * This updates the internal {@code _reward} variable.
	 * @param value The new reward value to set.
	 */
	public void setReward(int value)
	{
		_reward = value;
	}
	
	/**
	 * Checks if a battle is currently active.<br>
	 * This method returns the current status of the battle.
	 * @return {@code true} if a battle is in progress, {@code false} otherwise.
	 */
	public boolean getInBattle()
	{
		return _inBattle;
	}
	
	/**
	 * Updates the current battle status.<br>
	 * Sets whether a battle is currently active.
	 * @param value The new status to set. Use {@code true} for active or {@code false} for inactive.
	 */
	public void setInBattle(boolean value)
	{
		_inBattle = value;
	}
	
	/**
	 * Retrieves the total points accumulated globally.<br>
	 * This value represents the sum of all points earned during the current battle.
	 * @return The current {@code int} value of global points.
	 */
	public int getGlobalPoints()
	{
		return _globalPoints;
	}
	
	/**
	 * Updates the total points for the global battle.<br>
	 * This value is used to track progress across all players.
	 * @param value The new point total to set.
	 */
	public void setGlobalPoints(int value)
	{
		_globalPoints = value;
	}
	
	/**
	 * Retrieves the current global stage of the battle.<br>
	 * This value represents the progress made by all players.
	 * @return The current {@code int} value of the global stage.
	 */
	public int getGlobalStage()
	{
		return _globalStage;
	}
	
	/**
	 * Updates the current global stage of the battle.<br>
	 * This value is used to track progress for all players.
	 * @param value The new stage number to set.
	 */
	public void setGlobalStage(int value)
	{
		_globalStage = value;
	}
	
	/**
	 * Retrieves the current global status of the battle.<br>
	 * This value represents the overall state of the event.
	 * @return The current {@code int} value of the global status.
	 */
	public int getGlobalStatus()
	{
		return _globalStatus;
	}
	
	/**
	 * Updates the global status of the battle.<br>
	 * This method sets the {@code _globalStatus} field to a new value.
	 * @param value The new integer value for the global status.
	 */
	public void setGlobalStatus(int value)
	{
		_globalStatus = value;
	}
	
	/**
	 * Retrieves the singleton instance of {@code BattleWithBalokManager}.<br>
	 * This method provides a global access point to the manager.
	 * @return The single instance of {@code BattleWithBalokManager}.
	 */
	public static BattleWithBalokManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final BattleWithBalokManager INSTANCE = new BattleWithBalokManager();
	}
}
