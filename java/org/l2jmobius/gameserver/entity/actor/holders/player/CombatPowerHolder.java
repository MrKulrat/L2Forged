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
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;

import org.l2jmobius.gameserver.data.holders.RelicCollectionDataHolder;
import org.l2jmobius.gameserver.data.holders.RelicDataHolder;
import org.l2jmobius.gameserver.data.holders.RelicEnchantHolder;
import org.l2jmobius.gameserver.data.xml.RelicCollectionData;
import org.l2jmobius.gameserver.data.xml.RelicData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.util.MathUtil;

/**
 * This class manages the combat power statistics for a {@code Player}.<br>
 * It tracks various attributes and modifiers to calculate the total power of an actor.
 * @author Brado
 */
public class CombatPowerHolder
{
	private final Player _owner;
	private final AtomicInteger _itemCP = new AtomicInteger();
	private final AtomicInteger _blessCP = new AtomicInteger();
	private final AtomicInteger _ensoulCP = new AtomicInteger();
	private final AtomicInteger _relicEffectCP = new AtomicInteger();
	private final AtomicInteger _relicCollectionCP = new AtomicInteger();
	private final AtomicInteger _adenLabCollectionCP = new AtomicInteger();
	private final AtomicInteger _skillCP = new AtomicInteger();
	
	/**
	 * Creates a new {@code CombatPowerHolder} for a specific player.<br>
	 * This object tracks various combat power statistics for the owner.
	 * @param player The {@code Player} who owns this holder.
	 */
	public CombatPowerHolder(Player player)
	{
		_owner = player;
	}
	
	/**
	 * Retrieves the combat power from items.<br>
	 * This value is stored in an {@code AtomicInteger}.
	 * @return The current item combat power as an {@code int}.
	 */
	public int getItemCombatPower()
	{
		return _itemCP.get();
	}
	
	/**
	 * Retrieves the combat power gained from relic effects.<br>
	 * This value is stored in an {@code AtomicInteger}.
	 * @return The current relic effect combat power as an {@code int}.
	 */
	public int getRelicEffectCombatPower()
	{
		return _relicEffectCP.get();
	}
	
	/**
	 * Retrieves the combat power from the relic collection.<br>
	 * This value is stored in an {@code AtomicInteger}.
	 * @return The current relic collection combat power as an {@code int}.
	 */
	public int getRelicCollectionCombatPower()
	{
		return _relicCollectionCP.get();
	}
	
	/**
	 * Retrieves the combat power from Aden Lab collections.<br>
	 * This value is stored in an {@code AtomicInteger}.
	 * @return The current Aden Lab collection combat power as an {@code int}.
	 */
	public int getAdenLabCollectionCP()
	{
		return _adenLabCollectionCP.get();
	}
	
	/**
	 * Retrieves the combat power gained from blessings.<br>
	 * This value is stored in an {@code AtomicInteger}.
	 * @return The current blessing combat power as an {@code int}.
	 */
	public int getBlessCP()
	{
		return _blessCP.get();
	}
	
	/**
	 * Retrieves the combat power gained from ensouling.<br>
	 * This value is stored in an {@code AtomicInteger}.
	 * @return The current ensoul combat power as an {@code int}.
	 */
	public int getEnsoulCP()
	{
		return _ensoulCP.get();
	}
	
	/**
	 * Retrieves the current combat power from skills.<br>
	 * This value is stored in an {@code AtomicInteger}.
	 * @return The total skill combat power as an {@code int}.
	 */
	public int getSkillCombatPower()
	{
		return _skillCP.get();
	}
	
	/**
	 * Calculates the total combat power of the player.<br>
	 * This method sums all individual power components together.
	 * @return The sum of all combat power values as an {@code int}.
	 */
	public int getTotalCombatPower()
	{
		return _itemCP.get() + _blessCP.get() + _ensoulCP.get() + _relicEffectCP.get() + _relicCollectionCP.get() + _adenLabCollectionCP.get() + _skillCP.get();
	}
	
	/**
	 * Adds the combat power of a specific {@code Item} to the holder.<br>
	 * This method calculates power based on gear score and enchantment level.<br>
	 * It categorizes the power into blessed, ensouled, or standard types.<br>
	 * The owner is notified of the updated combat power.
	 * @param item The {@code Item} to process.
	 */
	public void addItemCombatPower(Item item)
	{
		if (item.isBlessed())
		{
			_blessCP.addAndGet(item.getTemplate().getGearScore() + (int) (MathUtil.pow(1.2, item.getEnchantLevel())));
		}
		else if (!item.getSpecialAbilities().isEmpty() || !item.getAdditionalSpecialAbilities().isEmpty())
		{
			_ensoulCP.addAndGet(item.getTemplate().getGearScore() + (int) (MathUtil.pow(1.2, item.getEnchantLevel())));
		}
		else
		{
			_itemCP.addAndGet(item.getTemplate().getGearScore() + (int) (MathUtil.pow(1.2, item.getEnchantLevel())));
		}
		
		_owner.sendCombatPower();
	}
	
