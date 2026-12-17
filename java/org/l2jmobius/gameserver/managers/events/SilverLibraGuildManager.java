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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.holders.SilverLibraGuildHolder;
import org.l2jmobius.gameserver.data.holders.SilverLibraGuildHolder.SilverLibraSlot;
import org.l2jmobius.gameserver.data.xml.DailyMissionData;
import org.l2jmobius.gameserver.data.xml.SilverLibraGuildData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.DailyMissionStatus;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionDataHolder;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.serverpackets.silverlibraguild.ExSilverScaleShopInfo;
import org.l2jmobius.gameserver.network.serverpackets.silverlibraguild.ExSilverScaleShopUpdate;
import org.l2jmobius.gameserver.network.serverpackets.silverlibraguild.ExSilverScaleSlotUpdate;

/**
 * Manages the core business logic for the Silver Scale Guild Shop event. Handles mission tracking, gacha generation, and packet synchronization.
 * @author Galagard
 */
public class SilverLibraGuildManager
{
	private static final int SHOP_SLOT_NUM = 3;
	
	// Fast cache to map a player's active shop groups by character ID
	private final Map<Integer, Map<Integer, SilverLibraGuildHolder>> _playerShops = new ConcurrentHashMap<>();
	
	private volatile long _eventStartTime;
	private volatile long _eventEndTime;
	
	/** Creates the Silver Libra Guild manager. */
	protected SilverLibraGuildManager()
	{
	}
	
	/**
	 * Gets the single instance of SilverLibraGuildManager.
	 * @return the singleton instance
	 */
	/** @return the singleton manager instance */
	public static SilverLibraGuildManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	/**
	 * Sets the active event period.
	 * @param startDate the event start date
	 * @param endDate the event end date
	 */
	public void setEventPeriod(Date startDate, Date endDate)
	{
		_eventStartTime = startDate != null ? startDate.getTime() : 0L;
		_eventEndTime = endDate != null ? endDate.getTime() : 0L;
	}
	
	/** @return {@code true} when the current time is inside the event period */
	public boolean isEventPeriod()
	{
		final long now = System.currentTimeMillis();
		return (_eventStartTime > 0L) && (_eventEndTime > _eventStartTime) && (now >= _eventStartTime) && (now < _eventEndTime);
	}
	
	/**
	 * Handles page navigation and flags a shop group as checked/viewed by the player.
	 * @param player the player interacting with the interface
	 * @param groupIndex the index of the requested group page
	 */
	public void handleShopUpdate(Player player, int groupIndex)
	{
		if (!isAvailable(player))
		{
			return;
		}
		
		refreshDailyMissionShops(player);
		
		final Map<Integer, SilverLibraGuildHolder> groups = _playerShops.get(player.getObjectId());
		if ((groups == null) || !groups.containsKey(groupIndex))
		{
			return;
		}
		
		final SilverLibraGuildHolder group = groups.get(groupIndex);
		if (!group.isShopChecked())
		{
			group.setShopChecked(true);
			savePlayerGroups(player, groups);
		}
		
		// Synchronize the updated group list back to the client
		player.sendPacket(new ExSilverScaleShopUpdate(new ArrayList<>(groups.values())));
	}
	
