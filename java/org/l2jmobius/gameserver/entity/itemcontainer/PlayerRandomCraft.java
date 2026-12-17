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
package org.l2jmobius.gameserver.entity.itemcontainer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.RandomCraftConfig;
import org.l2jmobius.gameserver.data.holders.RandomCraftRewardItemHolder;
import org.l2jmobius.gameserver.data.xml.RandomCraftData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.request.RandomCraftRequest;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExItemAnnounce;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.network.serverpackets.randomcraft.ExCraftInfo;
import org.l2jmobius.gameserver.network.serverpackets.randomcraft.ExCraftRandomInfo;
import org.l2jmobius.gameserver.network.serverpackets.randomcraft.ExCraftRandomMake;
import org.l2jmobius.gameserver.network.serverpackets.randomcraft.ExCraftRandomRefresh;

/**
 * Handles the logic for players interacting with random crafting systems.<br>
 * This class manages requests to create, refresh, and view random craft rewards.<br>
 * It processes {@code RandomCraftRequest} objects and updates player inventory data.
 * @author Mode
 */
public class PlayerRandomCraft
{
	private static final Logger LOGGER = Logger.getLogger(PlayerRandomCraft.class.getName());
	
	public static final int MAX_FULL_CRAFT_POINTS = 99;
	public static final int MAX_CRAFT_POINTS = 20000000;
	
	private final Player _player;
	private final List<RandomCraftRewardItemHolder> _rewardList = new ArrayList<>(5);
	
	private int _fullCraftPoints = 0;
	private int _craftPoints = 0;
	private boolean _isSayhaRoll = false;
	
	/**
	 * Creates a new instance of {@code PlayerRandomCraft}.<br>
	 * This constructor initializes the craft data for a specific player.
	 * @param player The {@code Player} object associated with this craft.
	 */
	public PlayerRandomCraft(Player player)
	{
		_player = player;
	}
	
	/**
	 * Loads the random craft data from the database.<br>
	 * This method retrieves points and items for the current {@code Player}.<br>
	 * If no record exists, it calls {@code storeNew()} to initialize the data.
	 */
	public void restore()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT * FROM character_random_craft WHERE charId=?"))
		{
			ps.setInt(1, _player.getObjectId());
			try (ResultSet rs = ps.executeQuery())
			{
				if (rs.next())
				{
					try
					{
						_fullCraftPoints = rs.getInt("random_craft_full_points");
						_craftPoints = rs.getInt("random_craft_points");
						_isSayhaRoll = rs.getBoolean("sayha_roll");
						for (int i = 1; i <= 5; i++)
						{
							final int itemId = rs.getInt("item_" + i + "_id");
							final long itemCount = rs.getLong("item_" + i + "_count");
							final boolean itemLocked = rs.getBoolean("item_" + i + "_locked");
							final int itemLockLeft = rs.getInt("item_" + i + "_lock_left");
							final RandomCraftRewardItemHolder holder = new RandomCraftRewardItemHolder(itemId, itemCount, itemLocked, itemLockLeft);
							_rewardList.add(i - 1, holder);
						}
					}
					catch (Exception e)
					{
						LOGGER.warning("Could not restore random craft for " + _player);
					}
				}
				else
				{
					storeNew();
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not restore random craft for " + _player, e);
		}
	}
	
	/**
	 * Saves the current random craft data to the database.<br>
	 * This method updates all points and reward items for the player.<br>
	 * It handles the persistence of up to 5 reward slots.
	 */
	public void store()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE character_random_craft SET random_craft_full_points=?,random_craft_points=?,sayha_roll=?,item_1_id=?,item_1_count=?,item_1_locked=?,item_1_lock_left=?,item_2_id=?,item_2_count=?,item_2_locked=?,item_2_lock_left=?,item_3_id=?,item_3_count=?,item_3_locked=?,item_3_lock_left=?,item_4_id=?,item_4_count=?,item_4_locked=?,item_4_lock_left=?,item_5_id=?,item_5_count=?,item_5_locked=?,item_5_lock_left=? WHERE charId=?"))
		{
			ps.setInt(1, _fullCraftPoints);
			ps.setInt(2, _craftPoints);
			ps.setBoolean(3, _isSayhaRoll);
			for (int i = 0; i < 5; i++)
			{
				if (_rewardList.size() >= (i + 1))
				{
					final RandomCraftRewardItemHolder holder = _rewardList.get(i);
					ps.setInt(4 + (i * 4), holder == null ? 0 : holder.getItemId());
					ps.setLong(5 + (i * 4), holder == null ? 0 : holder.getItemCount());
					ps.setBoolean(6 + (i * 4), (holder != null) && holder.isLocked());
					ps.setInt(7 + (i * 4), holder == null ? 20 : holder.getLockLeft());
				}
				else
				{
					ps.setInt(4 + (i * 4), 0);
					ps.setLong(5 + (i * 4), 0);
					ps.setBoolean(6 + (i * 4), false);
					ps.setInt(7 + (i * 4), 20);
				}
			}
			
			ps.setInt(24, _player.getObjectId());
			ps.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not store RandomCraft for: " + _player, e);
		}
	}
	
