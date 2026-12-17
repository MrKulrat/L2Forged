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
package org.l2jmobius.gameserver.network.serverpackets.revenge;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.enums.RevengeType;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends new revenge information to the client.<br>
 * It is specifically used for the {@code ExPvpBookShare} system.<br>
 * The {@code ExPvpBookShareRevengeNewRevengeInfo} class handles the data synchronization of updated revenge records.
 * @author Mobius
 */
public class ExPvpBookShareRevengeNewRevengeInfo extends ServerPacket
{
	private final String _victimName;
	private final String _killerName;
	private final RevengeType _type;
	
	/**
	 * Creates a new revenge information packet.<br>
	 * This packet is used to share revenge details between players.
	 * @param victimName The name of the player who was attacked.
	 * @param killerName The name of the player who performed the attack.
	 * @param type The {@code RevengeType} of the revenge action.
	 */
	public ExPvpBookShareRevengeNewRevengeInfo(String victimName, String killerName, RevengeType type)
	{
		_victimName = victimName;
		_killerName = killerName;
		_type = type;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_PVPBOOK_SHARE_REVENGE_NEW_REVENGEINFO.writeId(this, buffer);
		buffer.writeInt(_type.ordinal());
		buffer.writeSizedString(_victimName);
		buffer.writeSizedString(_killerName);
	}
}
