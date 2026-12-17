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
package org.l2jmobius.gameserver.network.serverpackets.huntingzones;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet is sent to the client when a player enters a timed hunting zone.<br>
 * It informs the client about the specific duration and rules of the zone.
 * @author Mobius, Index, NasSeKa, Serenitty
 */
public class TimedHuntingZoneEnter extends ServerPacket
{
	private final Player _player;
	private final int _zoneId;
	private final int _enterTimeStamp;
	
	/**
	 * Creates a packet to notify a player about entering a timed hunting zone.<br>
	 * This packet contains the specific ID of the zone entered.
	 * @param player The {@code Player} who is entering the zone.
	 * @param zoneId The unique identifier for the hunting zone.
	 */
	public TimedHuntingZoneEnter(Player player, int zoneId)
	{
		this(player, zoneId, (int) (System.currentTimeMillis() / 1000));
	}
	
	/**
	 * Creates a packet to notify a player about entering a timed hunting zone.<br>
	 * This constructor includes the specific timestamp of entry.
	 * @param player The {@code Player} who entered the zone.
	 * @param zoneId The unique identifier for the hunting zone.
	 * @param enterTimeStamp The time at which the player entered the zone.
	 */
	public TimedHuntingZoneEnter(Player player, int zoneId, int enterTimeStamp)
	{
		_player = player;
		_zoneId = zoneId;
		_enterTimeStamp = enterTimeStamp;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_TIME_RESTRICT_FIELD_USER_ENTER.writeId(this, buffer);
		buffer.writeByte(1); // bEnterSuccess
		buffer.writeInt(_zoneId);
		buffer.writeInt(_enterTimeStamp); // nEnterTimeStamp
		buffer.writeInt((_player.getTimedHuntingZoneRemainingTime(_zoneId) / 1000) + 59); // nRemainTime (zone left time)
	}
}