	/**
	 * Processes slot actions received from client packets (Open Scroll or Buy Item).
	 * @param player the player interacting with the shop slot
	 * @param groupIndex the target group index
	 * @param slotIndex the specific slot index within the group (0-2)
	 * @param requestType the type of action (0: Open, 1: Buy)
	 */
	public void handleSlotAction(Player player, int groupIndex, int slotIndex, int requestType)
	{
		if (!isAvailable(player))
		{
			return;
		}
		
		final Map<Integer, SilverLibraGuildHolder> groups = _playerShops.get(player.getObjectId());
		if ((groups == null) || !groups.containsKey(groupIndex))
		{
			return;
		}
		
		final SilverLibraGuildHolder group = groups.get(groupIndex);
		
		// Validate if the group has already expired using local server time
		final int currentTime = (int) (System.currentTimeMillis() / 1000);
		if ((group.getEndTime() > 0) && (currentTime >= group.getEndTime()))
		{
			// UI script will block the interaction automatically on next client tick
			return;
		}
		
		if ((slotIndex < 0) || (slotIndex >= group.getSlots().size()))
		{
			return;
		}
		
		// Uses the inner class static type for individual slots
		final SilverLibraSlot slot = group.getSlots().get(slotIndex);
		
		// Prepare a compliant list for the server packets
		final List<SilverLibraSlot> slotList = new ArrayList<>();
		slotList.add(slot);
		
		if (requestType == 0) // Action: Open Scroll (Reveal Item)
		{
			if (slot.getState() != 0) // Must be in PREPARED state
			{
				return;
			}
			
			// Update state to OPENED
			slot.setState(1);
			savePlayerGroups(player, groups);
			
			// Send the single slot update inside a collection wrapper as expected by ExSilverScaleSlotUpdate
			player.sendPacket(new ExSilverScaleSlotUpdate(groupIndex, slotList));
		}
		else if (requestType == 1) // Action: Buy Item
		{
			if (slot.getState() != 1) // Must be in OPENED state
			{
				return;
			}
			
			// Validate price item presence and consumption inside inventory
			if (player.getInventory().getInventoryItemCount(slot.getPriceItemId(), -1) < slot.getTotalPrice())
			{
				player.sendMessage("You do not have enough currency to purchase this item.");
				return;
			}
			
			// Consume currency and reward item safely
			if (player.destroyItemByItemId(ItemProcessType.BUY, slot.getPriceItemId(), slot.getTotalPrice(), player, true))
			{
				player.addItem(ItemProcessType.BUY, slot.getSellItemId(), slot.getSellAmount(), player, true);
				
				// Update state to CLOSED (Sold Out)
				slot.setState(2);
				savePlayerGroups(player, groups);
				
				player.sendPacket(new ExSilverScaleSlotUpdate(groupIndex, slotList));
				if (group.getSlots().stream().allMatch(shopSlot -> shopSlot.getState() == 2))
				{
					groups.remove(groupIndex);
					savePlayerGroups(player, groups);
					player.sendPacket(new ExSilverScaleShopUpdate(new ArrayList<>(groups.values())));
				}
			}
		}
	}
	
