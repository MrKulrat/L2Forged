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

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages the Aden Laboratory progress of a {@code Player}.<br>
 * It tracks the unlocked pages, transcend levels, opened cards and drawn options.
 * @author Mobius
 */
public class AdenLabProgress
{
	private float _bonusChance = 1f;
	private final Map<Byte, AtomicInteger> _unlockedPage = new ConcurrentHashMap<>();
	private final Map<Byte, AtomicInteger> _transcendLevel = new ConcurrentHashMap<>();
	private final Map<Byte, AtomicInteger> _openedCardsCount = new ConcurrentHashMap<>();
	private final Map<Byte, Map<Byte, Map<Byte, Integer>>> _drawnOptions = new HashMap<>();
	private final Map<Byte, Map<Byte, Map<Byte, Integer>>> _confirmedOptions = new HashMap<>();
	
	/**
	 * Creates a new {@code AdenLabProgress}.
	 */
	public AdenLabProgress()
	{
	}
	
	/**
	 * Retrieves the current bonus chance for Aden Lab.<br>
	 * This value is used to determine if a player receives a special reward.
	 * @return The {@code float} value representing the bonus chance.
	 */
	public float getBonusChance()
	{
		return _bonusChance;
	}
	
	/**
	 * Sets the probability of receiving a bonus in Aden Lab.<br>
	 * The value is stored in the {@code _bonusChance} field.
	 * @param chance The probability value to set.
	 */
	public void setBonusChance(float chance)
	{
		_bonusChance = chance;
	}
	
	/**
	 * Retrieves the current unlocked page for a specific boss in the Aden Lab.<br>
	 * If the boss has not been unlocked yet, it defaults to page {@code 1}.
	 * @param bossId The unique identifier of the boss.
	 * @return The current page number as an {@code int}.
	 */
	public int getUnlockedPage(byte bossId)
	{
		return _unlockedPage.computeIfAbsent(bossId, k -> new AtomicInteger((bossId == 1) ? 1 : 0)).get();
	}
	
	/**
	 * Updates the currently unlocked page for a specific boss in the Aden Lab.<br>
	 * This method sets the {@code pageIndex} for the given {@code bossId}.<br>
	 * If the boss does not have an entry yet, it initializes one starting at 1.
	 * @param bossId The unique identifier of the boss.
	 * @param pageIndex The index of the page to unlock.
	 */
	public void setUnlockedPage(byte bossId, int pageIndex)
	{
		_unlockedPage.computeIfAbsent(bossId, k -> new AtomicInteger(1)).set(pageIndex);
	}
	
	/**
	 * Increments the current page number for a specific boss in the Aden Lab.<br>
	 * This method updates the count stored in {@code _unlockedPage}.
	 * @param bossId The unique identifier of the boss.
	 */
	public void incrementPage(byte bossId)
	{
		_unlockedPage.computeIfAbsent(bossId, k -> new AtomicInteger(1)).getAndIncrement();
	}
	
	/**
	 * Retrieves the current transcend level for a specific boss in the Aden Lab.<br>
	 * This method uses {@code bossId} to look up the value in the internal cache.<br>
	 * If no level exists, it initializes a new {@code AtomicInteger}.
	 * @param bossId The unique identifier of the boss.
	 * @return The current transcend level as an {@code int}.
	 */
	public int getTranscendLevel(byte bossId)
	{
		return _transcendLevel.computeIfAbsent(bossId, k -> new AtomicInteger()).get();
	}
	
	/**
	 * Updates the current transcendence level for a specific boss.<br>
	 * This method uses the {@code bossId} to identify the target.<br>
	 * The new value is stored as an {@code int}.
	 * @param bossId The unique identifier of the boss.
	 * @param level The transcendence level to set.
	 */
	public void setTranscendLevel(byte bossId, int level)
	{
		_transcendLevel.computeIfAbsent(bossId, k -> new AtomicInteger()).set(level);
	}
	
	/**
	 * Increases the transcendence level for a specific boss.<br>
	 * This method updates the count in the internal map.
	 * @param bossId The unique identifier of the boss.
	 */
	public void incrementTranscendLevel(byte bossId)
	{
		_transcendLevel.computeIfAbsent(bossId, k -> new AtomicInteger()).getAndIncrement();
	}
	
	/**
	 * Retrieves the number of opened cards for a specific boss in Aden Lab.<br>
	 * This method uses the {@code bossId} to look up the count.<br>
	 * If no count exists, it initializes a new value.
	 * @param bossId The unique identifier for the boss.
	 * @return The current number of opened cards as an {@code int}.
	 */
	public int getOpenedCardsCount(byte bossId)
	{
		return _openedCardsCount.computeIfAbsent(bossId, k -> new AtomicInteger()).get();
	}
	