	/**
	 * Saves a new {@code RandomCraft} entry into the database.<br>
	 * This method initializes all values to their default states.<br>
	 * It uses the current player's object ID and craft points.
	 */
	public void storeNew()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("INSERT INTO character_random_craft VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"))
		{
			ps.setInt(1, _player.getObjectId());
			ps.setInt(2, _fullCraftPoints);
			ps.setInt(3, _craftPoints);
			ps.setBoolean(4, _isSayhaRoll);
			for (int i = 0; i < 5; i++)
			{
				ps.setInt(5 + (i * 4), 0);
				ps.setLong(6 + (i * 4), 0);
				ps.setBoolean(7 + (i * 4), false);
				ps.setInt(8 + (i * 4), 0);
			}
			
			ps.executeUpdate();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not store new RandomCraft for: " + _player, e.getMessage());
		}
	}
	
	/**
	 * Refreshes the random craft rewards for the player.<br>
	 * This method checks if the player has enough {@code fullCraftPoints} and pays the required fee.<br>
	 * It updates the reward list and sends the necessary packets to the client.
	 */
	public void refresh()
	{
		if (_player.hasItemRequest() || _player.hasRequest(RandomCraftRequest.class))
		{
			return;
		}
		
		_player.addRequest(new RandomCraftRequest(_player));
		
		if ((_fullCraftPoints > 0) && _player.reduceAdena(ItemProcessType.FEE, RandomCraftConfig.RANDOM_CRAFT_REFRESH_FEE, _player, true))
		{
			_player.sendPacket(new ExCraftInfo(_player));
			_player.sendPacket(new ExCraftRandomRefresh());
			_fullCraftPoints--;
			if (_isSayhaRoll)
			{
				_player.addItem(ItemProcessType.REWARD, 91641, 2, _player, true);
				_isSayhaRoll = false;
			}
			
			_player.sendPacket(new ExCraftInfo(_player));
			
			for (int i = 0; i < 5; i++)
			{
				final RandomCraftRewardItemHolder holder;
				if (i > (_rewardList.size() - 1))
				{
					holder = null;
				}
				else
				{
					holder = _rewardList.get(i);
				}
				
				if (holder == null)
				{
					_rewardList.add(i, getNewReward());
				}
				else if (!holder.isLocked())
				{
					_rewardList.set(i, getNewReward());
				}
				else
				{
					holder.decLock();
				}
			}
			
			_player.sendPacket(new ExCraftRandomInfo(_player));
		}
		
		_player.removeRequest(RandomCraftRequest.class);
	}
	
	/**
	 * Generates a new random reward item for the crafting process.<br>
	 * It ensures that the selected reward is not already present in the current list.<br>
	 * Returns {@code null} if no data is available.
	 * @return A unique {@code RandomCraftRewardItemHolder} or {@code null}.
	 */
	private RandomCraftRewardItemHolder getNewReward()
	{
		if (RandomCraftData.getInstance().isEmpty())
		{
			return null;
		}
		
		RandomCraftRewardItemHolder result = null;
		while (result == null)
		{
			result = RandomCraftData.getInstance().getNewReward();
			SEARCH: for (RandomCraftRewardItemHolder reward : _rewardList)
			{
				if (reward.getItemId() == result.getItemId())
				{
					result = null;
					break SEARCH;
				}
			}
		}
		
		return result;
	}
	
	/**
	 * Executes the random craft action for the player.<br>
	 * This method checks if the player is eligible to perform a craft.<br>
	 * It deducts the required fee and grants a random reward item from the list.<br>
	 * The result is then sent to the player as a network packet.
	 */
	public void make()
	{
		if (_player.hasItemRequest() || _player.hasRequest(RandomCraftRequest.class))
		{
			return;
		}
		
		_player.addRequest(new RandomCraftRequest(_player));
		
		if (_player.reduceAdena(ItemProcessType.FEE, RandomCraftConfig.RANDOM_CRAFT_CREATE_FEE, _player, true))
		{
			final int madeId = Rnd.get(0, 4);
			final RandomCraftRewardItemHolder holder = _rewardList.get(madeId);
			_rewardList.clear();
			
			final int itemId = holder.getItemId();
			final long itemCount = holder.getItemCount();
			final Item item = _player.addItem(ItemProcessType.CRAFT, itemId, itemCount, _player, true);
			if (RandomCraftData.getInstance().isAnnounce(itemId))
			{
				World.broadcastToAllOnlinePlayers(new ExItemAnnounce(_player, item, ExItemAnnounce.RANDOM_CRAFT));
			}
			
			_player.sendPacket(new ExCraftRandomMake(itemId, itemCount));
			_player.sendPacket(new ExCraftRandomInfo(_player));
		}
		
		_player.removeRequest(RandomCraftRequest.class);
	}
	
	/**
	 * Retrieves the list of rewards for a random craft.<br>
	 * This method returns all {@code RandomCraftRewardItemHolder} objects associated with the current craft.
	 * @return A {@code List} containing the reward items.
	 */
	public List<RandomCraftRewardItemHolder> getRewards()
	{
		return _rewardList;
	}
	
	/**
	 * Retrieves the current amount of full craft points.<br>
	 * This value represents the total points available for crafting.
	 * @return The number of {@code int} full craft points.
	 */
	public int getFullCraftPoints()
	{
		return _fullCraftPoints;
	}
	
	/**
	 * Adds a specific amount of full craft points to the player.<br>
	 * This method updates the internal point balance without broadcasting the change.
	 * @param value The number of points to add.
	 */
	public void addFullCraftPoints(int value)
	{
		addFullCraftPoints(value, false);
	}
	
	/**
	 * Adds a specific amount of full craft points to the player.<br>
	 * This method updates the internal point total and handles potential overflows.<br>
	 * It also manages the Sayha roll status based on the added value.
	 * @param value The number of points to add.
	 * @param broadcast Whether to send a packet update to the player if {@code true}.
	 */
	public void addFullCraftPoints(int value, boolean broadcast)
	{
		_fullCraftPoints = Math.min(_fullCraftPoints + value, MAX_FULL_CRAFT_POINTS);
		if (_craftPoints >= MAX_CRAFT_POINTS)
		{
			_craftPoints = 0;
		}
		
		if (value > 0)
		{
			_isSayhaRoll = true;
		}
		
		if (broadcast)
		{
			_player.sendPacket(new ExCraftInfo(_player));
		}
	}
	
	/**
	 * Subtracts a specific amount from the player's full craft points.<br>
	 * This method updates the internal point balance and sends an update packet to the {@code Player}.
	 * @param value The amount of points to remove.
	 */
	public void removeFullCraftPoints(int value)
	{
		_fullCraftPoints -= value;
		_player.sendPacket(new ExCraftInfo(_player));
	}
	
	/**
	 * Adds a specific amount of points to the crafting gauge.<br>
	 * This method updates the current craft points and handles overflow into full craft points.<br>
	 * It also sends a notification message to the player.
	 * @param value The number of points to add.
	 */
	public void addCraftPoints(int value)
	{
		if ((_craftPoints - 1) < MAX_CRAFT_POINTS)
		{
			_craftPoints += value;
		}
		
		final int fullPointsToAdd = _craftPoints / MAX_CRAFT_POINTS;
		final int pointsToRemove = MAX_CRAFT_POINTS * fullPointsToAdd;
		
		_craftPoints -= pointsToRemove;
		addFullCraftPoints(fullPointsToAdd);
		if (_fullCraftPoints >= MAX_FULL_CRAFT_POINTS)
		{
			_craftPoints = MAX_CRAFT_POINTS;
		}
		
		final SystemMessage sm = new SystemMessage(SystemMessageId.CRAFT_POINTS_S1);
		sm.addLong(value);
		_player.sendPacket(sm);
		_player.sendPacket(new ExCraftInfo(_player));
	}
	
	/**
	 * Retrieves the current amount of craft points.<br>
	 * This value represents the available points for crafting.
	 * @return the current number of {@code craftPoints}.
	 */
	public int getCraftPoints()
	{
		return _craftPoints;
	}
	
	/**
	 * Sets whether the current craft is a Sayha roll.<br>
	 * This updates the {@code _isSayhaRoll} flag for the player's random craft.
	 * @param value The boolean value to set for the Sayha roll status.
	 */
	public void setIsSayhaRoll(boolean value)
	{
		_isSayhaRoll = value;
	}
	
	/**
	 * Checks if the current random craft is a Sayha roll.
	 * @return {@code true} if it is a Sayha roll, {@code false} otherwise.
	 */
	public boolean isSayhaRoll()
	{
		return _isSayhaRoll;
	}
	
	/**
	 * Calculates the number of locked items in the reward list.<br>
	 * It iterates through all {@code RandomCraftRewardItemHolder} objects.<br>
	 * It counts how many of these holders have their locked status set to {@code true}.
	 * @return The total count of locked slots.
	 */
	public int getLockedSlotCount()
	{
		int count = 0;
		for (RandomCraftRewardItemHolder holder : _rewardList)
		{
			if (holder.isLocked())
			{
				count++;
			}
		}
		
		return count;
	}
}
