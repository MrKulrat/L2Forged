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
package org.l2jmobius.gameserver.mechanics.events.holders.actor.player;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;

/**
 * This class represents a request from a {@code Player} to change their character class.<br>
 * It holds the necessary data required to process a class transition event.
 * @author Galagard
 */
public class OnPlayerClassChangeRequest implements IBaseEvent
{
	private final Player _player;
	private final int _classId;
	private final int _raceId;
	private final int _sex;
	private final int _jobGroup;
	private final boolean _extractSkill;
	private final int _commissionId;
	
	/**
	 * Creates a new request for a player to change their character class.<br>
	 * This object holds all the necessary data for the class change process.
	 * @param player The {@code Player} who is requesting the change.
	 * @param classId The unique identifier for the new class.
	 * @param raceId The unique identifier for the new race.
	 * @param sex The gender of the character.
	 * @param jobGroup The group ID associated with the new job.
	 * @param extractSkill Whether to keep skills from the previous class. Use {@code true} to keep them and {@code false} to remove them.
	 * @param commissionId The unique identifier for the specific commission being completed.
	 */
	public OnPlayerClassChangeRequest(Player player, int classId, int raceId, int sex, int jobGroup, boolean extractSkill, int commissionId)
	{
		_player = player;
		_classId = classId;
		_raceId = raceId;
		_sex = sex;
		_jobGroup = jobGroup;
		_extractSkill = extractSkill;
		_commissionId = commissionId;
	}
	
	/**
	 * Retrieves the {@code Player} associated with this request.
	 * @return the {@code Player} object.
	 */
	public Player getPlayer()
	{
		return _player;
	}
	
	/**
	 * Retrieves the unique identifier for the player's class.<br>
	 * This value is used to determine which class the player is changing into.
	 * @return The {@code int} ID of the target class.
	 */
	public int getClassId()
	{
		return _classId;
	}
	
	/**
	 * Retrieves the race identifier for the class change request.<br>
	 * This value represents the specific race associated with the new class.
	 * @return The {@code int} value of the race ID.
	 */
	public int getRaceId()
	{
		return _raceId;
	}
	
	/**
	 * Retrieves the sex of the player.<br>
	 * This value is part of the {@code OnPlayerClassChangeRequest}.
	 * @return The sex identifier as an {@code int}.
	 */
	public int getSex()
	{
		return _sex;
	}
	
	/**
	 * Retrieves the job group associated with the class change request.<br>
	 * This value identifies the specific category of the new job.
	 * @return the {@code int} value representing the job group.
	 */
	public int getJobGroup()
	{
		return _jobGroup;
	}
	
	/**
	 * Checks if skills should be extracted during a class change.<br>
	 * Returns {@code true} if the skill extraction is enabled.<br>
	 * Returns {@code false} otherwise.
	 * @return The status of the skill extraction flag.
	 */
	public boolean isExtractSkill()
	{
		return _extractSkill;
	}
	
	/**
	 * Retrieves the unique identifier for the commission.<br>
	 * This value is associated with the class change request.
	 * @return The {@code int} ID of the commission.
	 */
	public int getCommissionId()
	{
		return _commissionId;
	}
	
	/**
	 * Retrieves the type of this event.<br>
	 * It returns a constant representing the class change request.
	 * @return the {@code EventType} associated with this request.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_PLAYER_CLASS_CHANGE_REQUEST;
	}
}