	/**
	 * Removes the combat power of a specific {@code Item} from the holder.<br>
	 * This method calculates the power based on gear score and enchant level.<br>
	 * It updates the correct category such as bless, ensoul, or standard item power.<br>
	 * The owner is notified of the updated total combat power.
	 * @param item The {@code Item} to remove from the calculation.
	 */
	public void removeItemCombatPower(Item item)
	{
		if (item.isBlessed())
		{
			_blessCP.addAndGet(-(item.getTemplate().getGearScore() + (int) (MathUtil.pow(1.2, item.getEnchantLevel()))));
		}
		else if (!item.getSpecialAbilities().isEmpty() || !item.getAdditionalSpecialAbilities().isEmpty())
		{
			_ensoulCP.addAndGet(-(item.getTemplate().getGearScore() + (int) (MathUtil.pow(1.2, item.getEnchantLevel()))));
		}
		else
		{
			_itemCP.addAndGet(-(item.getTemplate().getGearScore() + (int) (MathUtil.pow(1.2, item.getEnchantLevel()))));
		}
		
		_owner.sendCombatPower();
	}
	
	/**
	 * Recalculates the relic effect combat power for a specific player.<br>
	 * This method iterates through all relics owned by the {@code Player}.<br>
	 * It sums up the combat power from each relic based on its current level.
	 * @param player The {@code Player} whose relic combat power needs to be updated.
	 */
	public void updateRelicCombatPower(Player player)
	{
		_relicEffectCP.set(0);
		for (PlayerRelicData data : player.getRelicList().getRelics())
		{
			final RelicDataHolder rdh = RelicData.getInstance().getRelic(data.getRelicId());
			for (RelicEnchantHolder reh : rdh.getEnchantHoldders())
			{
				if (reh.getEnchantLevel() == data.getRelicLevel())
				{
					_relicEffectCP.addAndGet(reh.getCombatPower());
				}
			}
		}
	}
	
	/**
	 * Recalculates the combat power from completed relic collections.<br>
	 * This method resets the current value and iterates through all of the owner's collections.<br>
	 * It adds the combat power for every collection that meets the required completion count.
	 */
	public void updateRelicCollectionCombatPower()
	{
		// Reset combat power.
		_relicCollectionCP.set(0);
		
		// Map to track the count of each relic collection.
		final Map<Integer, Integer> relicCollectionCounts = new HashMap<>();
		for (PlayerRelicCollectionData relicCollection : _owner.getRelicList().getCollections())
		{
			relicCollectionCounts.merge(relicCollection.getRelicCollectionId(), 1, Integer::sum);
		}
		
		// Calculate combat power from completed collections.
		for (Entry<Integer, Integer> entry : relicCollectionCounts.entrySet())
		{
			final int relicCollectionId = entry.getKey();
			final int count = entry.getValue();
			final RelicCollectionDataHolder relicCollection = RelicCollectionData.getInstance().getRelicCollection(relicCollectionId);
			if ((relicCollection != null) && (count >= relicCollection.getCompleteCount()))
			{
				_relicCollectionCP.addAndGet(relicCollection.getCombatPower());
			}
		}
	}
	
	/**
	 * Sets the total combat power for Aden Lab collections.<br>
	 * This method updates the internal value and notifies the {@code Player}.
	 * @param totalAmount The new amount of combat power to set.
	 */
	public void setAdenLabCombatPower(int totalAmount)
	{
		_adenLabCollectionCP.set(totalAmount);
		_owner.sendCombatPower();
	}
	
	/**
	 * Adds a specific amount of combat power from the Aden Lab to the player.<br>
	 * This method updates the internal counter and notifies the owner.
	 * @param additionalPower The amount of power to add.
	 */
	public void addAdenLabCombatPower(int additionalPower)
	{
		_adenLabCollectionCP.addAndGet(additionalPower);
		_owner.sendCombatPower();
	}
	
	/**
	 * Sets the combat power value for skills.<br>
	 * This method updates the internal skill power and notifies the {@code Player}.
	 * @param value The new skill combat power value to set.
	 */
	public void setSkillCombatPower(int value)
	{
		_skillCP.set(value);
		_owner.sendCombatPower();
	}
	
	/**
	 * Increases the skill combat power by a specific amount.<br>
	 * This method updates the internal value and notifies the {@code Player}.
	 * @param value The amount of combat power to add.
	 */
	public void addSkillCombatPower(int value)
	{
		_skillCP.addAndGet(value);
		_owner.sendCombatPower();
	}
}
