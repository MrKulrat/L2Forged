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
package org.l2jmobius.gameserver.network.serverpackets.teleports;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet provides information regarding a teleport to an {@code ExRaid} instance.<br>
 * It is sent to the client to synchronize the player's location and state during the transition.
 * @author Serenitty
 */
public class ExRaidTeleportInfo extends ServerPacket
{
	private final boolean _available;
	
	/**
	 * Creates a new {@code ExRaidTeleportInfo} packet for a specific player.<br>
	 * This constructor checks if the player is eligible to teleport based on their last raid time.<br>
	 * It calculates whether the time elapsed since the last free raid teleport is less than 86400000 milliseconds.
	 * @param player The {@code Player} object used to check teleport availability.
	 */
	public ExRaidTeleportInfo(Player player)
	{
		_available = (System.currentTimeMillis() - player.getVariables().getLong("LastFreeRaidTeleportTime", 0)) < 86400000;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_RAID_TELEPORT_INFO.writeId(this, buffer);
		buffer.writeInt(_available);
	}
}
