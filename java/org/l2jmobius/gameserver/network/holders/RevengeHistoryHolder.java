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
package org.l2jmobius.gameserver.network.holders;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.enums.RevengeType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class holds the history of revenge actions for a specific player.<br>
 * It stores data related to {@code RevengeType} and associated statistics.
 * @author Mobius
 */
public class RevengeHistoryHolder
{
	private final String _killerName;
	private final String _killerClanName;
	private final int _killerLevel;
	private final int _killerRaceId;
	private final int _killerClassId;
	private final long _killTime;
	private final String _victimName;
	private final String _victimClanName;
	private final int _victimLevel;
	private final int _victimRaceId;
	private final int _victimClassId;
	private RevengeType _type;
	private boolean _wasShared;
	private long _shareTime;
	private int _showLocationRemaining;
	private int _teleportRemaining;
	private int _sharedTeleportRemaining;
	
	/**
	 * Creates a new {@code RevengeHistoryHolder} instance.<br>
	 * This constructor initializes the history with data from both players.<br>
	 * It sets default values for sharing and remaining timers.
	 * @param killer The {@code Player} who performed the kill.
	 * @param victim The {@code Player} who was killed.
	 * @param type The {@code RevengeType} of the action.
	 */
	public RevengeHistoryHolder(Player killer, Player victim, RevengeType type)
	{
		_type = type;
		_wasShared = false;
		_killerName = killer.getName();
		_killerClanName = killer.getClan() == null ? "" : killer.getClan().getName();
		_killerLevel = killer.getLevel();
		_killerRaceId = killer.getRace().ordinal();
		_killerClassId = killer.getPlayerClass().getId();
		_killTime = System.currentTimeMillis();
		_shareTime = 0;
		_showLocationRemaining = 5;
		_teleportRemaining = 5;
		_sharedTeleportRemaining = 1;
		_victimName = victim.getName();
		_victimClanName = victim.getClan() == null ? "" : victim.getClan().getName();
		_victimLevel = victim.getLevel();
		_victimRaceId = victim.getRace().ordinal();
		_victimClassId = victim.getPlayerClass().getId();
	}
	
	/**
	 * Creates a new {@code RevengeHistoryHolder} with specific shared data.<br>
	 * This constructor initializes the history for a revenge action that was shared.
	 * @param killer The {@code Player} who performed the kill.
	 * @param victim The {@code Player} who was killed.
	 * @param type The {@code RevengeType} of the action.
	 * @param sharedTeleportRemaining The remaining time for the shared teleport.
	 * @param killTime The timestamp when the kill occurred.
	 * @param shareTime The timestamp when the revenge was shared.
	 */
	public RevengeHistoryHolder(Player killer, Player victim, RevengeType type, int sharedTeleportRemaining, long killTime, long shareTime)
	{
		_type = type;
		_wasShared = true;
		_killerName = killer.getName();
		_killerClanName = killer.getClan() == null ? "" : killer.getClan().getName();
		_killerLevel = killer.getLevel();
		_killerRaceId = killer.getRace().ordinal();
		_killerClassId = killer.getPlayerClass().getId();
		_killTime = killTime;
		_shareTime = shareTime;
		_showLocationRemaining = 0;
		_teleportRemaining = 0;
		_sharedTeleportRemaining = sharedTeleportRemaining;
		_victimName = victim.getName();
		_victimClanName = victim.getClan() == null ? "" : victim.getClan().getName();
		_victimLevel = victim.getLevel();
		_victimRaceId = victim.getRace().ordinal();
		_victimClassId = victim.getPlayerClass().getId();
	}
	
	/**
	 * Creates a new {@code RevengeHistoryHolder} using detailed statistics.<br>
	 * This constructor initializes all fields for both the killer and the victim.
	 * @param killer The {@code StatSet} containing data for the player who performed the kill.
	 * @param victim The {@code StatSet} containing data for the player who was killed.
	 * @param type The {@code RevengeType} of the revenge action.
	 * @param wasShared A boolean indicating if the kill was shared.
	 * @param showLocationRemaining The remaining time to show the location.
	 * @param teleportRemaining The remaining time for the standard teleport.
	 * @param sharedTeleportRemaining The remaining time for the shared teleport.
	 * @param killTime The timestamp of when the kill occurred.
	 * @param shareTime The timestamp of when the share occurred.
	 */
	public RevengeHistoryHolder(StatSet killer, StatSet victim, RevengeType type, boolean wasShared, int showLocationRemaining, int teleportRemaining, int sharedTeleportRemaining, long killTime, long shareTime)
	{
		_type = type;
		_wasShared = wasShared;
		_killerName = killer.getString("name");
		_killerClanName = killer.getString("clan");
		_killerLevel = killer.getInt("level");
		_killerRaceId = killer.getInt("race");
		_killerClassId = killer.getInt("class");
		_killTime = killTime;
		_shareTime = shareTime;
		_showLocationRemaining = showLocationRemaining;
		_teleportRemaining = teleportRemaining;
		_sharedTeleportRemaining = sharedTeleportRemaining;
		_victimName = victim.getString("name");
		_victimClanName = victim.getString("clan");
		_victimLevel = victim.getInt("level");
		_victimRaceId = victim.getInt("race");
		_victimClassId = victim.getInt("class");
	}
	
	/**
	 * Retrieves the type of revenge associated with this history record.
	 * @return the {@code RevengeType} of the revenge.
	 */
	public RevengeType getType()
	{
		return _type;
	}
	
	/**
	 * Sets the revenge type for this history record.<br>
	 * This updates the {@code _type} field with the provided value.
	 * @param type The new {@code RevengeType} to assign.
	 */
	public void setType(RevengeType type)
	{
		_type = type;
	}
	