	/**
	 * Generates and caches a fresh shop group with 3 randomized slots for a player based on XML templates.
	 * @param player the player receiving the shop
	 * @param shopIndex the shop page being generated
	 * @param rewardGroupIndex the configured reward group
	 * @param expireTimeInHours the duration from XML before this specific group expires
	 */
	private void generatePlayerShop(Player player, int shopIndex, int rewardGroupIndex, int expireTimeInHours)
	{
		if (!isAvailable(player) || (shopIndex < 1) || (shopIndex > SilverLibraGuildData.getInstance().getMaxShopsPerDay()))
		{
			return;
		}
		
		// 1. Get the raw item pool loaded by SilverLibraGuildData
		final List<SilverLibraGuildHolder.SilverLibraRewardProduct> pool = SilverLibraGuildData.getInstance().getGroupPool(rewardGroupIndex);
		
		// Load group-wide discount from XML (defaults to 0 if not configured)
		final int discountAdded = SilverLibraGuildData.getInstance().getGroupDiscount(rewardGroupIndex);
		
		// Copy pool to a temporary list to allow selection without replacement
		if (pool.isEmpty())
		{
			return;
		}
		
		final List<SilverLibraGuildHolder.SilverLibraRewardProduct> availableProducts = new ArrayList<>(pool);
		final List<SilverLibraGuildHolder.SilverLibraSlot> generatedSlots = new ArrayList<>();
		
		// 2. Generate exactly 3 slots (SHOP_SLOT_NUM)
		for (int slotIndex = 0; slotIndex < SHOP_SLOT_NUM; slotIndex++)
		{
			if (availableProducts.isEmpty())
			{
				break;
			}
			
			// Classical L2J Mobius weight-based random selection
			double totalWeight = 0;
			for (SilverLibraGuildHolder.SilverLibraRewardProduct product : availableProducts)
			{
				totalWeight += product.getChance();
			}
			
			double randomValue = Rnd.get(0.0, totalWeight);
			double currentWeight = 0;
			SilverLibraGuildHolder.SilverLibraRewardProduct selectedProduct = null;
			
			for (SilverLibraGuildHolder.SilverLibraRewardProduct product : availableProducts)
			{
				currentWeight += product.getChance();
				if (randomValue <= currentWeight)
				{
					selectedProduct = product;
					break;
				}
			}
			
			// Fallback guard
			if (selectedProduct == null)
			{
				selectedProduct = availableProducts.get(0);
			}
			
			// Remove the selected product from the available pool so it won't be duplicated on the same page
			availableProducts.remove(selectedProduct);
			
			// 3. Roll randomized amount between min and max
			int finalAmount = selectedProduct.getMinAmount();
			if (selectedProduct.getMaxAmount() > selectedProduct.getMinAmount())
			{
				finalAmount = Rnd.get(selectedProduct.getMinAmount(), selectedProduct.getMaxAmount());
			}
			
			// 4. Calculate price with discounts applied (matching client-side visibility logic)
			long basePrice = selectedProduct.getBasePrice();
			int discount = selectedProduct.getDiscount();
			int discountFixed = selectedProduct.getDiscountFixed();
			long totalPrice = basePrice;
			
			if (discountFixed > 0)
			{
				// If fixed discount is present, client only shows fixed discount, so we only apply cDiscountFixed
				totalPrice = basePrice - ((basePrice * discountFixed) / 100L);
			}
			else
			{
				// Otherwise, dynamic discount is discountAdded + cDiscount
				int totalDiscount = discountAdded + discount;
				if (totalDiscount > 0)
				{
					totalPrice = basePrice - ((basePrice * totalDiscount) / 100L);
				}
			}
			
			// 5. Create the dynamic slot instance (State 0 = PREPARED / Scroll)
			generatedSlots.add(new SilverLibraSlot(slotIndex, 0, // state
				selectedProduct.getItemId(), finalAmount, discount, discountFixed, selectedProduct.getPriceItemId(), totalPrice));
		} // slot loop
		
		// 6. Calculate expiration timestamp
		int endTime = 0;
		if (expireTimeInHours <= 0)
		{
			expireTimeInHours = SilverLibraGuildData.getInstance().getGroupExpirationInHours(rewardGroupIndex);
		}
		if (expireTimeInHours > 0)
		{
			endTime = (int) ((System.currentTimeMillis() / 1000) + (expireTimeInHours * 3600));
		}
		
		// 7. Store into player's fast cache mapping
		final SilverLibraGuildHolder newGroup = new SilverLibraGuildHolder(shopIndex, endTime, false, discountAdded, generatedSlots);
		_playerShops.computeIfAbsent(player.getObjectId(), k -> new ConcurrentHashMap<>()).put(shopIndex, newGroup);
		savePlayerGroups(player, _playerShops.get(player.getObjectId()));
	}
	
	/**
	 * Gets all active shop groups assigned to a specific player.
	 * @param player the target player
	 * @return a collection of active shop groups or an empty list if none exist
	 */
	public List<SilverLibraGuildHolder> getPlayerGroups(Player player)
	{
		if (!isAvailable(player))
		{
			return Collections.emptyList();
		}
		
		Map<Integer, SilverLibraGuildHolder> groups = _playerShops.get(player.getObjectId());
		if (groups == null)
		{
			groups = restorePlayerGroups(player);
			_playerShops.put(player.getObjectId(), groups);
		}
		
		boolean changed = false;
		if (groups != null)
		{
			final int currentTime = (int) (System.currentTimeMillis() / 1000);
			for (Integer groupIndex : new ArrayList<>(groups.keySet()))
			{
				final SilverLibraGuildHolder group = groups.get(groupIndex);
				if ((group != null) && (group.getEndTime() > 0) && (currentTime >= group.getEndTime()))
				{
					groups.remove(groupIndex);
					changed = true;
				}
			}
			if (changed)
			{
				savePlayerGroups(player, groups);
			}
		}
		
		return groups != null ? new ArrayList<>(groups.values()) : Collections.emptyList();
	}
	
