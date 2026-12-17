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
package org.l2jmobius.gameserver.cache;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.gameserver.data.holders.ArmorSet;
import org.l2jmobius.gameserver.data.xml.ArmorSetData;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.stats.BaseStat;
import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * This class manages the caching of armor sets for players.<br>
 * It provides quick access to {@code ArmorSetData} to optimize stat calculations.<br>
 * It helps reduce overhead when retrieving equipment information from the database.
 * @author Sahar
 */
public class PaperdollCache
{
	private final Set<Item> _paperdollItems = ConcurrentHashMap.newKeySet();
	
	private final Map<BaseStat, Double> _baseStatValues = new ConcurrentHashMap<>();
	private final Map<Stat, Double> _statValues = new ConcurrentHashMap<>();
	private int _armorSetEnchant = -1;
	
	/**
	 * Retrieves the set of items currently equipped on the paperdoll.<br>
	 * This method returns a {@code Set} containing all {@code Item} objects.
	 * @return A {@code Set} of {@code Item} objects.
	 */
	public Set<Item> getPaperdollItems()
	{
		return _paperdollItems;
	}
	
	/**
	 * Clears all currently stored statistics from the cache.<br>
	 * This method empties both {@code _baseStatValues} and {@code _statValues}.<br>
	 * It also calls {@code clearArmorSetEnchant} to reset enchantment data.
	 */
	public void clearCachedStats()
	{
		_baseStatValues.clear();
		_statValues.clear();
		
		clearArmorSetEnchant();
	}
	
	/**
	 * Resets the cached armor set enchantment value.<br>
	 * This method sets {@code _armorSetEnchant} to {@code -1}.<br>
	 * Use this when the player's armor set is removed or changed.
	 */
	public void clearArmorSetEnchant()
	{
		_armorSetEnchant = -1;
	}
	
	/**
	 * Retrieves the base value for a specific {@code BaseStat}.<br>
	 * This method calculates the total bonus from all active armor sets.<br>
	 * It caches the result in {@code _baseStatValues} to improve performance.
	 * @param player The {@code Player} who owns the items.
	 * @param stat The specific {@code BaseStat} to calculate.
	 * @return The calculated base value as a {@code double}.
	 */
	public double getBaseStatValue(Player player, BaseStat stat)
	{
		final Double baseStatValue = _baseStatValues.get(stat);
		if (baseStatValue != null)
		{
			return baseStatValue.doubleValue();
		}
		
		final Set<ArmorSet> appliedSets = new HashSet<>(2);
		double value = 0;
		for (Item item : _paperdollItems)
		{
			if (item.isDamaged())
			{
				continue;
			}
			
			for (ArmorSet set : ArmorSetData.getInstance().getSets(item.getId()))
			{
				if ((set.getPieceCount(player) >= set.getMinimumPieces()) && appliedSets.add(set))
				{
					value += set.getStatsBonus(stat);
				}
			}
		}
		
		_baseStatValues.put(stat, value);
		return value;
	}
	
	/**
	 * Retrieves the highest armor set enchantment for a given {@code Playable}.<br>
	 * This method checks all items in the paperdoll cache.<br>
	 * It returns the maximum enchantment value found.
	 * @param playable The entity to check for enchantments.
	 * @return The highest enchantment level as an {@code int}.
	 */
	public int getArmorSetEnchant(Playable playable)
	{
		int armorSetEnchant = _armorSetEnchant;
		if (armorSetEnchant >= 0)
		{
			return armorSetEnchant;
		}
		
		armorSetEnchant = 0;
		for (Item item : _paperdollItems)
		{
			if (item.isDamaged())
			{
				continue;
			}
			
			for (ArmorSet set : ArmorSetData.getInstance().getSets(item.getId()))
			{
				final int enchantEffect = set.getSetEnchant(playable);
				if (enchantEffect > armorSetEnchant)
				{
					armorSetEnchant = enchantEffect;
				}
			}
		}
		
		_armorSetEnchant = armorSetEnchant;
		return armorSetEnchant;
	}
	
	/**
	 * Retrieves the total value of a specific statistic.<br>
	 * This method checks the cache before calculating the sum from all items in the paperdoll.<br>
	 * It updates the internal cache if the value is not already present.
	 * @param stat The {@code Stat} to retrieve.
	 * @return The total calculated value as a {@code double}.
	 */
	public double getStats(Stat stat)
	{
		final Double statValue = _statValues.get(stat);
		if (statValue != null)
		{
			return statValue.doubleValue();
		}
		
		double value = 0;
		for (Item item : _paperdollItems)
		{
			if (item.isDamaged())
			{
				continue;
			}
			
			value += item.getTemplate().getStats(stat, 0);
		}
		
		_statValues.put(stat, value);
		return value;
	}
}
