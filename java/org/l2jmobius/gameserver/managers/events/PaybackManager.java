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
package org.l2jmobius.gameserver.managers.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.holders.ItemChanceHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Manages the logic for rewarding players with items or currency based on specific events.<br>
 * This class handles the distribution of rewards to {@code Player} entities.<br>
 * It ensures that payback mechanics are processed consistently across the game server.
 */
public class PaybackManager
{
	private static final Logger LOGGER = Logger.getLogger(PaybackManager.class.getName());
	
	private int _coinID;
	private int _minLevel;
	private int _maxLevel;
	private final List<Long> _multisells = new ArrayList<>();
	private long _endTime;
	private final ConcurrentHashMap<Integer, PaybackManagerHolder> _rewards = new ConcurrentHashMap<>();
	private final Map<String, Map<String, String>> _local = new HashMap<>();
	private final Map<Integer, StatSet> _playerProgress = new HashMap<>();
	private static final String GOLDEN_WHEEL_VAR = "GOLDEN_WHEEL_VAR";
	
	/**
	 * Initializes a new instance of the {@code PaybackManager} class.<br>
	 * This constructor sets up the default state for managing payback rewards.
	 */
	protected PaybackManager()
	{
	}
	
	/**
	 * Initializes the {@code PaybackManager}.<br>
	 * This method prepares the internal reward data.<br>
	 * It logs the total number of loaded rewards to the logger.
	 */
	public void init()
	{
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _rewards.size() + " rewards.");
	}
	
	/**
	 * Retrieves the unique identifier for the coin.<br>
	 * This value is used to identify which specific coin type is associated with this manager.
	 * @return The {@code int} ID of the coin.
	 */
	public int getCoinID()
	{
		return _coinID;
	}
	
	/**
	 * Sets the unique identifier for the coin.<br>
	 * This value is used to identify which coin type this manager handles.
	 * @param coinID The {@code int} ID of the coin to set.
	 */
	public void setCoinID(int coinID)
	{
		_coinID = coinID;
	}
	
	/**
	 * Retrieves the minimum level required for this manager.
	 * @return the current {@code minLevel} value.
	 */
	public int getMinLevel()
	{
		return _minLevel;
	}
	
	/**
	 * Sets the minimum level required for this manager.<br>
	 * This value is used to filter eligible players.
	 * @param minLevel The minimum level requirement.
	 */
	public void setMinLevel(int minLevel)
	{
		_minLevel = minLevel;
	}
	
	/**
	 * Retrieves the maximum level allowed for this manager.<br>
	 * This value is used to determine if a player meets the requirements.
	 * @return The current {@code int} value of the maximum level.
	 */
	public int getMaxLevel()
	{
		return _maxLevel;
	}
	
	/**
	 * Sets the maximum level allowed for this manager.<br>
	 * This value determines the upper limit of the level range.
	 * @param maxLevel The maximum level to set.
	 */
	public void setMaxLevel(int maxLevel)
	{
		_maxLevel = maxLevel;
	}
	
	/**
	 * Retrieves the collection of rewards.<br>
	 * This map links unique identifiers to their respective {@code PaybackManagerHolder} objects.
	 * @return a {@code ConcurrentHashMap} containing all reward holders.
	 */
	public ConcurrentHashMap<Integer, PaybackManagerHolder> getRewards()
	{
		return _rewards;
	}
	
	/**
	 * Retrieves a specific reward holder from the rewards map.<br>
	 * This method looks up the data using the provided unique identifier.
	 * @param id The unique ID of the reward to retrieve.
	 * @return The {@code PaybackManagerHolder} associated with the given {@code id}, or {@code null} if not found.
	 */
	public PaybackManagerHolder getRewardsById(int id)
	{
		return _rewards.get(id);
	}
	
	/**
	 * Adds a set of rewards to a specific holder.<br>
	 * This method creates a new {@code PaybackManagerHolder} and stores it in the internal map.
	 * @param id The unique identifier for the reward holder.
	 * @param count The quantity associated with these rewards.
	 * @param rewards A list of {@code ItemChanceHolder} objects to be included.
	 */
	public void addRewardsToHolder(int id, long count, List<ItemChanceHolder> rewards)
	{
		_rewards.put(id, new PaybackManagerHolder(rewards, count));
	}
	
	/**
	 * Retrieves the list of multisell identifiers.<br>
	 * This method returns all IDs currently stored in the {@code _multisells} list.
	 * @return a {@code List<Long>} containing the multisell IDs.
	 */
	public List<Long> getMultisells()
	{
		return _multisells;
	}
	
	/**
	 * Adds a list of IDs to the internal multisell collection.<br>
	 * This method updates the {@code _multisells} list with all elements provided in the input.
	 * @param ids The {@code List<Long>} containing the IDs to be added.
	 */
	public void addToMultisells(List<Long> ids)
	{
		_multisells.addAll(ids);
	}
	
	/**
	 * Retrieves the end time of the event.<br>
	 * The value is returned as a {@code long}.
	 * @return The current end time.
	 */
	public long getEndTime()
	{
		return _endTime;
	}
	
	/**
	 * Sets the expiration time for this event.<br>
	 * The value is stored in the {@code _endTime} field.
	 * @param endTime The timestamp when the event will end.
	 */
	public void setEndTime(long endTime)
	{
		_endTime = endTime;
	}
	
	/**
	 * Resets the internal fields of the {@code PaybackManager}.<br>
	 * This method restores default values for {@code _coinID}, {@code _minLevel}, and {@code _maxLevel}.<br>
	 * It also clears the {@code _multisells} list and the {@code _rewards} map.
	 */
	public void resetField()
	{
		_coinID = 94834;
		_minLevel = 1;
		_maxLevel = -1;
		_multisells.clear();
		_rewards.clear();
	}
	
	/**
	 * Adds a localized string to the internal storage.<br>
	 * This method maps a specific message type to a language code.
	 * @param lang The language identifier for the string.
	 * @param type The category or key for the message.
	 * @param message The actual text content to store.
	 */
	public void addLocalString(String lang, String type, String message)
	{
		_local.putIfAbsent(lang, null);
		final Map<String, String> strings = _local.get(lang) == null ? new HashMap<>() : _local.get(lang);
		strings.put(type, message);
		_local.replace(lang, strings);
	}
	
	/**
	 * Retrieves the local strings for a specific language.<br>
	 * This method returns the map of messages associated with the provided {@code lang}.<br>
	 * It returns {@code null} if the requested language is not found.
	 * @param lang The language code to look up.
	 * @return A {@code Map} containing the local strings, or {@code null} if not found.
	 */
	public Map<String, String> getLocalString(String lang)
	{
		if (!_local.isEmpty() && !_local.containsKey(lang))
		{
			return null;
		}
		
		return _local.get(lang);
	}
	
	/**
	 * Retrieves the amount of progress a player has consumed for a specific object.<br>
	 * It looks up the {@code StatSet} associated with the provided {@code objectID}.<br>
	 * If no progress exists, it returns {@code 0}.
	 * @param objectID The unique identifier for the object or mission.
	 * @return The total amount of consumed progress as a {@code long}.
	 */
	public long getPlayerConsumedProgress(int objectID)
	{
		final StatSet set = _playerProgress.get(objectID);
		return set == null ? 0 : set.getInt("CONSUMED_COINS", 0);
	}
	
	/**
	 * Updates the amount of coins a player has consumed for a specific object.<br>
	 * This method modifies the {@code CONSUMED_COINS} value in the progress map.<br>
	 * If the {@code objectID} does not exist, no changes are made.
	 * @param objectID The unique identifier for the object or mission.
	 * @param newValue The new amount of consumed coins to set.
	 */
	public void changePlayerConsumedProgress(int objectID, long newValue)
	{
		if (_playerProgress.get(objectID) == null)
		{
			return;
		}
		
		final StatSet set = _playerProgress.get(objectID);
		set.remove("CONSUMED_COINS");
		set.set("CONSUMED_COINS", newValue);
		_playerProgress.replace(objectID, set);
	}
	
	/**
	 * Retrieves the list of progress values for a specific player mission.<br>
	 * This method looks up the {@code StatSet} associated with the provided {@code objectID}.<br>
	 * It returns the integers stored under the {@code MISSION_PROGRESS} key.
	 * @param objectID The unique identifier for the player's progress data.
	 * @return A {@code List<Integer>} containing the mission progress values.
	 */
	public List<Integer> getPlayerMissionProgress(int objectID)
	{
		return _playerProgress.get(objectID).getIntegerList("MISSION_PROGRESS");
	}
	
	/**
	 * Updates the progress status for a specific mission.<br>
	 * This method modifies the {@code MISSION_PROGRESS} list for a player.<br>
	 * It only works if the player already has an entry in the progress map.
	 * @param objectID The unique identifier of the player or object.
	 * @param missionID The specific ID of the mission to update.
	 * @param status The new status value to assign to the mission.
	 */
	public void changeMissionProgress(int objectID, int missionID, int status)
	{
		if (_playerProgress.get(objectID) == null)
		{
			return;
		}
		
		final List<Integer> currentProgress = _playerProgress.get(objectID).getIntegerList("MISSION_PROGRESS");
		currentProgress.set(missionID, status);
		_playerProgress.get(objectID).setIntegerList("MISSION_PROGRESS", currentProgress);
	}
	
	/**
	 * Saves the current progress of a {@code Player}.<br>
	 * This method updates the {@code GOLDEN_WHEEL_VAR} in the player's variables.
	 * @param player The {@code Player} whose progress needs to be saved.
	 */
	public void storePlayerProgress(Player player)
	{
		player.getVariables().set(GOLDEN_WHEEL_VAR, getStringVariable(_playerProgress.get(player.getObjectId())));
	}
	
	/**
	 * Retrieves a formatted string containing mission and coin progress.<br>
	 * This method combines the {@code MISSION_PROGRESS} and {@code CONSUMED_COINS} values.
	 * @param progress The {@code StatSet} object containing the player's current statistics.
	 * @return A formatted {@code String} representing the combined progress data.
	 */
	private String getStringVariable(StatSet progress)
	{
		final StringBuilder returnString = new StringBuilder();
		returnString.append("MISSION_PROGRESS").append('=').append('[').append(progress.getString("MISSION_PROGRESS")).append(']');
		returnString.append(':');
		returnString.append("CONSUMED_COINS").append('=').append(progress.getLong("CONSUMED_COINS"));
		return returnString.toString();
	}
	
	/**
	 * Retrieves a {@code StatSet} based on a formatted variable string.<br>
	 * This method parses the input to extract progress and consumed values.
	 * @param variable The raw string containing mission data and consumed counts.
	 * @return A new {@code StatSet} populated with parsed progress and coin data.
	 */
	private StatSet getStatSetVariable(String variable)
	{
		final String[] splitsVariable = variable.split(":");
		final List<Integer> missionProgress = new ArrayList<>();
		for (String temp : splitsVariable[0].split("=")[1].split(","))
		{
			missionProgress.add(Integer.parseInt(temp.replace("[", "").replace("]", "").replace(" ", "")));
		}
		
		final Long consumed = Long.parseLong(splitsVariable[1].split("=")[1]);
		StatSet returnSet = new StatSet();
		returnSet.set("CONSUMED_COINS", consumed);
		returnSet.setIntegerList("MISSION_PROGRESS", missionProgress);
		return returnSet;
	}
	
	/**
	 * Adds a {@code Player} to the internal progress tracking system.<br>
	 * This method initializes or retrieves the progress data for the player.<br>
	 * It uses the {@code GOLDEN_WHEEL_VAR} variable to identify existing stats.
	 * @param player The {@code Player} object to be added to the list.
	 */
	public void addPlayerToList(Player player)
	{
		final String variable = player.getVariables().getString(GOLDEN_WHEEL_VAR, null);
		final StatSet progress;
		if (variable == null)
		{
			progress = new StatSet();
			progress.set("CONSUMED_COINS", 0);
			List<Integer> temp = new ArrayList<>();
			_rewards.keySet().forEach(_ -> temp.add(0));
			progress.setIntegerList("MISSION_PROGRESS", temp);
		}
		else
		{
			progress = getStatSetVariable(variable);
		}
		
		_playerProgress.put(player.getObjectId(), progress);
	}
	
	/**
	 * Removes a player from the internal progress tracking map.<br>
	 * This method deletes the entry associated with the provided {@code objectID}.
	 * @param objectID The unique identifier of the player to remove.
	 */
	public void removePlayerFromList(int objectID)
	{
		_playerProgress.remove(objectID);
	}
	
	public static class PaybackManagerHolder
	{
		final List<ItemChanceHolder> _rewards;
		final long _count;
		
		public PaybackManagerHolder(List<ItemChanceHolder> rewards, long count)
		{
			_rewards = rewards;
			_count = count;
		}
		
		public List<ItemChanceHolder> getRewards()
		{
			return _rewards;
		}
		
		public long getCount()
		{
			return _count;
		}
	}
	
	/**
	 * Retrieves the singleton instance of the {@code PaybackManager}.<br>
	 * This method provides a global access point to the manager.
	 * @return The single instance of {@code PaybackManager}.
	 */
	public static PaybackManager getInstance()
	{
		return PaybackManager.SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final PaybackManager INSTANCE = new PaybackManager();
	}
}
