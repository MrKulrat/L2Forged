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

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.commons.util.TraceUtil;
import org.l2jmobius.gameserver.config.AchievementBoxConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.AchievementBoxStateType;
import org.l2jmobius.gameserver.entity.actor.enums.player.AchievementBoxType;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.network.serverpackets.achievementbox.ExSteadyAllBoxUpdate;
import org.l2jmobius.gameserver.network.serverpackets.achievementbox.ExSteadyBoxReward;

/**
 * Manages the state and logic for player achievement boxes.<br>
 * This class handles opening rewards, tracking progress, and updating the box status in the database.
 * @author Serenitty, nlyyn, MacuK, Rudelitobr
 */
public class AchievementBoxHolder
{
	private static final Logger LOGGER = Logger.getLogger(AchievementBoxHolder.class.getName());
	
	private static final int ACHIEVEMENT_BOX_2H = 7200000;
	private static final int ACHIEVEMENT_BOX_6H = 21600000;
	private static final int ACHIEVEMENT_BOX_12H = 43200000;
	
	private final Player _owner;
	private int _boxOwned = 1;
	private int _monsterPoints = 0;
	private int _pvpPoints = 0;
	private int _pendingBoxSlotId = 0;
	private int _pvpEndDate;
	private long _boxTimeForOpen;
	private final List<AchievementBoxInfoHolder> _achievementBox = new ArrayList<>();
	private ScheduledFuture<?> _boxOpenTask;
	
	/**
	 * Creates a new {@code AchievementBoxHolder} for a specific player.<br>
	 * This constructor links the holder to the provided {@code Player} object.
	 * @param owner The {@code Player} who owns this achievement box.
	 */
	public AchievementBoxHolder(Player owner)
	{
		_owner = owner;
	}
	
	/**
	 * Retrieves the end date for the {@code pvp} event.
	 * @return The current {@code pvpEndDate} as an integer.
	 */
	public int pvpEndDate()
	{
		return _pvpEndDate;
	}
	
	/**
	 * Adds a specific amount of points to the current monster point total.<br>
	 * This method checks if the new total reaches the required threshold for a reward.<br>
	 * If the threshold is met, it attempts to add a new box or sets the points to the maximum allowed.
	 * @param value The number of points to add.
	 */
	public void addPoints(int value)
	{
		final int newPoints = Math.min(AchievementBoxConfig.ACHIEVEMENT_BOX_POINTS_FOR_REWARD, _monsterPoints + value);
		if (newPoints >= AchievementBoxConfig.ACHIEVEMENT_BOX_POINTS_FOR_REWARD)
		{
			if (addNewBox())
			{
				_monsterPoints = 0;
			}
			else
			{
				_monsterPoints = AchievementBoxConfig.ACHIEVEMENT_BOX_POINTS_FOR_REWARD;
			}
			return;
		}
		
		_monsterPoints += value;
	}
	
	/**
	 * Adds a specific amount of PvP points to the current total.<br>
	 * This method checks if the new total meets the requirements for a reward.<br>
	 * If the threshold is met, it attempts to grant a new achievement box.
	 * @param value The number of points to add.
	 */
	public void addPvpPoints(int value)
	{
		final int newPoints = Math.min(AchievementBoxConfig.ACHIEVEMENT_BOX_PVP_POINTS_FOR_REWARD, _pvpPoints);
		while (newPoints >= AchievementBoxConfig.ACHIEVEMENT_BOX_PVP_POINTS_FOR_REWARD)
		{
			if (addNewBox())
			{
				_pvpPoints = 0;
			}
			else
			{
				_pvpPoints = AchievementBoxConfig.ACHIEVEMENT_BOX_PVP_POINTS_FOR_REWARD;
			}
			return;
		}
		
		_pvpPoints += value;
	}
	
