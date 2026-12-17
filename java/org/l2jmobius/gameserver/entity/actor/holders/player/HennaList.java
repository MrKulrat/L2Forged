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
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.HennaData;
import org.l2jmobius.gameserver.data.xml.HennaPatternPotentialData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.tasks.player.HennaDurationTask;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.henna.Henna;
import org.l2jmobius.gameserver.entity.item.henna.HennaPoten;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerHennaAdd;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerHennaRemove;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.BaseStat;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.UserInfoType;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Manages the hennas of a {@code Player}.<br>
 * It handles adding, removing and expiring the dyes worn in the henna slots.<br>
 * This class interacts with the database to persist the henna information.
 * @author Mobius
 */
public class HennaList
{
	private static final Logger LOGGER = Logger.getLogger(HennaList.class.getName());
	
	private static final String RESTORE_CHAR_HENNAS = "SELECT slot,symbol_id FROM character_hennas WHERE charId=? AND class_index=?";
	private static final String ADD_CHAR_HENNA = "INSERT INTO character_hennas (charId,symbol_id,slot,class_index) VALUES (?,?,?,?)";
	private static final String DELETE_CHAR_HENNA = "DELETE FROM character_hennas WHERE charId=? AND slot=? AND class_index=?";
	private static final String ADD_CHAR_HENNA_POTENS = "REPLACE INTO character_potens (charId,slot_position,poten_id,enchant_level,enchant_exp,unlock_slot) VALUES (?,?,?,?,?,?)";
	private static final String RESTORE_CHAR_HENNA_POTENS = "SELECT slot_position,poten_id,enchant_level,enchant_exp,unlock_slot FROM character_potens WHERE charId=? ORDER BY slot_position ASC";
	
	private final Player _player;
	private final HennaPoten[] _potens = new HennaPoten[4];
	private final Map<BaseStat, Integer> _baseStats = new ConcurrentHashMap<>();
	private final Map<Integer, ScheduledFuture<?>> _removeSchedules = new ConcurrentHashMap<>(3);
	
	/**
	 * Creates a new {@code HennaList} for a specific player.
	 * @param player The {@code Player} object associated with this henna list.
	 */
	public HennaList(Player player)
	{
		_player = player;
	}
	