	/**
	 * Checks if the revenge was shared.<br>
	 * This method returns the value of the {@code _wasShared} field.
	 * @return {@code true} if the revenge was shared, {@code false} otherwise.
	 */
	public boolean wasShared()
	{
		return _wasShared;
	}
	
	/**
	 * Updates the shared status of the revenge history.<br>
	 * This method sets whether the kill was a shared action.
	 * @param wasShared The new {@code boolean} value to set for the shared status.
	 */
	public void setShared(boolean wasShared)
	{
		_wasShared = wasShared;
	}
	
	/**
	 * Retrieves the name of the player who performed the kill.<br>
	 * This value is stored in the {@code _killerName} field.
	 * @return The name of the killer as a {@code String}.
	 */
	public String getKillerName()
	{
		return _killerName;
	}
	
	/**
	 * Retrieves the name of the clan belonging to the killer.<br>
	 * This value is stored within the {@code RevengeHistoryHolder}.
	 * @return The name of the killer's clan as a {@code String}.
	 */
	public String getKillerClanName()
	{
		return _killerClanName;
	}
	
	/**
	 * Retrieves the level of the killer.<br>
	 * This value is stored in the {@code _killerLevel} field.
	 * @return The level of the killer as an {@code int}.
	 */
	public int getKillerLevel()
	{
		return _killerLevel;
	}
	
	/**
	 * Retrieves the unique identifier for the killer's race.<br>
	 * This value is used to identify which species the killer belongs to.
	 * @return The {@code int} ID of the killer's race.
	 */
	public int getKillerRaceId()
	{
		return _killerRaceId;
	}
	
	/**
	 * Retrieves the unique identifier for the killer's class.<br>
	 * This value represents the {@code ClassId} of the player who performed the kill.
	 * @return The integer ID of the killer's class.
	 */
	public int getKillerClassId()
	{
		return _killerClassId;
	}
	
	/**
	 * Retrieves the time when the kill occurred.<br>
	 * The value is returned as a {@code long}.
	 * @return the timestamp of the kill.
	 */
	public long getKillTime()
	{
		return _killTime;
	}
	
	/**
	 * Retrieves the time when the revenge was shared.<br>
	 * This value is stored as a {@code long}.
	 * @return The share time as a {@code long}.
	 */
	public long getShareTime()
	{
		return _shareTime;
	}
	
	/**
	 * Sets the time when a revenge was shared.<br>
	 * This updates the {@code _shareTime} field.
	 * @param shareTime The timestamp for the shared event.
	 */
	public void setShareTime(long shareTime)
	{
		_shareTime = shareTime;
	}
	
	/**
	 * Returns the remaining time for showing the location.<br>
	 * This value is used to determine how long a location remains visible.
	 * @return The number of seconds remaining to show the location.
	 */
	public int getShowLocationRemaining()
	{
		return _showLocationRemaining;
	}
	
	/**
	 * Sets the remaining time for showing the location.<br>
	 * This updates the {@code _showLocationRemaining} field.
	 * @param count The number of seconds to display the location.
	 */
	public void setShowLocationRemaining(int count)
	{
		_showLocationRemaining = count;
	}
	
	/**
	 * Gets the number of seconds remaining for a teleport.<br>
	 * This value is used to track the duration of a specific teleport action.
	 * @return The amount of time left as an {@code int}.
	 */
	public int getTeleportRemaining()
	{
		return _teleportRemaining;
	}
	
	/**
	 * Sets the number of teleports remaining.<br>
	 * This value is used to track how many times a teleport can be performed.
	 * @param count The number of teleports remaining.
	 */
	public void setTeleportRemaining(int count)
	{
		_teleportRemaining = count;
	}
	
	/**
	 * Gets the remaining time for a shared teleport.<br>
	 * This value is used to track how long a shared teleport effect lasts.
	 * @return The number of seconds remaining for the shared teleport.
	 */
	public int getSharedTeleportRemaining()
	{
		return _sharedTeleportRemaining;
	}
	
	/**
	 * Sets the number of shared teleports remaining.<br>
	 * This updates the {@code _sharedTeleportRemaining} field.
	 * @param count The new amount of shared teleports remaining.
	 */
	public void setSharedTeleportRemaining(int count)
	{
		_sharedTeleportRemaining = count;
	}
	
	/**
	 * Retrieves the name of the victim.<br>
	 * This value is stored in the {@code RevengeHistoryHolder}.
	 * @return The name of the victim as a {@code String}.
	 */
	public String getVictimName()
	{
		return _victimName;
	}
	
	/**
	 * Retrieves the name of the clan belonging to the victim.<br>
	 * This value is stored within the {@code RevengeHistoryHolder}.
	 * @return The name of the victim's clan as a {@code String}.
	 */
	public String getVictimClanName()
	{
		return _victimClanName;
	}
	
	/**
	 * Retrieves the level of the victim.<br>
	 * This value is stored during the creation of the {@code RevengeHistoryHolder}.
	 * @return The integer level of the victim.
	 */
	public int getVictimLevel()
	{
		return _victimLevel;
	}
	
	/**
	 * Retrieves the unique identifier for the victim's race.<br>
	 * This value is used to identify which species the victim belonged to.
	 * @return The {@code int} ID of the victim's race.
	 */
	public int getVictimRaceId()
	{
		return _victimRaceId;
	}
	
	/**
	 * Retrieves the class identifier of the victim.<br>
	 * This value represents the unique ID for the victim's character class.
	 * @return the {@code int} class ID of the victim.
	 */
	public int getVictimClassId()
	{
		return _victimClassId;
	}
}
