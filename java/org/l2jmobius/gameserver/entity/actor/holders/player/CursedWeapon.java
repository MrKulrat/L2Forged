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
import java.sql.SQLException;
import java.util.concurrent.ScheduledFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.PartyMessageType;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.managers.CursedWeaponsManager;
import org.l2jmobius.gameserver.mechanics.skill.CommonSkill;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.Earthquake;
import org.l2jmobius.gameserver.network.serverpackets.ExRedSky;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Represents a cursed weapon held by a {@code Player}.<br>
 * This class manages the unique effects and behaviors associated with cursed items.<br>
 * It handles specific mechanics such as environmental changes or special skills.
 */
public class CursedWeapon
{
	private static final Logger LOGGER = Logger.getLogger(CursedWeapon.class.getName());
	
	// _name is the name of the cursed weapon associated with its ID.
	private final String _name;
	// _itemId is the Item ID of the cursed weapon.
	private final int _itemId;
	// _skillId is the skills ID.
	private final int _skillId;
	private final int _skillMaxLevel;
	private int _dropRate;
	private int _duration;
	private int _durationLost;
	private int _disapearChance;
	private int _stageKills;
	
	// This should be false unless if the cursed weapon is dropped, in that case it would be true.
	private boolean _isDropped = false;
	
	// This sets the cursed weapon status to true only if a player has the cursed weapon, otherwise this should be false.
	private boolean _isActivated = false;
	private ScheduledFuture<?> _removeTask;
	
	private int _nbKills = 0;
	long _endTime = 0;
	
	private int _playerId = 0;
	protected Player _player = null;
	private Item _item = null;
	private int _playerReputation = 0;
	private int _playerPkKills = 0;
	protected int transformationId = 0;
	
	/**
	 * Creates a new instance of a {@code CursedWeapon}.<br>
	 * This constructor initializes the weapon with its unique properties.
	 * @param itemId The unique identifier for the item.
	 * @param skillId The ID of the skill associated with this cursed weapon.
	 * @param name The display name of the cursed weapon.
	 */
	public CursedWeapon(int itemId, int skillId, String name)
	{
		_name = name;
		_itemId = itemId;
		_skillId = skillId;
		_skillMaxLevel = SkillData.getInstance().getMaxLevel(_skillId);
	}
	
	/**
	 * Handles the removal and cleanup of a cursed weapon.<br>
	 * If the player is online, it removes the item from their inventory and restores stats.<br>
	 * If the player is offline, it deletes the item and updates character data in the database.<br>
	 * It also cleans up any active tasks and resets internal state variables.
	 */
	public void endOfLife()
	{
		if (_isActivated)
		{
			if ((_player != null) && _player.isOnline())
			{
				// Remove from player
				LOGGER.info(_name + " being removed online.");
				_player.abortAttack();
				
				_player.setReputation(_playerReputation);
				_player.setPkKills(_playerPkKills);
				_player.setCursedWeaponEquippedId(0);
				removeSkill();
				
				// Remove
				_player.getInventory().unEquipItemInBodySlot(BodyPart.LR_HAND);
				_player.storeMe();
				
				// Destroy
				_player.getInventory().destroyItemByItemId(ItemProcessType.NONE, _itemId, 1, _player, null);
				_player.sendItemList();
				_player.broadcastUserInfo();
			}
			else
			{
				// Remove from Db
				LOGGER.info(_name + " being removed offline.");
				
				try (Connection con = DatabaseFactory.getConnection();
					PreparedStatement del = con.prepareStatement("DELETE FROM items WHERE owner_id=? AND item_id=?");
					PreparedStatement ps = con.prepareStatement("UPDATE characters SET reputation=?, pkkills=? WHERE charId=?"))
				{
					// Delete the item
					del.setInt(1, _playerId);
					del.setInt(2, _itemId);
					if (del.executeUpdate() != 1)
					{
						LOGGER.warning("Error while deleting itemId " + _itemId + " from userId " + _playerId);
					}
					
					// Restore the reputation
					ps.setInt(1, _playerReputation);
					ps.setInt(2, _playerPkKills);
					ps.setInt(3, _playerId);
					if (ps.executeUpdate() != 1)
					{
						LOGGER.warning("Error while updating karma & pkkills for userId " + _playerId);
					}
				}
				catch (Exception e)
				{
					LOGGER.log(Level.WARNING, "Could not delete : " + e.getMessage(), e);
				}
			}
		}
		else
		{
			// either this cursed weapon is in the inventory of someone who has another cursed weapon equipped,
			// OR this cursed weapon is on the ground.
			if ((_player != null) && (_player.getInventory().getItemByItemId(_itemId) != null))
			{
				// Destroy
				_player.getInventory().destroyItemByItemId(ItemProcessType.NONE, _itemId, 1, _player, null);
				_player.sendItemList();
				_player.broadcastUserInfo();
			}
			// is dropped on the ground
			else if (_item != null)
			{
				_item.decayMe();
				LOGGER.info(_name + " item has been removed from World.");
			}
		}
		
		// Delete infos from table if any.
		CursedWeaponsManager.removeFromDb(_itemId);
		
		final SystemMessage sm = new SystemMessage(SystemMessageId.S1_HAS_DISAPPEARED);
		sm.addItemName(_itemId);
		CursedWeaponsManager.announce(sm);
		
		// Reset state
		cancelTask();
		_isActivated = false;
		_isDropped = false;
		_endTime = 0;
		_player = null;
		_playerId = 0;
		_playerReputation = 0;
		_playerPkKills = 0;
		_item = null;
		_nbKills = 0;
	}
	