	/**
	 * Restores the achievement box data from the database.<br>
	 * This method updates all internal fields for the {@code Player}.<br>
	 * It calls {@code tryFinishBox} and {@code refreshPvpEndDate} before loading.<br>
	 * If no record exists, it initializes a new box using {@code storeNew}.
	 */
	public void restore()
	{
		tryFinishBox();
		refreshPvpEndDate();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT * FROM achievement_box WHERE charId=?"))
		{
			ps.setInt(1, _owner.getObjectId());
			try (ResultSet rs = ps.executeQuery())
			{
				if (rs.next())
				{
					try
					{
						_boxOwned = rs.getInt("box_owned");
						_monsterPoints = rs.getInt("monster_point");
						_pvpPoints = rs.getInt("pvp_point");
						_pendingBoxSlotId = rs.getInt("pending_box");
						_boxTimeForOpen = rs.getLong("open_time");
						for (int i = 1; i <= 4; i++)
						{
							int state = rs.getInt("box_state_slot_" + i);
							int type = rs.getInt("boxtype_slot_" + i);
							if ((i == 1) && (state == 0))
							{
								state = 1;
							}
							
							final AchievementBoxInfoHolder holder = new AchievementBoxInfoHolder(i, state, type);
							_achievementBox.add(i - 1, holder);
						}
					}
					catch (Exception e)
					{
						LOGGER.warning("Could not restore Achievement box for " + _owner);
					}
				}
				else
				{
					storeNew();
					_achievementBox.add(0, new AchievementBoxInfoHolder(1, 1, 0));
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not restore achievement box for " + _owner, e);
		}
	}
	
	/**
	 * Saves a new achievement box record to the database.<br>
	 * This method inserts the current owner and progress data into the {@code achievement_box} table.<br>
	 * It handles any {@code SQLException} by logging a warning message.
	 */
	public void storeNew()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("INSERT INTO achievement_box VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)"))
		{
			ps.setInt(1, _owner.getObjectId());
			ps.setInt(2, _boxOwned);
			ps.setInt(3, _monsterPoints);
			ps.setInt(4, _pvpPoints);
			ps.setInt(5, _pendingBoxSlotId);
			ps.setLong(6, _boxTimeForOpen);
			for (int i = 0; i < 4; i++)
			{
				ps.setInt(7 + (i * 2), 0);
				ps.setInt(8 + (i * 2), 0);
			}
			
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.warning("Could not store new Archivement Box for: " + _owner);
			LOGGER.warning(TraceUtil.getStackTrace(e));
		}
	}
	