	/**
	 * Sets the number of opened cards for a specific boss in Aden Lab.<br>
	 * This method updates the count associated with the provided {@code bossId}.
	 * @param bossId The unique identifier for the boss.
	 * @param count The new number of opened cards to set.
	 */
	public void setOpenedCardsCount(byte bossId, int count)
	{
		_openedCardsCount.computeIfAbsent(bossId, k -> new AtomicInteger()).set(count);
	}
	
	/**
	 * Increments the count of opened cards for a specific boss.<br>
	 * This method updates the internal counter associated with the provided {@code bossId}.
	 * @param bossId The unique identifier for the boss.
	 */
	public void incrementOpenedCardsCount(byte bossId)
	{
		_openedCardsCount.computeIfAbsent(bossId, k -> new AtomicInteger()).getAndIncrement();
	}
	
	/**
	 * Retrieves the drawn options for special game stages in Aden Lab.<br>
	 * The data is organized as a nested map using {@code Byte} keys.
	 * @return A nested {@code Map} containing the stage draw options.
	 */
	public Map<Byte, Map<Byte, Map<Byte, Integer>>> getDrawnOptions()
	{
		return _drawnOptions;
	}
	
	/**
	 * Updates or removes a specific drawn option for an Aden Lab special game.<br>
	 * This method manages the mapping of boss IDs, page indices, and option indices to their respective levels.<br>
	 * If the provided level is less than or equal to 0, it removes the existing entry.
	 * @param bossId The unique identifier for the boss.
	 * @param pageIndex The index of the page where the option is located.
	 * @param optionIndex The specific index of the drawn option.
	 * @param level The level value to assign to this option, or a non-positive value to remove it.
	 */
	public void setDrawnOption(byte bossId, byte pageIndex, byte optionIndex, int level)
	{
		// Check if the level is -1 to proceed with clearing the map.
		if (level <= 0)
		{
			// Check if the outer map for the bossId exists.
			final Map<Byte, Map<Byte, Integer>> middleMap = _drawnOptions.get(bossId);
			if (middleMap != null)
			{
				// Check if the middle map for the pageIndex exists.
				final Map<Byte, Integer> innerMap = middleMap.get(pageIndex);
				if (innerMap != null)
				{
					// Remove the entry for the specific optionIndex.
					innerMap.remove(optionIndex);
				}
			}
		}
		else
		{
			// Get or create the map for the bossId.
			final Map<Byte, Map<Byte, Integer>> pageMap = _drawnOptions.computeIfAbsent(bossId, k -> new HashMap<>());
			
			// Get or create the map for the pageIndex.
			final Map<Byte, Integer> stageMap = pageMap.computeIfAbsent(pageIndex, k -> new HashMap<>());
			
			// Store the levels at the correct stage index.
			stageMap.put(optionIndex, level);
		}
	}
	
	/**
	 * Updates the special game drawn options for multiple bosses at once.<br>
	 * This method processes a nested map to apply configuration changes.
	 * @param options A map where the first key is the boss ID and the value is another map of page configurations.
	 */
	public void setDrawnOptions(Map<Byte, Map<Byte, Map<Byte, Integer>>> options)
	{
		options.forEach((bossId, pages) -> _drawnOptions.computeIfAbsent(bossId, k -> new HashMap<>()).putAll(pages));
	}
	
	/**
	 * Retrieves the confirmed options for special game stages in Aden Lab.<br>
	 * The data is organized as a nested map using {@code Byte} keys.
	 * @return A nested {@code Map} containing the stage configuration options.
	 */
	public Map<Byte, Map<Byte, Map<Byte, Integer>>> getConfirmedOptions()
	{
		return _confirmedOptions;
	}
	
	/**
	 * Updates the confirmed option level for a specific boss in the Aden Lab.<br>
	 * This method stores the level data based on the provided boss and page indices.
	 * @param bossId The unique identifier for the boss.
	 * @param pageIndex The index of the page where the option is located.
	 * @param optionIndex The specific index of the option within that page.
	 * @param level The level value to be assigned to this option.
	 */
	public void setConfirmedOption(byte bossId, byte pageIndex, byte optionIndex, int level)
	{
		// Get or create the map for the bossId.
		final Map<Byte, Map<Byte, Integer>> pageMap = _confirmedOptions.computeIfAbsent(bossId, k -> new HashMap<>());
		
		// Get or create the map for the pageIndex.
		final Map<Byte, Integer> stageMap = pageMap.computeIfAbsent(pageIndex, k -> new HashMap<>());
		
		// Store the levels at the correct stage index.
		stageMap.put(optionIndex, level);
	}
	
	/**
	 * Updates the confirmed options for Aden Lab special games in bulk.<br>
	 * This method merges multiple pages of options into the existing configuration.
	 * @param options A nested map where the first key is the boss ID and subsequent keys represent page data.
	 */
	public void setConfirmedOptions(Map<Byte, Map<Byte, Map<Byte, Integer>>> options)
	{
		options.forEach((bossId, pages) -> _confirmedOptions.computeIfAbsent(bossId, k -> new HashMap<>()).putAll(pages));
	}
}