	/**
	 * Cancels the scheduled removal task.<br>
	 * This method checks if {@code _removeTask} is not {@code null}.<br>
	 * If it exists, it calls {@code cancel(true)} and sets the reference to {@code null}.
	 */
	private void cancelTask()
	{
		if (_removeTask != null)
		{
			_removeTask.cancel(true);
			_removeTask = null;
		}
	}
	
	private class RemoveTask implements Runnable
	{
		protected RemoveTask()
		{
		}
		
		@Override
		public void run()
		{
			if (System.currentTimeMillis() >= _endTime)
			{
				endOfLife();
			}
		}
	}
	
	/**
	 * Handles the logic for dropping an item when a target is defeated.<br>
	 * This method is called to process loot for a specific {@code Player}.
	 * @param attackable The entity that was defeated.
	 * @param player The player who received the drop.
	 */
	private void dropIt(Attackable attackable, Player player)
	{
		dropIt(attackable, player, null, true);
	}
	
	/**
	 * Handles the logic for dropping a cursed weapon.<br>
	 * It determines whether to drop the item from an {@code Attackable} or from a {@code Player}.<br>
	 * If dropped by a monster, it triggers world effects like RedSky and Earthquake.<br>
	 * If dropped by a player death, it updates reputation and removes skills.
	 * @param attackable The entity that drops the item.
	 * @param player The player who interacts with or receives the drop.
	 * @param killer The creature responsible for the kill.
	 * @param fromMonster A boolean indicating if the source is a monster.
	 */
	private void dropIt(Attackable attackable, Player player, Creature killer, boolean fromMonster)
	{
		_isActivated = false;
		if (fromMonster)
		{
			_item = attackable.dropItem(player, _itemId, 1);
			_item.setDropTime(0); // Prevent item from being removed by ItemsAutoDestroy.
			
			// RedSky and Earthquake
			final ExRedSky rs = new ExRedSky(10);
			final Earthquake eq = new Earthquake(player.getX(), player.getY(), player.getZ(), 14, 3);
			World.broadcastToAllOnlinePlayers(rs);
			World.broadcastToAllOnlinePlayers(eq);
		}
		else
		{
			_item = _player.getInventory().getItemByItemId(_itemId);
			_player.dropItem(ItemProcessType.DEATH, _item, killer, true);
			_player.setReputation(_playerReputation);
			_player.setPkKills(_playerPkKills);
			_player.setCursedWeaponEquippedId(0);
			removeSkill();
			_player.abortAttack();
			
			// Item item = _player.getInventory().getItemByItemId(_itemId);
			// _player.getInventory().dropItem("DieDrop", item, _player, null);
			// _player.getInventory().getItemByItemId(_itemId).dropMe(_player, _player.getX(), _player.getY(), _player.getZ());
		}
		
		_isDropped = true;
		final SystemMessage sm = new SystemMessage(SystemMessageId.S2_HAS_APPEARED_IN_S1_THE_TREASURE_CHEST_CONTAINS_S2_ADENA_FIXED_REWARD_S3_ADDITIONAL_REWARD_S4_THE_ADENA_WILL_BE_GIVEN_TO_THE_LAST_OWNER_AT_23_59);
		if (player != null)
		{
			sm.addZoneName(player.getX(), player.getY(), player.getZ()); // Region Name
		}
		else if (_player != null)
		{
			sm.addZoneName(_player.getX(), _player.getY(), _player.getZ()); // Region Name
		}
		else
		{
			sm.addZoneName(killer.getX(), killer.getY(), killer.getZ()); // Region Name
		}
		
		sm.addItemName(_itemId);
		CursedWeaponsManager.announce(sm); // in the Hot Spring region
	}
	