	/**
	 * Saves the current state of the achievement box to the database.<br>
	 * This method updates all relevant fields including points and slot information.<br>
	 * It uses a {@code PreparedStatement} to execute the update query.
	 */
	public void store()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("UPDATE achievement_box SET box_owned=?,monster_point=?,pvp_point=?,pending_box=?,open_time=?,box_state_slot_1=?,boxtype_slot_1=?,box_state_slot_2=?,boxtype_slot_2=?,box_state_slot_3=?,boxtype_slot_3=?,box_state_slot_4=?,boxtype_slot_4=? WHERE charId=?"))
		{
			ps.setInt(1, getBoxOwned());
			ps.setInt(2, getMonsterPoints());
			ps.setInt(3, getPvpPoints());
			ps.setInt(4, getPendingBoxSlotId());
			ps.setLong(5, getBoxOpenTime());
			for (int i = 0; i < 4; i++)
			{
				if (_achievementBox.size() >= (i + 1))
				{
					AchievementBoxInfoHolder holder = _achievementBox.get(i);
					ps.setInt(6 + (i * 2), holder == null ? 0 : holder.getState().ordinal());
					ps.setInt(7 + (i * 2), holder == null ? 0 : holder.getType().ordinal());
				}
				else
				{
					ps.setInt(6 + (i * 2), 0);
					ps.setInt(7 + (i * 2), 0);
				}
			}
			
			ps.setInt(14, _owner.getObjectId());
			ps.execute();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Could not store Achievement Box for: " + _owner, e);
		}
	}
	
	/**
	 * Retrieves the current achievement box information.
	 * @return a {@code List} of {@code AchievementBoxInfoHolder} objects.
	 */
	public List<AchievementBoxInfoHolder> getAchievementBox()
	{
		return _achievementBox;
	}
	
	/**
	 * Attempts to add a new achievement box to the player.<br>
	 * It searches for an available slot and assigns a random time type.<br>
	 * The method updates the state and notifies the client if successful.
	 * @return {@code true} if a new box was successfully added, otherwise {@code false}.
	 */
	public boolean addNewBox()
	{
		AchievementBoxInfoHolder free = null;
		int id = -1;
		for (int i = 1; i <= getBoxOwned(); i++)
		{
			final AchievementBoxInfoHolder holder = getAchievementBox().get(i - 1);
			if (holder.getState() == AchievementBoxStateType.AVAILABLE)
			{
				free = holder;
				id = i;
				break;
			}
		}
		
		if (free != null)
		{
			int rnd = Rnd.get(0, 100);
			free.setType(rnd < 12 ? AchievementBoxType.BOX_12H : rnd < 40 ? AchievementBoxType.BOX_6H : AchievementBoxType.BOX_2H);
			switch (free.getType())
			{
				case BOX_2H:
				case BOX_6H:
				case BOX_12H:
				{
					free.setState(AchievementBoxStateType.OPEN);
					getAchievementBox().remove(id - 1);
					getAchievementBox().add(id - 1, free);
					sendBoxUpdate();
					break;
				}
			}
			
			return true;
		}
		
		return false;
	}
	
	/**
	 * Opens a specific achievement box based on the provided slot index.<br>
	 * This method checks if the box is available and starts the unlocking process.<br>
	 * It updates the state of the box to {@code UNLOCK_IN_PROGRESS} and sets the required time.
	 * @param slotId The 1-based index of the achievement box to open.
	 */
	public void openBox(int slotId)
	{
		if (slotId > getBoxOwned())
		{
			return;
		}
		
		final AchievementBoxInfoHolder holder = getAchievementBox().get(slotId - 1);
		if ((holder == null) || (_boxTimeForOpen != 0))
		{
			return;
		}
		
		_pendingBoxSlotId = slotId;
		
		switch (holder.getType())
		{
			case BOX_2H:
			{
				setBoxTimeForOpen(ACHIEVEMENT_BOX_2H);
				holder.setState(AchievementBoxStateType.UNLOCK_IN_PROGRESS);
				getAchievementBox().remove(slotId - 1);
				getAchievementBox().add(slotId - 1, holder);
				sendBoxUpdate();
				break;
			}
			case BOX_6H:
			{
				setBoxTimeForOpen(ACHIEVEMENT_BOX_6H);
				holder.setState(AchievementBoxStateType.UNLOCK_IN_PROGRESS);
				getAchievementBox().remove(slotId - 1);
				getAchievementBox().add(slotId - 1, holder);
				sendBoxUpdate();
				break;
			}
			case BOX_12H:
			{
				setBoxTimeForOpen(ACHIEVEMENT_BOX_12H);
				holder.setState(AchievementBoxStateType.UNLOCK_IN_PROGRESS);
				getAchievementBox().remove(slotId - 1);
				getAchievementBox().add(slotId - 1, holder);
				sendBoxUpdate();
				break;
			}
		}
	}
	
	/**
	 * Skips the waiting time for a specific achievement box.<br>
	 * This method consumes a fee to unlock a box immediately.<br>
	 * It checks if the requested slot is valid before processing.
	 * @param slotId The index of the box to open.
	 * @param fee The amount of currency required to skip the time.
	 */
	public void skipBoxOpenTime(int slotId, long fee)
	{
		if (slotId > getBoxOwned())
		{
			return;
		}
		
		final AchievementBoxInfoHolder holder = getAchievementBox().get(slotId - 1);
		if ((holder != null) && _owner.destroyItemByItemId(ItemProcessType.FEE, Inventory.LCOIN_ID, fee, _owner, true))
		{
			if (_pendingBoxSlotId == slotId)
			{
				cancelTask();
			}
			
			finishAndUnlockChest(slotId);
		}
	}
	
	/**
	 * Sets the time when a box can be opened.<br>
	 * This method updates the internal timer based on the provided duration.<br>
	 * It returns {@code false} if there is an active task already running.<br>
	 * Otherwise, it returns {@code true}.
	 * @param time The amount of time to add to the current system time.
	 * @return {@code true} if the time was successfully updated, or {@code false} otherwise.
	 */
	public boolean setBoxTimeForOpen(long time)
	{
		if ((_boxOpenTask != null) && !(_boxOpenTask.isDone() || _boxOpenTask.isCancelled()))
		{
			return false;
		}
		
		_boxTimeForOpen = System.currentTimeMillis() + time;
		return true;
	}
	
	/**
	 * Attempts to complete the current achievement box.<br>
	 * This method checks if the required time has passed and if the owner is online.<br>
	 * If both conditions are met, it calls {@code finishAndUnlockChest}.
	 */
	public void tryFinishBox()
	{
		if ((_boxTimeForOpen == 0) || (_boxTimeForOpen >= System.currentTimeMillis()))
		{
			return;
		}
		
		if ((_owner == null) || !_owner.isOnline())
		{
			return;
		}
		
		final AchievementBoxInfoHolder holder = getAchievementBox().get(_pendingBoxSlotId - 1);
		if (holder != null)
		{
			finishAndUnlockChest(_pendingBoxSlotId);
		}
	}
	
	/**
	 * Retrieves the number of boxes owned by the player.
	 * @return The total count of boxes owned.
	 */
	public int getBoxOwned()
	{
		return _boxOwned;
	}
	
	/**
	 * Retrieves the current number of monster points.
	 * @return The total amount of monster points.
	 */
	public int getMonsterPoints()
	{
		return _monsterPoints;
	}
	
	/**
	 * Retrieves the current amount of PVP points.
	 * @return The total number of {@code pvpPoints}.
	 */
	public int getPvpPoints()
	{
		return _pvpPoints;
	}
	
	/**
	 * Retrieves the ID of the box slot currently awaiting an action.<br>
	 * This value is used to track which specific slot is being processed.
	 * @return The {@code int} identifier for the pending box slot.
	 */
	public int getPendingBoxSlotId()
	{
		return _pendingBoxSlotId;
	}
	
	/**
	 * Retrieves the time remaining until the box can be opened.<br>
	 * This value is used to track the cooldown for opening a specific achievement box.
	 * @return The current open time as a {@code long}.
	 */
	public long getBoxOpenTime()
	{
		return _boxTimeForOpen;
	}
	
	/**
	 * Completes the process for a specific achievement box.<br>
	 * This method unlocks the chest and sets its state to {@code RECEIVE_REWARD}.<br>
	 * It updates the pending status if the provided ID matches the current pending slot.
	 * @param id The unique identifier of the achievement box to finish.
	 */
	public void finishAndUnlockChest(int id)
	{
		if (id > getBoxOwned())
		{
			return;
		}
		
		if (_pendingBoxSlotId == id)
		{
			_boxTimeForOpen = 0;
			_pendingBoxSlotId = 0;
		}
		
		getAchievementBox().get(id - 1).setState(AchievementBoxStateType.RECEIVE_REWARD);
		sendBoxUpdate();
	}
	
	/**
	 * Sends a packet to the player owner.<br>
	 * This updates the client with all current achievement box information.
	 */
	public void sendBoxUpdate()
	{
		_owner.sendPacket(new ExSteadyAllBoxUpdate(_owner));
	}
	
	/**
	 * Cancels the scheduled task for opening a box.<br>
	 * This method checks if {@code _boxOpenTask} is not {@code null}.<br>
	 * It then calls {@code cancel(false)} on the task and sets it to {@code null}.
	 */
	public void cancelTask()
	{
		if (_boxOpenTask == null)
		{
			return;
		}
		
		_boxOpenTask.cancel(false);
		_boxOpenTask = null;
	}
	
	/**
	 * Unlocks a specific achievement box slot.<br>
	 * This method checks if the {@code slotId} is valid and owned by the player.<br>
	 * It handles payment requirements for slots 2, 3, and 4.<br>
	 * If successful, it creates a new locked box and updates the player.
	 * @param slotId The unique identifier of the slot to unlock.
	 */
	public void unlockSlot(int slotId)
	{
		if (((slotId - 1) != getBoxOwned()) || (slotId > 4))
		{
			return;
		}
		
		boolean paidSlot = false;
		switch (slotId)
		{
			case 2:
			{
				if (_owner.reduceAdena(ItemProcessType.FEE, 100000000, _owner, true))
				{
					paidSlot = true;
				}
				break;
			}
			case 3:
			{
				if (_owner.destroyItemByItemId(ItemProcessType.FEE, Inventory.LCOIN_ID, 2000, _owner, true))
				{
					paidSlot = true;
				}
				break;
			}
			case 4:
			{
				if (_owner.destroyItemByItemId(ItemProcessType.FEE, Inventory.LCOIN_ID, 8000, _owner, true))
				{
					paidSlot = true;
				}
				break;
			}
		}
		
		if (paidSlot)
		{
			_boxOwned = slotId;
			final AchievementBoxInfoHolder holder = new AchievementBoxInfoHolder(slotId, 1, 0);
			holder.setState(AchievementBoxStateType.AVAILABLE);
			holder.setType(AchievementBoxType.LOCKED);
			getAchievementBox().add(slotId - 1, holder);
			sendBoxUpdate();
		}
	}
	
	/**
	 * Grants a random reward to the player for a specific achievement box.<br>
	 * This method checks if the box at {@code slotId} is ready to be claimed.<br>
	 * It determines the reward based on the box type and adds it to the owner's inventory.
	 * @param slotId The index of the achievement box slot.
	 */
	public void getReward(int slotId)
	{
		final AchievementBoxInfoHolder holder = getAchievementBox().get(slotId - 1);
		if (holder.getState() != AchievementBoxStateType.RECEIVE_REWARD)
		{
			return;
		}
		
		final int rnd = Rnd.get(100);
		ItemHolder reward = null;
		switch (holder.getType())
		{
			case BOX_2H:
			{
				if (rnd < 3)
				{
					reward = new ItemHolder(Rnd.get(72084, 72102), 1);
				}
				else if (rnd < 30)
				{
					reward = new ItemHolder(93274, 5); // Sayha Cookie
				}
				else if (rnd < 70)
				{
					reward = new ItemHolder(90907, 250); // Soulshot Ticket
				}
				else
				{
					reward = new ItemHolder(3031, 50); // Spirit Ore
				}
				break;
			}
			case BOX_6H:
			{
				if (rnd < 10)
				{
					reward = new ItemHolder(Rnd.get(72084, 72102), 1);
				}
				else if (rnd < 30)
				{
					reward = new ItemHolder(93274, 10); // Sayha Cookie
				}
				else if (rnd < 70)
				{
					reward = new ItemHolder(90907, 500); // Soulshot Ticket
				}
				else
				{
					reward = new ItemHolder(3031, 100); // Spirit Ore
				}
				break;
			}
			case BOX_12H:
			{
				if (rnd < 20)
				{
					reward = new ItemHolder(Rnd.get(72084, 72102), 1);
				}
				else if (rnd < 30)
				{
					reward = new ItemHolder(93274, 20); // Sayha Cookie
				}
				else if (rnd < 70)
				{
					reward = new ItemHolder(90907, 1000); // Soulshot Ticket
				}
				else
				{
					reward = new ItemHolder(3031, 200); // Spirit Ore
				}
				break;
			}
		}
		
		holder.setState(AchievementBoxStateType.AVAILABLE);
		holder.setType(AchievementBoxType.LOCKED);
		sendBoxUpdate();
		if (reward != null)
		{
			_owner.addItem(ItemProcessType.REWARD, reward, _owner, true);
			_owner.sendPacket(new ExSteadyBoxReward(slotId, reward.getId(), reward.getCount()));
		}
	}
	
	/**
	 * Updates the {@code _pvpEndDate} value based on the current system time.<br>
	 * It calculates the timestamp for the first day of the next month at 6 AM.<br>
	 * This ensures the PvP period is refreshed correctly.
	 */
	public void refreshPvpEndDate()
	{
		final long currentTime = System.currentTimeMillis();
		final Calendar calendar = Calendar.getInstance();
		calendar.setTimeInMillis(currentTime);
		calendar.set(Calendar.DAY_OF_MONTH, 1);
		calendar.set(Calendar.HOUR_OF_DAY, 6);
		if (calendar.getTimeInMillis() < currentTime)
		{
			calendar.add(Calendar.MONTH, 1);
		}
		
		_pvpEndDate = (int) (calendar.getTimeInMillis() / 1000);
	}
}
