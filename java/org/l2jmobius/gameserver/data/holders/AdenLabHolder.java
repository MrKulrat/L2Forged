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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.data.enums.AdenLabGameType;

/**
 * This class acts as a data container for {@code AdenLabProgress} game instances.<br>
 * It stores and manages the state of active games within the server.
 * @author SaltyMike
 */
public class AdenLabHolder
{
	private AdenLabGameType _gameType;
	private byte _bossId;
	private byte _pageIndex;
	private byte _cardCount;
	private float _gameSuccessRate; // Needs to be changed to `DOUBLE` if there are more than 7 digits after the decimal point.
	private final Map<Byte, Map<Byte, List<AdenLabStageHolder>>> _options = new HashMap<>(); // <optionIndex, <stageLevel, <holdersList>>>
	
	/**
	 * Creates a new instance of {@code AdenLabHolder}.<br>
	 * This constructor initializes the holder with default values.
	 */
	public AdenLabHolder()
	{
	}
	
	/**
	 * Sets the unique identifier for the boss.<br>
	 * This value is stored in the {@code _bossId} field.
	 * @param bossId The {@code byte} ID of the boss to assign.
	 */
	public void setBossId(byte bossId)
	{
		_bossId = bossId;
	}
	
	/**
	 * Sets the type of the {@code AdenLabGame}.<br>
	 * This updates the internal game type for this holder.
	 * @param gameType The new {@code AdenLabGameType} to assign.
	 */
	public void setGameType(AdenLabGameType gameType)
	{
		_gameType = gameType;
	}
	
	/**
	 * Sets the current page index for the {@code AdenLabHolder}.<br>
	 * If the provided value is less than {@code 0}, it defaults to {@code 0}.
	 * @param pageIndex The new page index to set.
	 */
	public void setPageIndex(byte pageIndex)
	{
		_pageIndex = pageIndex < 0 ? 0 : pageIndex;
	}
	
	/**
	 * Sets the success rate for the game.<br>
	 * This method ensures the value is not less than {@code 0}.<br>
	 * If a negative value is provided, it defaults to {@code 0f}.
	 * @param value The success rate to set.
	 */
	public void setGameSuccessRate(float value)
	{
		_gameSuccessRate = value < 0 ? 0f : value;
	}
	
	/**
	 * Sets the number of cards for the {@code AdenLabHolder}.<br>
	 * If the provided value is less than {@code 0}, it defaults to {@code 0}.
	 * @param cardCount The number of cards to set.
	 */
	public void setCardCount(byte cardCount)
	{
		_cardCount = cardCount < 0 ? 0 : cardCount;
	}
	
	/**
	 * Adds a specific stage to the game configuration.<br>
	 * This method organizes stages by their option index and level.<br>
	 * It stores the {@code AdenLabStageHolder} in the internal map structure.
	 * @param optionIndex The unique identifier for the game option.
	 * @param stageLevel The numerical level of the stage.
	 * @param stageHolder The {@code AdenLabStageHolder} object to be added.
	 */
	public void addStage(byte optionIndex, byte stageLevel, AdenLabStageHolder stageHolder)
	{
		// Get or create the inner stage level map.
		final Map<Byte, List<AdenLabStageHolder>> levelMap = _options.computeIfAbsent(optionIndex, k -> new HashMap<>());
		
		// Get or create the list of stage holders.
		levelMap.computeIfAbsent(stageLevel, k -> new ArrayList<>()).add(stageHolder);
	}
	
	/**
	 * Adds multiple stages to a specific option and level.<br>
	 * This method updates the internal map of {@code AdenLabStageHolder} objects.<br>
	 * It handles both creating new lists and merging existing ones.
	 * @param optionIndex The index of the game option.
	 * @param stageLevel The level of the stage.
	 * @param stageMap The list of stages to be added.
	 */
	public void addStages(byte optionIndex, byte stageLevel, List<AdenLabStageHolder> stageMap)
	{
		// Get or initialize the optionIndex map.
		final Map<Byte, List<AdenLabStageHolder>> levelMap = _options.computeIfAbsent(optionIndex, k -> new HashMap<>());
		
		// Add or merge the stage list.
		levelMap.computeIfAbsent(stageLevel, k -> new ArrayList<>()).addAll(stageMap);
	}
	
	// getters
	/**
	 * Retrieves the unique identifier for the boss.<br>
	 * This value is stored as a {@code byte}.
	 * @return The {@code bossId} of the current holder.
	 */
	public byte getBossId()
	{
		return _bossId;
	}
	
	/**
	 * Retrieves the current game type.<br>
	 * This method returns the {@code AdenLabGameType} associated with this holder.
	 * @return the {@code AdenLabGameType} of the game.
	 */
	public AdenLabGameType getGameType()
	{
		return _gameType;
	}
	
	/**
	 * Retrieves the current page index.<br>
	 * This value represents the position of the data in a list.
	 * @return The current {@code pageIndex}.
	 */
	public int getPageIndex()
	{
		return _pageIndex;
	}
	
	/**
	 * Retrieves the success rate for the current game.<br>
	 * This value is stored as a {@code float}.
	 * @return The current game success rate.
	 */
	public float getGameSuccessRate()
	{
		return _gameSuccessRate;
	}
	
	/**
	 * Retrieves the current number of cards.<br>
	 * This value is stored as a {@code byte}.
	 * @return The total count of cards.
	 */
	public byte getCardCount()
	{
		return _cardCount;
	}
	
	/**
	 * Retrieves the map of game options.<br>
	 * The structure maps an option index to a nested map of stage levels and their holders.
	 * @return A {@code Map<Byte, Map<Byte, List<AdenLabStageHolder>>>} containing all configured options.
	 */
	public Map<Byte, Map<Byte, List<AdenLabStageHolder>>> getOptions()
	{
		return _options;
	}
	
	/**
	 * Retrieves a list of {@code AdenLabStageHolder} objects based on specific criteria.<br>
	 * This method looks up the holders using an option index and a stage level.<br>
	 * If no data exists for the given parameters, it initializes and returns an empty list.
	 * @param optionIndex The unique identifier for the game option.
	 * @param stageLevel The specific level of the stage to retrieve.
	 * @return A {@code List} containing the holders for the specified level.
	 */
	public List<AdenLabStageHolder> getStageHolderListByLevel(byte optionIndex, int stageLevel)
	{
		// Get or initialize the map for the given optionIndex.
		final Map<Byte, List<AdenLabStageHolder>> stageMap = _options.computeIfAbsent(optionIndex, k -> new HashMap<>());
		
		// Get or initialize the list for the given stageLevel.
		return stageMap.computeIfAbsent((byte) stageLevel, k -> new ArrayList<>());
	}
}
