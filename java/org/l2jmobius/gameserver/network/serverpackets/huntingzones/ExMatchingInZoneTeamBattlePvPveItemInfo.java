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
 * This packet provides information about items used in the {@code TeamBattlePvPve} mode within a hunting zone.<br>
 * It is sent to clients during the matching process to display relevant item details.
 * @author Galagard
 */
public class ExMatchingInZoneTeamBattlePvPveItemInfo extends ServerPacket
{
	private final int _playerObjId;
	private final int _itemId;
	private final long _count;
	
	/**
	 * Creates a packet to send item information for team battles in hunting zones.<br>
	 * This method initializes the data for a specific {@code Player}, an {@code itemId}, and a {@code count}.
	 * @param player The {@code Player} who will receive or interact with the item.
	 * @param itemId The unique identifier of the item.
	 * @param count The quantity of the item to be displayed.
	 */
	public ExMatchingInZoneTeamBattlePvPveItemInfo(Player player, int itemId, long count)
	{
		_playerObjId = player.getObjectId();
		_itemId = itemId;
		_count = count;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_MATCHINGINZONE_TEAMBATTLE_PVPVE_ITEMINFO.writeId(this, buffer);
		
		buffer.writeInt(1); // List size: 1
		buffer.writeInt(_playerObjId); // nUserSID (int)
		buffer.writeInt(_itemId); // nItemClassID (int)
		buffer.writeLong(_count); // nItemAmount (long / Int64)
	}
}