	/**
	 * This method handles the logic when a player logs into the server with a cursed weapon.<br>
	 * It applies transformations and skills to the player.<br>
	 * It also sends system messages to announce the login and show remaining usage time.
	 */
	public void cursedOnLogin()
	{
		doTransform();
		giveSkill();
		
		final SystemMessage msg = new SystemMessage(SystemMessageId.THE_S2_S_OWNER_IS_IN_S1_THE_TREASURE_CHEST_CONTAINS_S2_ADENA_FIXED_REWARD_S3_ADDITIONAL_REWARD_S4_THE_ADENA_WILL_BE_GIVEN_TO_THE_LAST_OWNER_AT_23_59);
		msg.addZoneName(_player.getX(), _player.getY(), _player.getZ());
		final int cursedWeaponEquippedId = _player.getCursedWeaponEquippedId();
		msg.addItemName(cursedWeaponEquippedId);
		CursedWeaponsManager.announce(msg);
		
		final CursedWeapon cw = CursedWeaponsManager.getInstance().getCursedWeapon(cursedWeaponEquippedId);
		final SystemMessage msg2 = new SystemMessage(SystemMessageId.S1_HAS_S2_MIN_OF_USAGE_TIME_REMAINING);
		final int timeLeft = (int) (cw.getTimeLeft() / 60000);
		msg2.addItemName(cursedWeaponEquippedId);
		msg2.addInt(timeLeft);
		_player.sendPacket(msg2);
	}
	
	/**
	 * Grants a specific skill to the player based on their current progress.<br>
	 * The skill level is calculated using {@code _nbKills} and {@code _stageKills}.<br>
	 * It also adds specific transform skills like {@code VOID_BURST} and {@code VOID_FLOW}.<br>
	 * Finally, it sends the updated skill list to the player.
	 */
	public void giveSkill()
	{
		int level = 1 + (_nbKills / _stageKills);
		if (level > _skillMaxLevel)
		{
			level = _skillMaxLevel;
		}
		
		final Skill skill = SkillData.getInstance().getSkill(_skillId, level);
		_player.addSkill(skill, false);
		
		// Void Burst, Void Flow.
		_player.addTransformSkill(CommonSkill.VOID_BURST.getSkill());
		_player.addTransformSkill(CommonSkill.VOID_FLOW.getSkill());
		_player.sendSkillList();
	}
	