	/**
	 * Unlocks and generates the next page for a player.
	 * @param player the participating player
	 * @param rewardGroupIndex the reward group used by the page
	 * @return {@code true} when the page was generated
	 */
	public boolean unlockShop(Player player, int rewardGroupIndex)
	{
		if (!isAvailable(player) || (rewardGroupIndex <= 0) || (getShopCount(player) >= SilverLibraGuildData.getInstance().getMaxShopsPerDay()))
		{
			return false;
		}
		
		getPlayerGroups(player);
		final Map<Integer, SilverLibraGuildHolder> groups = _playerShops.get(player.getObjectId());
		if ((groups == null) || (groups.size() >= SilverLibraGuildData.getInstance().getMaxShopsPerDay()))
		{
			return false;
		}
		
		int shopIndex = 1;
		while (groups.containsKey(shopIndex) && (shopIndex <= SilverLibraGuildData.getInstance().getMaxShopsPerDay()))
		{
			shopIndex++;
		}
		if (shopIndex > SilverLibraGuildData.getInstance().getMaxShopsPerDay())
		{
			return false;
		}
		if (SilverLibraGuildData.getInstance().getGroupPool(rewardGroupIndex).isEmpty())
		{
			return false;
		}
		
		generatePlayerShop(player, shopIndex, rewardGroupIndex, SilverLibraGuildData.getInstance().getGroupExpirationInHours(rewardGroupIndex));
		player.getVariables().set(PlayerVariables.SILVER_LIBRA_GUILD_SHOP_COUNT, getShopCount(player) + 1);
		return true;
	}
	
	/**
	 * Returns the number of pages unlocked during the current day.
	 * @param player the participating player
	 * @return the daily page count
	 */
	public int getShopCount(Player player)
	{
		return player.getVariables().getInt(PlayerVariables.SILVER_LIBRA_GUILD_SHOP_COUNT, 0);
	}
	
	/**
	 * Unlocks the pages earned by the daily missions the player claimed today.
	 * @param player the participating player
	 */
	public void refreshDailyMissionShops(Player player)
	{
		final int missionCount = SilverLibraGuildData.getInstance().getDailyMissionCount();
		if (!isAvailable(player) || (missionCount <= 0))
		{
			return;
		}
		
		// The page allowance is per day, so a stale count from an earlier day starts over.
		final String today = LocalDate.now().toString();
		if (!today.equals(player.getVariables().getString(PlayerVariables.SILVER_LIBRA_GUILD_DAILY_DATE, null)))
		{
			player.getVariables().set(PlayerVariables.SILVER_LIBRA_GUILD_DAILY_DATE, today);
			player.getVariables().set(PlayerVariables.SILVER_LIBRA_GUILD_SHOP_COUNT, 0);
		}
		
		int claimed = 0;
		for (DailyMissionDataHolder holder : DailyMissionData.getInstance().getDailyMissionData())
		{
			if (holder.dailyReset() && (holder.getStatus(player) == DailyMissionStatus.COMPLETED.getClientId()))
			{
				claimed++;
			}
		}
		
		final int earnedShops = Math.min(claimed / missionCount, SilverLibraGuildData.getInstance().getMaxShopsPerDay());
		final int previousShopCount = getShopCount(player);
		while (getShopCount(player) < earnedShops)
		{
			if (!unlockShop(player, SilverLibraGuildData.getInstance().getDailyMissionRewardGroupId() + getShopCount(player)))
			{
				return;
			}
		}
		
		if (getShopCount(player) > previousShopCount)
		{
			player.sendPacket(new ExSilverScaleShopInfo(getSeasonStart(), getSeasonEnd(), getPlayerGroups(player)));
		}
	}
	
	/** @return the event start timestamp in seconds */
	public int getSeasonStart()
	{
		return (int) (_eventStartTime / 1000L);
	}
	
	/** @return the event end timestamp in seconds */
	public int getSeasonEnd()
	{
		return (int) (_eventEndTime / 1000L);
	}
	
	/**
	 * Removes a player's transient shop cache.
	 * @param player the player leaving the server
	 */
	public void removePlayer(Player player)
	{
		if (player != null)
		{
			_playerShops.remove(player.getObjectId());
		}
	}
	
	/** Clears all transient player shop caches. */
	public void clearPlayerShops()
	{
		_playerShops.clear();
	}
	