	/**
	 * Restores the character's henna data from the database.<br>
	 * This method clears existing henna tasks and schedules new ones based on remaining duration.<br>
	 * It also applies any skills associated with the restored hennas.<br>
	 * Finally, it recalculates the player's stats based on the updated henna modifiers.
	 */
	public void restore()
	{
		restoreDyePoten();
		
		// Cancel and remove existing running tasks.
		for (Entry<Integer, ScheduledFuture<?>> entry : _removeSchedules.entrySet())
		{
			final ScheduledFuture<?> task = entry.getValue();
			if ((task != null) && !task.isCancelled() && !task.isDone())
			{
				task.cancel(true);
			}
			
			_removeSchedules.remove(entry.getKey());
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(RESTORE_CHAR_HENNAS))
		{
			statement.setInt(1, _player.getObjectId());
			statement.setInt(2, _player.getClassIndex());
			try (ResultSet rset = statement.executeQuery())
			{
				int slot;
				int symbolId;
				final long currentTime = System.currentTimeMillis();
				while (rset.next())
				{
					slot = rset.getInt("slot");
					if ((slot < 1) || (slot > getAvailableSlots()))
					{
						continue;
					}
					
					symbolId = rset.getInt("symbol_id");
					if (symbolId == 0)
					{
						continue;
					}
					
					final Henna henna = HennaData.getInstance().getHennaByDyeId(symbolId);
					if (henna == null)
					{
						continue;
					}
					
					// Task for henna duration.
					if (henna.getDuration() > 0)
					{
						final long remainingTime = _player.getVariables().getLong("HennaDuration" + slot, currentTime) - currentTime;
						if (remainingTime < 0)
						{
							remove(slot);
							continue;
						}
						
						// Add the new task.
						_removeSchedules.put(slot, ThreadPool.schedule(new HennaDurationTask(_player, slot), currentTime + remainingTime));
					}
					
					_potens[slot - 1].setHenna(henna);
					
					// Reward henna skills.
					for (Skill skill : henna.getSkills())
					{
						_player.addSkill(skill, false);
					}
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Failed restoring character " + _player + " hennas.", e);
		}
		
		// Calculate henna modifiers of this player.
		recalculate(false);
		applyDyePotenSkills();
	}
	
	/**
	 * Adds a new {@code Henna} to the specified slot.<br>
	 * This method checks if the {@code slotId} is valid and empty before proceeding.<br>
	 * It updates character stats, saves the data to the database, and handles duration tasks.
	 * @param slotId The index of the henna slot to use.
	 * @param henna The {@code Henna} object to be added.
	 * @return {@code true} if the henna was successfully added, {@code false} otherwise.
	 */
	public boolean add(int slotId, Henna henna)
	{
		if (slotId > getAvailableSlots())
		{
			return false;
		}
		{
			if (_potens[slotId - 1].getHenna() == null)
			{
				_potens[slotId - 1].setHenna(henna);
				
				// Calculate Henna modifiers of this Player.
				recalculate(true);
				
				try (Connection con = DatabaseFactory.getConnection();
					PreparedStatement statement = con.prepareStatement(ADD_CHAR_HENNA))
				{
					statement.setInt(1, _player.getObjectId());
					statement.setInt(2, henna.getDyeId());
					statement.setInt(3, slotId);
					statement.setInt(4, _player.getClassIndex());
					statement.execute();
				}
				catch (Exception e)
				{
					LOGGER.log(Level.SEVERE, "Failed saving character henna.", e);
				}
				
				// Task for henna duration.
				final int duration = henna.getDuration();
				if (duration > 0)
				{
					final long currentTime = System.currentTimeMillis();
					_player.getVariables().set("HennaDuration" + slotId, currentTime + (duration * 60000));
					_removeSchedules.put(slotId, ThreadPool.schedule(new HennaDurationTask(_player, slotId), currentTime + (duration * 60000)));
				}
				
				// Reward henna skills.
				for (Skill skill : henna.getSkills())
				{
					if (skill.getLevel() > _player.getSkillLevel(skill.getId()))
					
					{
						_player.addSkill(skill, false);
					}
				}
				
				// Send Server->Client UserInfo packet to this Player.
				_player.broadcastUserInfo(UserInfoType.BASE_STATS, UserInfoType.STAT_ABILITIES, UserInfoType.STAT_POINTS, UserInfoType.MAX_HPCPMP, UserInfoType.STATS, UserInfoType.SPEED);
				
				// Notify to scripts.
				if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_HENNA_ADD, _player))
				{
					EventDispatcher.getInstance().notifyEventAsync(new OnPlayerHennaAdd(_player, henna), _player);
				}
				
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Removes the henna from a specific slot.<br>
	 * This method updates the database and recalculates player stats.<br>
	 * It also handles dye restoration and skill removal.
	 * @param slot The index of the henna slot to clear.
	 * @return {@code true} if the henna was successfully removed, {@code false} otherwise.
	 */
	public boolean remove(int slot)
	{
		return remove(slot, true);
	}
	
	/**
	 * Removes the henna from a specific slot.<br>
	 * This method updates the character stats and handles dye restoration if applicable.
	 * @param slot The index of the henna slot to clear.
	 * @param restoreDye Whether to return the dyes to the inventory after removal.
	 * @return {@code true} if the henna was successfully removed, {@code false} otherwise.
	 */
	public boolean remove(int slot, boolean restoreDye)
	{
		if ((slot < 1) || (slot > _potens.length))
		{
			return false;
		}
		
		final Henna henna = _potens[slot - 1].getHenna();
		if (henna == null)
		{
			return false;
		}
		
		_potens[slot - 1].setHenna(null);
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(DELETE_CHAR_HENNA))
		{
			statement.setInt(1, _player.getObjectId());
			statement.setInt(2, slot);
			statement.setInt(3, _player.getClassIndex());
			statement.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Failed removing character henna.", e);
		}
		
		// Calculate Henna modifiers of this Player.
		recalculate(true);
		
		// Send Server->Client UserInfo packet to this Player.
		_player.broadcastUserInfo(UserInfoType.BASE_STATS, UserInfoType.STAT_POINTS, UserInfoType.STAT_ABILITIES, UserInfoType.MAX_HPCPMP, UserInfoType.STATS, UserInfoType.SPEED);
		
		final int cancelCount = henna.getCancelCount();
		final int hennaDuration = henna.getDuration();
		if ((cancelCount > 0) && restoreDye)
		{
			final long remainingTime = _player.getVariables().getLong("HennaDuration" + slot, 0) - System.currentTimeMillis();
			if ((remainingTime > 0) || (hennaDuration < 0))
			{
				final int dyeItemId = henna.getDyeItemId();
				_player.getInventory().addItem(ItemProcessType.RESTORE, dyeItemId, cancelCount, _player, null);
				final SystemMessage sm = new SystemMessage(SystemMessageId.YOU_HAVE_OBTAINED_S1_X_S2);
				sm.addItemName(dyeItemId);
				sm.addLong(cancelCount);
				_player.sendPacket(sm);
			}
		}
		
		_player.sendPacket(SystemMessageId.PATTERN_WAS_DELETED);
		
		// Remove henna duration task.
		if (hennaDuration > 0)
		{
			_player.getVariables().remove("HennaDuration" + slot);
			if (_removeSchedules.get(slot) != null)
			{
				_removeSchedules.get(slot).cancel(false);
				_removeSchedules.remove(slot);
			}
		}
		
		// Remove henna skills.
		for (Skill skill : henna.getSkills())
		{
			_player.removeSkill(skill, false);
		}
		
		// Notify to scripts.
		if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_HENNA_REMOVE, _player))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnPlayerHennaRemove(_player, henna), _player);
		}
		
		return true;
	}
	
	/**
	 * Cancels every pending henna duration task.<br>
	 * This method is called when the player logs out or is removed from the world.
	 */
	public void stopSchedules()
	{
		for (Entry<Integer, ScheduledFuture<?>> entry : _removeSchedules.entrySet())
		{
			final ScheduledFuture<?> task = entry.getValue();
			if ((task != null) && !task.isCancelled() && !task.isDone())
			{
				task.cancel(false);
			}
			
			_removeSchedules.remove(entry.getKey());
		}
	}
	
	/**
	 * Restores the henna potential data from the database.<br>
	 * This method populates the {@code _potens} array with saved values.<br>
	 * It also ensures all slots are initialized and applies relevant skills.
	 */
	private void restoreDyePoten()
	{
		int pos = 0;
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(RESTORE_CHAR_HENNA_POTENS))
		{
			statement.setInt(1, _player.getObjectId());
			try (ResultSet rset = statement.executeQuery())
			{
				while (rset.next())
				{
					_potens[pos] = new HennaPoten();
					_potens[pos].setSlotPosition(rset.getInt("slot_position"));
					_potens[pos].setEnchantLevel(rset.getInt("enchant_level"));
					_potens[pos].setEnchantExp(rset.getInt("enchant_exp"));
					_potens[pos].setPotenId(rset.getInt("poten_id"));
					_potens[pos].setUnlockSlot(rset.getInt("unlock_slot"));
					pos++;
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Failed restoring character " + _player + " henna potential.", e);
		}
		
		// TODO: Add in character creation.
		for (int i = pos; i < 4; i++)
		{
			_potens[i] = new HennaPoten();
			_potens[i].setSlotPosition(i + 1);
		}
		
		applyDyePotenSkills();
	}
	
	/**
	 * Saves the character's henna potentials to the database.<br>
	 * It iterates through all available potential slots.<br>
	 * Only valid potentials with a slot position greater than {@code 0} are stored.
	 */
	public void storeDyePoten()
	{
		for (int i = 0; i < 4; i++)
		{
			if ((_potens[i] != null) && (_potens[i].getSlotPosition() > 0))
			{
				try (Connection con = DatabaseFactory.getConnection();
					PreparedStatement statement = con.prepareStatement(ADD_CHAR_HENNA_POTENS))
				{
					statement.setInt(1, _player.getObjectId());
					statement.setInt(2, _potens[i].getSlotPosition());
					statement.setInt(3, _potens[i].getPotenId());
					statement.setInt(4, _potens[i].getEnchantLevel());
					statement.setInt(5, _potens[i].getEnchantExp());
					statement.setInt(6, _potens[i].getUnlockSlot());
					statement.execute();
				}
				catch (Exception e)
				{
					LOGGER.log(Level.SEVERE, "Failed saving character " + _player + " henna potential.", e);
				}
			}
		}
	}
	
	/**
	 * Applies the skills associated with Henna Potential data.<br>
	 * This method iterates through all potential slots to update active skills.<br>
	 * It removes old skills and adds new ones if they meet the required criteria.
	 */
	public void applyDyePotenSkills()
	{
		for (int i = 1; i <= _potens.length; i++)
		{
			for (int skillId : HennaPatternPotentialData.getInstance().getSkillIdsBySlotId(i))
			{
				_player.removeSkill(skillId);
			}
			
			final HennaPoten hennaPoten = _potens[i - 1];
			if (hennaPoten == null)
			{
				continue;
			}
			
			final int potenId = hennaPoten.getPotenId();
			final int activeStep = hennaPoten.getActiveStep();
			if ((potenId > 0) && (activeStep > 0))
			{
				final Skill hennaSkill = HennaPatternPotentialData.getInstance().getPotentialSkill(potenId, i, activeStep);
				if ((hennaSkill != null) && (hennaSkill.getLevel() > _player.getSkillLevel(hennaSkill.getId())))
				{
					_player.addSkill(hennaSkill, false);
				}
			}
		}
		
		_player.sendSkillList();
	}
	
	/**
	 * Calculates the number of available empty henna slots.<br>
	 * The total capacity depends on the player class level.<br>
	 * It subtracts occupied slots from the maximum allowed amount.
	 * @return The count of remaining empty henna slots.
	 */
	public int getEmptySlots()
	{
		int totalSlots = 0;
		final int playerLevel = _player.getPlayerClass().level();
		if (playerLevel == 1)
		{
			totalSlots = 2;
		}
		else if (playerLevel > 1)
		{
			totalSlots = getAvailableSlots();
		}
		
		for (int i = 0; i < _potens.length; i++)
		{
			if (_potens[i].getHenna() != null)
			{
				totalSlots--;
			}
		}
		
		if (totalSlots <= 0)
		{
			return 0;
		}
		
		return totalSlots;
	}
	
	/**
	 * Retrieves the current number of available henna slots.<br>
	 * This value is fetched from the {@code PlayerStat} object.<br>
	 * It defaults to {@code 4} if no specific value is set.
	 * @return The total count of available henna slots as an {@code int}.
	 */
	public int getAvailableSlots()
	{
		return (int) _player.getStat().getValue(Stat.HENNA_SLOTS_AVAILABLE, 4);
	}
	
	/**
	 * Retrieves a {@code Henna} object from a specific slot.<br>
	 * The valid range for the slot is between 1 and 4 inclusive.
	 * @param slot The index of the henna slot to retrieve.
	 * @return The {@code Henna} object at the given slot, or {@code null} if the slot is invalid.
	 */
	public Henna get(int slot)
	{
		final int index = slot - 1;
		if ((index < 0) || (index >= _potens.length) || (index >= getAvailableSlots()))
		{
			return null;
		}
		
		final HennaPoten poten = _potens[index];
		if (poten == null)
		{
			return null;
		}
		
		return poten.getHenna();
	}
	
	/**
	 * Retrieves the {@code HennaPoten} object for a specific slot.<br>
	 * The method checks if the provided {@code slot} is within the valid range.<br>
	 * It returns {@code null} if the index is out of bounds.
	 * @param slot The position of the henna pot to retrieve.
	 * @return The {@code HennaPoten} object at the specified slot, or {@code null} if invalid.
	 */
	public HennaPoten getPoten(int slot)
	{
		if ((slot < 1) || (slot > _potens.length))
		{
			return null;
		}
		
		return _potens[slot - 1];
	}
	
	/**
	 * Checks if the character has any active hennas.<br>
	 * It iterates through the internal henna collection.
	 * @return {@code true} if at least one non-null henna exists, otherwise {@code false}.
	 */
	public boolean hasAny()
	{
		for (HennaPoten hennaPoten : _potens)
		{
			final Henna henna = hennaPoten.getHenna();
			if (henna != null)
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Retrieves the list of {@code HennaPoten} objects.
	 * @return an array of {@code HennaPoten} objects.
	 */
	public HennaPoten[] getPotenList()
	{
		return _potens;
	}
	
	/**
	 * Retrieves the henna value for a specific base statistic.<br>
	 * It returns {@code 0} if no value is found for the given stat.
	 * @param stat The {@code BaseStat} to check.
	 * @return The integer value associated with the stat.
	 */
	public int getValue(BaseStat stat)
	{
		return _baseStats.getOrDefault(stat, 0);
	}
	
	/**
	 * Retrieves the base statistics for henna.
	 * @return a {@code Map} containing {@code BaseStat} keys and their corresponding integer values.
	 */
	public Map<BaseStat, Integer> getBaseStats()
	{
		return _baseStats;
	}
	
	/**
	 * Retrieves the current daily step for dye potential.<br>
	 * This value is stored in the player variables.<br>
	 * It returns a default value of {@code 1} if no value is set.
	 * @return The current daily step as an {@code int}.
	 */
	public int getDyePotentialDailyStep()
	{
		return _player.getVariables().getInt(PlayerVariables.DYE_POTENTIAL_DAILY_STEP, 1);
	}
	
	/**
	 * Sets the daily step for dye potential.<br>
	 * This updates the {@code PlayerVariables.DYE_POTENTIAL_DAILY_STEP} variable.
	 * @param dailyStep The new value for the daily step.
	 */
	public void setDyePotentialDailyStep(int dailyStep)
	{
		_player.getVariables().set(PlayerVariables.DYE_POTENTIAL_DAILY_STEP, dailyStep);
	}
	
	/**
	 * Retrieves the current daily count for dye potential.<br>
	 * This value is stored in the player variables.<br>
	 * It defaults to {@code 20} if no value is set.
	 * @return The integer count of dye potentials used today.
	 */
	public int getDyePotentialDailyCount()
	{
		return _player.getVariables().getInt(PlayerVariables.DYE_POTENTIAL_DAILY_COUNT, 20);
	}
	
	/**
	 * Sets the number of daily dye potential uses.<br>
	 * This updates the {@code PlayerVariables.DYE_POTENTIAL_DAILY_COUNT} variable.
	 * @param dailyCount The new count for daily dye potential uses.
	 */
	public void setDyePotentialDailyCount(int dailyCount)
	{
		_player.getVariables().set(PlayerVariables.DYE_POTENTIAL_DAILY_COUNT, dailyCount);
	}
	
	/**
	 * Retrieves the current count of daily enchantment resets for dye potential.<br>
	 * This value is stored in the player's variables.
	 * @return The number of daily enchantment resets used.
	 */
	public int getDyePotentialDailyEnchantReset()
	{
		return _player.getVariables().getInt(PlayerVariables.DYE_POTENTIAL_DAILY_COUNT_ENCHANT_RESET, 0);
	}
	
	/**
	 * Sets the daily enchantment reset count for dye potential.<br>
	 * This updates the value stored in {@code PlayerVariables}.
	 * @param val The new integer value to set.
	 */
	public void setDyePotentialDailyEnchantReset(int val)
	{
		_player.getVariables().set(PlayerVariables.DYE_POTENTIAL_DAILY_COUNT_ENCHANT_RESET, val);
	}
	
	/**
	 * Recalculates the base statistics for all active henna items.<br>
	 * It clears and rebuilds the {@code _baseStats} map by summing values from every {@code Henna}.<br>
	 * If {@code recalculatePlayerStat} is {@code true}, it also updates the player's current stats and regeneration.
	 * @param recalculatePlayerStat Determines whether to update the player's active statistics after updating henna totals.
	 */
	private void recalculate(boolean recalculatePlayerStat)
	{
		_baseStats.clear();
		for (HennaPoten hennaPoten : _potens)
		{
			final Henna henna = hennaPoten.getHenna();
			if (henna == null)
			{
				continue;
			}
			
			for (Entry<BaseStat, Integer> entry : henna.getBaseStats().entrySet())
			{
				_baseStats.merge(entry.getKey(), entry.getValue(), Integer::sum);
			}
		}
		
		if (recalculatePlayerStat)
		{
			_player.getStat().recalculateStats(true);
			_player.getStatus().startHpMpRegeneration();
		}
	}
}