	/**
	 * Handles the transformation logic for the player.<br>
	 * It determines the correct {@code transformationId} based on the item ID.<br>
	 * If the player is already transformed, it schedules a new transformation after 500ms.<br>
	 * Otherwise, it applies the transformation immediately.
	 */
	public void doTransform()
	{
		if (_itemId == 8689)
		{
			transformationId = 302;
		}
		else if (_itemId == 8190)
		{
			transformationId = 301;
		}
		
		if (_player.isTransformed())
		{
			_player.stopTransformation(true);
			
			ThreadPool.schedule(() -> _player.transform(transformationId, true), 500);
		}
		else
		{
			_player.transform(transformationId, true);
		}
	}
	
	/**
	 * Removes a specific skill from the player.<br>
	 * This method also reverts any transformations and updates the player's skill list.
	 */
	public void removeSkill()
	{
		_player.removeSkill(_skillId);
		_player.untransform();
		_player.sendSkillList();
	}
	
	/**
	 * Re-activates the cursed weapon status.<br>
	 * Sets the {@code _isActivated} flag to {@code true}.<br>
	 * Checks if the duration has expired and calls {@code endOfLife} if necessary.<br>
	 * Schedules a new task to remove the effect based on the remaining time.
	 */
	public void reActivate()
	{
		_isActivated = true;
		if ((_endTime - System.currentTimeMillis()) <= 0)
		{
			endOfLife();
		}
		else
		{
			_removeTask = ThreadPool.scheduleAtFixedRate(new RemoveTask(), _durationLost * 12000, _durationLost * 12000);
		}
	}
	
	/**
	 * Determines if the item should drop based on a random chance.<br>
	 * If successful, it triggers the drop and starts a life task.
	 * @param attackable The {@code Attackable} entity involved in the action.
	 * @param player The {@code Player} who triggered the event.
	 * @return {@code true} if the item dropped successfully, {@code false} otherwise.
	 */
	public boolean checkDrop(Attackable attackable, Player player)
	{
		if (Rnd.get(100000) < _dropRate)
		{
			// Drop the item
			dropIt(attackable, player);
			
			// Start the Life Task.
			_endTime = System.currentTimeMillis() + (_duration * 60000);
			_removeTask = ThreadPool.scheduleAtFixedRate(new RemoveTask(), _durationLost * 12000, _durationLost * 12000);
			return true;
		}
		
		return false;
	}
	
	/**
	 * Activates the cursed weapon for a specific player.<br>
	 * The method ensures the player is unmounted before proceeding.<br>
	 * It updates player stats, applies transformations, and equips the item.<br>
	 * A global announcement is sent to notify other players of the activation.
	 * @param player The {@code Player} who will equip the cursed weapon.
	 * @param item The {@code Item} being activated by the player.
	 */
	public void activate(Player player, Item item)
	{
		// If the player is mounted, attempt to unmount first.
		// Only allow picking up the cursed weapon if unmounting is successful.
		if (player.isMounted() && !player.dismount())
		{
			// TODO: Verify the following system message, may still be custom.
			player.sendPacket(new SystemMessage(SystemMessageId.YOU_HAVE_FAILED_TO_PICK_UP_S1).addItemName(item));
			player.dropItem(ItemProcessType.DROP, item, null, true);
			return;
		}
		
		_isActivated = true;
		
		// Player holding it data.
		_player = player;
		_playerId = _player.getObjectId();
		_playerReputation = _player.getReputation();
		_playerPkKills = _player.getPkKills();
		saveData();
		
		// Change player stats
		_player.setCursedWeaponEquippedId(_itemId);
		_player.setReputation(-9999999);
		_player.setPkKills(0);
		if (_player.isInParty())
		{
			_player.getParty().removePartyMember(_player, PartyMessageType.EXPELLED);
		}
		
		// Disable all skills during transformation.
		doTransform();
		
		// Add skill
		giveSkill();
		
		// Equip with the weapon.
		_item = item;
		_player.getInventory().equipItem(_item);
		SystemMessage sm = new SystemMessage(SystemMessageId.S1_EQUIPPED);
		sm.addItemName(_item);
		_player.sendPacket(sm);
		
		// Fully heal player
		_player.setCurrentHpMp(_player.getMaxHp(), _player.getMaxMp());
		_player.setCurrentCp(_player.getMaxCp());
		
		// Refresh inventory
		_player.sendItemList();
		
		// Refresh player stats
		_player.broadcastUserInfo();
		
		ThreadPool.schedule(() -> _player.broadcastPacket(new SocialAction(_player.getObjectId(), 17)), 300);
		
		sm = new SystemMessage(SystemMessageId.THE_S2_S_OWNER_HAS_APPEARED_IN_S1_THE_TREASURE_CHEST_CONTAINS_S2_ADENA_FIXED_REWARD_S3_ADDITIONAL_REWARD_S4_THE_ADENA_WILL_BE_GIVEN_TO_THE_LAST_OWNER_AT_23_59);
		sm.addZoneName(_player.getX(), _player.getY(), _player.getZ()); // Region Name
		sm.addItemName(_item);
		CursedWeaponsManager.announce(sm);
	}
	
