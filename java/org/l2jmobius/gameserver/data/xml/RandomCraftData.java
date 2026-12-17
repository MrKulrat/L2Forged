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
package org.l2jmobius.gameserver.data.xml;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.w3c.dom.Document;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.holders.RandomCraftExtractDataHolder;
import org.l2jmobius.gameserver.data.holders.RandomCraftRewardDataHolder;
import org.l2jmobius.gameserver.data.holders.RandomCraftRewardItemHolder;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and management of random crafting data from XML files.<br>
 * It parses configuration data to define rewards and extraction mechanics for random crafting.
 * @author Mode, Mobius
 */
public class RandomCraftData implements IXmlReader
{
	private static final Map<Integer, RandomCraftExtractDataHolder> EXTRACT_DATA = new HashMap<>();
	private static final Map<Integer, RandomCraftRewardDataHolder> REWARD_DATA = new HashMap<>();
	
	private List<RandomCraftRewardDataHolder> _randomRewards = null;
	private int _randomRewardIndex = 0;
	
	/**
	 * Initializes a new instance of {@code RandomCraftData}.<br>
	 * This constructor calls the {@code load()} method to populate data.
	 */
	protected RandomCraftData()
	{
		load();
	}
	
	/**
	 * Loads the random craft data from XML files.<br>
	 * This method clears existing data and parses both extraction and reward files.<br>
	 * It also initializes the rewards by calling {@code randomizeRewards()}.
	 */
	@Override
	public void load()
	{
		EXTRACT_DATA.clear();
		parseDatapackFile("data/RandomCraftExtractData.xml");
		final int extractCount = EXTRACT_DATA.size();
		if (extractCount > 0)
		{
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + extractCount + " extraction data.");
		}
		
		REWARD_DATA.clear();
		parseDatapackFile("data/RandomCraftRewardData.xml");
		final int rewardCount = REWARD_DATA.size();
		if (rewardCount > 4)
		{
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + rewardCount + " rewards.");
		}
		else if (rewardCount > 0)
		{
			LOGGER.info(getClass().getSimpleName() + ": Random craft rewards should be more than " + rewardCount + ".");
			REWARD_DATA.clear();
		}
		
		randomizeRewards();
	}
	
	/**
	 * Parses the provided {@code Document} to populate extract and reward data.<br>
	 * This method reads item attributes from the XML structure.<br>
	 * It populates internal maps with points, fees, and reward chances.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document, "list", listNode -> forEach(listNode, "extract", extractNode ->
		{
			forEach(extractNode, "item", itemNode ->
			{
				final StatSet stats = new StatSet(parseAttributes(itemNode));
				final int itemId = stats.getInt("id");
				final long points = stats.getLong("points");
				final long fee = stats.getLong("fee");
				EXTRACT_DATA.put(itemId, new RandomCraftExtractDataHolder(points, fee));
			});
		}));
		
		forEach(document, "list", listNode -> forEach(listNode, "rewards", rewardNode ->
		{
			forEach(rewardNode, "item", itemNode ->
			{
				final StatSet stats = new StatSet(parseAttributes(itemNode));
				final int itemId = stats.getInt("id");
				final ItemTemplate item = ItemData.getInstance().getTemplate(itemId);
				if (item == null)
				{
					LOGGER.warning(getClass().getSimpleName() + " unexisting item reward: " + itemId);
				}
				else
				{
					REWARD_DATA.put(itemId, new RandomCraftRewardDataHolder(stats.getInt("id"), stats.getLong("count", 1), Math.min(100, Math.max(0.00000000000001, stats.getDouble("chance", 100))), stats.getBoolean("announce", false)));
				}
			});
		}));
	}
	
	/**
	 * Retrieves the probability of receiving a specific reward.<br>
	 * It looks up the item in the {@code REWARD_DATA} map.<br>
	 * If the item is not found, it returns {@code 0}.
	 * @param itemId The unique identifier of the item to check.
	 * @return The chance value as a {@code double}.
	 */
	public double getRewardChance(int itemId)
	{
		final RandomCraftRewardDataHolder holder = REWARD_DATA.get(itemId);
		if (holder == null)
		{
			return 0;
		}
		
		return holder.getChance();
	}
	
	/**
	 * Checks if the reward data is empty.<br>
	 * This method looks at the internal {@code REWARD_DATA} map.
	 * @return {@code true} if there are no rewards, {@code false} otherwise.
	 */
	public boolean isEmpty()
	{
		return REWARD_DATA.isEmpty();
	}
	
	/**
	 * Generates a new random reward item based on defined chances.<br>
	 * This method handles the rotation and randomization of rewards internally.<br>
	 * It returns {@code null} if no valid reward is found.
	 * @return A new {@code RandomCraftRewardItemHolder} object or {@code null}.
	 */
	public synchronized RandomCraftRewardItemHolder getNewReward()
	{
		RandomCraftRewardDataHolder reward = null;
		final double random = Rnd.get(100d);
		while (!REWARD_DATA.isEmpty())
		{
			if (_randomRewardIndex == (REWARD_DATA.size() - 1))
			{
				randomizeRewards();
			}
			
			_randomRewardIndex++;
			
			reward = _randomRewards.get(_randomRewardIndex);
			if (random < reward.getChance())
			{
				return new RandomCraftRewardItemHolder(reward.getItemId(), reward.getCount(), false, 20);
			}
		}
		
		return null;
	}
	
	/**
	 * Initializes the list of available rewards.<br>
	 * It copies all values from {@code REWARD_DATA} into a new list.<br>
	 * The list is then shuffled to ensure random order.<br>
	 * The {@code _randomRewardIndex} is reset to -1.
	 */
	private void randomizeRewards()
	{
		_randomRewardIndex = -1;
		_randomRewards = new ArrayList<>(REWARD_DATA.values());
		Collections.shuffle(_randomRewards);
	}
	
	/**
	 * Checks if a specific reward should be announced.<br>
	 * This method looks up the data for the given {@code id}.<br>
	 * It returns {@code true} if the announcement is enabled.
	 * @param id The unique identifier of the reward to check.
	 * @return {@code true} if the reward should be announced, otherwise {@code false}.
	 */
	public boolean isAnnounce(int id)
	{
		final RandomCraftRewardDataHolder holder = REWARD_DATA.get(id);
		if (holder == null)
		{
			return false;
		}
		
		return holder.isAnnounce();
	}
	
	/**
	 * Retrieves the points associated with a specific craft ID.<br>
	 * It returns {@code 0} if the ID is not found in the data map.
	 * @param id The unique identifier for the craft data.
	 * @return The number of points for the given ID.
	 */
	public long getPoints(int id)
	{
		final RandomCraftExtractDataHolder holder = EXTRACT_DATA.get(id);
		if (holder == null)
		{
			return 0;
		}
		
		return holder.getPoints();
	}
	
	/**
	 * Retrieves the fee associated with a specific random craft.<br>
	 * It looks up the data using the provided {@code id}.<br>
	 * If no data is found, it returns {@code 0}.
	 * @param id The unique identifier for the random craft.
	 * @return The fee amount as a {@code long}.
	 */
	public long getFee(int id)
	{
		final RandomCraftExtractDataHolder holder = EXTRACT_DATA.get(id);
		if (holder == null)
		{
			return 0;
		}
		
		return holder.getFee();
	}
	
	/**
	 * Retrieves the singleton instance of {@code RandomCraftData}.<br>
	 * This provides a global access point to the craft data.
	 * @return The single instance of {@code RandomCraftData}.
	 */
	public static RandomCraftData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final RandomCraftData INSTANCE = new RandomCraftData();
	}
}