	/**
	 * Checks the event period and character level requirement.
	 * @param player the player to check
	 * @return {@code true} when the player can use the event
	 */
	private boolean isAvailable(Player player)
	{
		return (player != null) && (player.getLevel() >= SilverLibraGuildData.getInstance().getMinimumLevel()) && isEventPeriod();
	}
	
	/**
	 * Checks whether a player can use the event.
	 * @param player the player to check
	 * @return {@code true} when the event is active and the level requirement is met
	 */
	public boolean isEligible(Player player)
	{
		return isAvailable(player);
	}
	
	/**
	 * Restores the player's persisted shop pages.
	 * @param player the participating player
	 * @return the restored page map
	 */
	private Map<Integer, SilverLibraGuildHolder> restorePlayerGroups(Player player)
	{
		final String serialized = player.getVariables().getString(PlayerVariables.SILVER_LIBRA_GUILD_SHOPS, null);
		final Map<Integer, SilverLibraGuildHolder> groups = new ConcurrentHashMap<>();
		if ((serialized == null) || serialized.isEmpty())
		{
			return groups;
		}
		
		try
		{
			final String[] groupValues = serialized.split("\\|", -1);
			if ((groupValues.length == 0) || !"1".equals(groupValues[0]))
			{
				return groups;
			}
			
			for (int i = 1; i < groupValues.length; i++)
			{
				final String[] groupFields = groupValues[i].split(":", -1);
				if (groupFields.length != 5)
				{
					continue;
				}
				
				final List<SilverLibraSlot> slots = new ArrayList<>();
				if (!groupFields[4].isEmpty())
				{
					for (String slotValue : groupFields[4].split(";", -1))
					{
						final String[] slotFields = slotValue.split(",", -1);
						if (slotFields.length != 8)
						{
							continue;
						}
						slots.add(new SilverLibraSlot(Integer.parseInt(slotFields[0]), Integer.parseInt(slotFields[1]), Integer.parseInt(slotFields[2]), Integer.parseInt(slotFields[3]), Integer.parseInt(slotFields[4]), Integer.parseInt(slotFields[5]), Integer.parseInt(slotFields[6]), Long.parseLong(slotFields[7])));
					}
				}
				
				final int groupIndex = Integer.parseInt(groupFields[0]);
				groups.put(groupIndex, new SilverLibraGuildHolder(groupIndex, Integer.parseInt(groupFields[1]), Integer.parseInt(groupFields[2]) != 0, Integer.parseInt(groupFields[3]), slots));
			}
		}
		catch (RuntimeException e)
		{
			groups.clear();
		}
		return groups;
	}
	
	/**
	 * Persists the player's current shop pages.
	 * @param player the participating player
	 * @param groups the pages to persist
	 */
	private void savePlayerGroups(Player player, Map<Integer, SilverLibraGuildHolder> groups)
	{
		if ((player == null) || (groups == null))
		{
			return;
		}
		if (groups.isEmpty())
		{
			player.getVariables().remove(PlayerVariables.SILVER_LIBRA_GUILD_SHOPS);
			return;
		}
		
		final List<Integer> groupIndexes = new ArrayList<>(groups.keySet());
		Collections.sort(groupIndexes);
		final StringJoiner serialized = new StringJoiner("|");
		serialized.add("1");
		for (int groupIndex : groupIndexes)
		{
			final SilverLibraGuildHolder group = groups.get(groupIndex);
			final StringJoiner slots = new StringJoiner(";");
			for (SilverLibraSlot slot : group.getSlots())
			{
				slots.add(slot.getSlotIndex() + "," + slot.getState() + "," + slot.getSellItemId() + "," + slot.getSellAmount() + "," + slot.getDiscount() + "," + slot.getDiscountFixed() + "," + slot.getPriceItemId() + "," + slot.getTotalPrice());
			}
			serialized.add(group.getGroupIndex() + ":" + group.getEndTime() + ":" + (group.isShopChecked() ? 1 : 0) + ":" + group.getDiscountAdded() + ":" + slots);
		}
		player.getVariables().set(PlayerVariables.SILVER_LIBRA_GUILD_SHOPS, serialized.toString());
	}
	
	private static class SingletonHolder
	{
		protected static final SilverLibraGuildManager INSTANCE = new SilverLibraGuildManager();
	}
}