	/**
	 * Saves the current weapon data to the database.<br>
	 * This method removes old records for the item and inserts new ones if active.<br>
	 * It handles {@code SQLException} by logging a severe error.
	 */
	public void saveData()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement del = con.prepareStatement("DELETE FROM cursed_weapons WHERE itemId = ?");
			PreparedStatement ps = con.prepareStatement("INSERT INTO cursed_weapons (itemId, charId, playerReputation, playerPkKills, nbKills, endTime) VALUES (?, ?, ?, ?, ?, ?)"))
		{
			// Delete previous datas
			del.setInt(1, _itemId);
			del.executeUpdate();
			
			if (_isActivated)
			{
				ps.setInt(1, _itemId);
				ps.setInt(2, _playerId);
				ps.setInt(3, _playerReputation);
				ps.setInt(4, _playerPkKills);
				ps.setInt(5, _nbKills);
				ps.setLong(6, _endTime);
				ps.executeUpdate();
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "CursedWeapon: Failed to save data.", e);
		}
	}
	
	/**
	 * Handles the logic for dropping the item after a kill.<br>
	 * It checks if the item should disappear based on {@code _disapearChance}.<br>
	 * If it does not disappear, it drops the item and resets the player stats.
	 * @param killer The {@code Creature} that killed the target.
	 */
	public void dropIt(Creature killer)
	{
		if (Rnd.get(100) <= _disapearChance)
		{
			// Remove it
			endOfLife();
		}
		else
		{
			// Unequip & Drop
			dropIt(null, null, killer, false);
			
			// Reset player stats
			_player.setReputation(_playerReputation);
			_player.setPkKills(_playerPkKills);
			_player.setCursedWeaponEquippedId(0);
			removeSkill();
			
			_player.abortAttack();
			
			_player.broadcastUserInfo();
		}
	}
	
	/**
	 * Increments the total number of kills for this cursed weapon.<br>
	 * Updates the player's PK kills and refreshes their user information if they are online.<br>
	 * Checks if a new skill should be granted based on the current kill count.<br>
	 * Reduces the remaining time-to-live of the weapon and saves the data.
	 */
	public void increaseKills()
	{
		_nbKills++;
		
		if ((_player != null) && _player.isOnline())
		{
			_player.setPkKills(_nbKills);
			_player.updateUserInfo();
			if (((_nbKills % _stageKills) == 0) && (_nbKills <= (_stageKills * (_skillMaxLevel - 1))))
			{
				giveSkill();
			}
		}
		
		// Reduce time-to-live
		_endTime -= _durationLost * 60000;
		saveData();
	}
	
	/**
	 * Sets the probability that the item will disappear.<br>
	 * This value is used to determine if the item vanishes after use.
	 * @param disapearChance The chance percentage for the item to disappear.
	 */
	public void setDisapearChance(int disapearChance)
	{
		_disapearChance = disapearChance;
	}
	
	/**
	 * Sets the probability of an item dropping.<br>
	 * This value determines how often a drop occurs.
	 * @param dropRate The new drop rate value.
	 */
	public void setDropRate(int dropRate)
	{
		_dropRate = dropRate;
	}
	
	/**
	 * Sets the active duration for this object.<br>
	 * The value is stored in the internal {@code _duration} field.
	 * @param duration The new duration value to set.
	 */
	public void setDuration(int duration)
	{
		_duration = duration;
	}
	
	/**
	 * Sets the amount of time lost for this object.<br>
	 * This value is stored in the {@code _durationLost} field.
	 * @param durationLost The amount of time to be lost.
	 */
	public void setDurationLost(int durationLost)
	{
		_durationLost = durationLost;
	}
	
	/**
	 * Sets the number of kills required for the current stage.<br>
	 * This updates the {@code _stageKills} field.
	 * @param stageKills The new number of kills to set.
	 */
	public void setStageKills(int stageKills)
	{
		_stageKills = stageKills;
	}
	
	/**
	 * Sets the total number of kills for this object.<br>
	 * This updates the internal {@code _nbKills} field.
	 * @param nbKills The new number of kills to set.
	 */
	public void setNbKills(int nbKills)
	{
		_nbKills = nbKills;
	}
	
	/**
	 * Sets the unique identifier for the player.<br>
	 * This value is stored in the internal {@code _playerId} field.
	 * @param playerId The unique ID of the player to set.
	 */
	public void setPlayerId(int playerId)
	{
		_playerId = playerId;
	}
	
	/**
	 * Updates the reputation value for a specific player.<br>
	 * This method sets the internal {@code _playerReputation} field.
	 * @param playerReputation The new reputation value to assign to the player.
	 */
	public void setPlayerReputation(int playerReputation)
	{
		_playerReputation = playerReputation;
	}
	
	/**
	 * Updates the number of Player Kill (PK) kills for the player.<br>
	 * This method sets the {@code _playerPkKills} field to a new value.
	 * @param playerPkKills The new number of PK kills to assign.
	 */
	public void setPlayerPkKills(int playerPkKills)
	{
		_playerPkKills = playerPkKills;
	}
	
	/**
	 * Updates the activation status of this object.<br>
	 * Sets the internal state to {@code true} or {@code false}.
	 * @param isActivated The new activation status.
	 */
	public void setActivated(boolean isActivated)
	{
		_isActivated = isActivated;
	}
	
	/**
	 * Updates the dropped status of the object.<br>
	 * Sets the internal {@code _isDropped} flag to the provided value.
	 * @param isDropped The new drop status to set.
	 */
	public void setDropped(boolean isDropped)
	{
		_isDropped = isDropped;
	}
	
	/**
	 * Sets the expiration time for this object.<br>
	 * This value is stored in the {@code _endTime} field.
	 * @param endTime The timestamp representing when the effect ends.
	 */
	public void setEndTime(long endTime)
	{
		_endTime = endTime;
	}
	
	/**
	 * Sets the {@code Player} associated with this object.<br>
	 * This method updates the internal {@code _player} field.
	 * @param player The {@code Player} to set.
	 */
	public void setPlayer(Player player)
	{
		_player = player;
	}
	
	/**
	 * Sets the {@code Item} associated with this object.<br>
	 * This method updates the internal {@code _item} field.
	 * @param item The {@code Item} to set.
	 */
	public void setItem(Item item)
	{
		_item = item;
	}
	
	/**
	 * Checks if the cursed weapon is currently active.
	 * @return {@code true} if activated, {@code false} otherwise.
	 */
	public boolean isActivated()
	{
		return _isActivated;
	}
	
	/**
	 * Checks if the item has been dropped.
	 * @return {@code true} if the item is currently dropped, {@code false} otherwise.
	 */
	public boolean isDropped()
	{
		return _isDropped;
	}
	
	/**
	 * Retrieves the end time of the current effect.
	 * @return The end time as a {@code long}.
	 */
	public long getEndTime()
	{
		return _endTime;
	}
	
	/**
	 * Retrieves the name of the cursed weapon.
	 * @return The {@code String} name of the weapon.
	 */
	public String getName()
	{
		return _name;
	}
	
	/**
	 * Retrieves the unique identifier for this item.
	 * @return The {@code int} ID of the item.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Retrieves the unique identifier for the skill.
	 * @return The {@code int} value of the skill ID.
	 */
	public int getSkillId()
	{
		return _skillId;
	}
	
	/**
	 * Retrieves the unique identifier of the player.
	 * @return The {@code int} ID of the player.
	 */
	public int getPlayerId()
	{
		return _playerId;
	}
	
	/**
	 * Retrieves the {@code Player} associated with this object.
	 * @return the current {@code Player} instance.
	 */
	public Player getPlayer()
	{
		return _player;
	}
	
	/**
	 * Retrieves the current reputation score of the player.<br>
	 * This value is used to determine how other entities perceive the player.
	 * @return The current {@code int} reputation value.
	 */
	public int getPlayerReputation()
	{
		return _playerReputation;
	}
	
	/**
	 * Retrieves the total number of Player Kill (PK) kills for the player.
	 * @return The current count of {@code playerPkKills}.
	 */
	public int getPlayerPkKills()
	{
		return _playerPkKills;
	}
	
	/**
	 * Retrieves the current number of kills.
	 * @return the total count of kills as an {@code int}.
	 */
	public int getNbKills()
	{
		return _nbKills;
	}
	
	/**
	 * Retrieves the current number of stage kills.
	 * @return The total count of stage kills as an {@code int}.
	 */
	public int getStageKills()
	{
		return _stageKills;
	}
	
	/**
	 * Checks if the cursed weapon is currently active.<br>
	 * It returns {@code true} if the weapon is either activated or dropped.
	 * @return {@code true} if the weapon is active, {@code false} otherwise.
	 */
	public boolean isActive()
	{
		return _isActivated || _isDropped;
	}
	
	/**
	 * Retrieves the current level of the skill.<br>
	 * This value is calculated based on the number of kills and stage requirements.<br>
	 * It returns {@code _skillMaxLevel} if the maximum threshold is reached.
	 * @return The current skill level as an {@code int}.
	 */
	public int getLevel()
	{
		if (_nbKills > (_stageKills * _skillMaxLevel))
		{
			return _skillMaxLevel;
		}
		
		return (_nbKills / _stageKills);
	}
	
	/**
	 * Calculates the remaining time for the cursed weapon effect.<br>
	 * It subtracts the current system time from the end time.
	 * @return The number of milliseconds left before the effect expires.
	 */
	public long getTimeLeft()
	{
		return _endTime - System.currentTimeMillis();
	}
	
	/**
	 * Teleports a player to a specific location based on the weapon status.<br>
	 * If active, the player moves to the owner.<br>
	 * If dropped, the player moves to the item location.<br>
	 * Otherwise, the player receives an error message.
	 * @param player The {@code Player} to teleport.
	 */
	public void goTo(Player player)
	{
		if (player == null)
		{
			return;
		}
		
		if (_isActivated && (_player != null))
		{
			// Go to player holding the weapon.
			player.teleToLocation(_player.getLocation(), true);
		}
		else if (_isDropped && (_item != null))
		{
			// Go to item on the ground.
			player.teleToLocation(_item.getLocation(), true);
		}
		else
		{
			player.sendMessage(_name + " isn't in the World.");
		}
	}
	
	/**
	 * Retrieves the current location of the associated entity.<br>
	 * It returns the {@code Location} of the player if active.<br>
	 * If dropped, it returns the {@code Location} of the item.<br>
	 * Returns {@code null} if neither condition is met.
	 * @return the {@code Location} object or {@code null}.
	 */
	public Location getWorldPosition()
	{
		if (_isActivated && (_player != null))
		{
			return _player.getLocation();
		}
		
		if (_isDropped && (_item != null))
		{
			return _item.getLocation();
		}
		
		return null;
	}
	
	/**
	 * Retrieves the current duration of the cursed weapon.
	 * @return The duration as a {@code long}.
	 */
	public long getDuration()
	{
		return _duration;
	}
}
