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
package org.l2jmobius.gameserver.mechanics.siege;

/**
 * This class acts as a data container for mercenary pledge information.<br>
 * It stores the necessary state and properties related to a player's mercenary commitment during siege events.
 */
public class MercenaryPledgeHolder
{
	private final int _playerId;
	private final String _name;
	private final int _classId;
	private final int _clanId;
	
	/**
	 * Creates a new {@code MercenaryPledgeHolder} object.<br>
	 * This constructor initializes the player data for a mercenary pledge.
	 * @param playerId The unique identifier of the player.
	 * @param name The display name of the player.
	 * @param classId The identification number for the character class.
	 * @param clanId The identification number for the player's clan.
	 */
	public MercenaryPledgeHolder(int playerId, String name, int classId, int clanId)
	{
		_playerId = playerId;
		_name = name;
		_classId = classId;
		_clanId = clanId;
	}
	
	/**
	 * Retrieves the unique identifier for the player.<br>
	 * This value is stored in the {@code MercenaryPledgeHolder} instance.
	 * @return The {@code int} ID of the player.
	 */
	public int getPlayerId()
	{
		return _playerId;
	}
	
	/**
	 * Retrieves the name of the mercenary.<br>
	 * This method returns the {@code String} value stored in the private field.
	 * @return The name of the mercenary.
	 */
	public String getName()
	{
		return _name;
	}
	
	/**
	 * Retrieves the unique identifier for the player's class.<br>
	 * This value is used to determine which character type is being pledged.
	 * @return The {@code int} representing the class ID.
	 */
	public int getClassId()
	{
		return _classId;
	}
	
	/**
	 * Retrieves the unique identifier for the clan.<br>
	 * This value is stored within the {@code MercenaryPledgeHolder}.
	 * @return The {@code int} ID of the clan.
	 */
	public int getClanId()
	{
		return _clanId;
	}
}
