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

import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.holders.TimedHuntingZoneHolder;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends information about a player entering a specific field within an active hunting zone.<br>
 * It is used to synchronize the state of {@code ExMatchingInZoneFieldEnterUserInfo} data with the client.
 * @author Galagard
 */
public class ExMatchingInZoneFieldEnterUserInfo extends ServerPacket
{
	private final TimedHuntingZoneHolder _holder;
	private final int _remainTime;
	
	/**
	 * This method creates a new packet for entering an exclusive matching zone.<br>
	 * It stores the specific hunting zone and its remaining time.
	 * @param holder The {@code TimedHuntingZoneHolder} containing the zone data.
	 * @param remainTime The amount of time left in the zone as an {@code int}.
	 */
	public ExMatchingInZoneFieldEnterUserInfo(TimedHuntingZoneHolder holder, int remainTime)
	{
		_holder = holder;
		_remainTime = remainTime;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_MATCHINGINZONE_FIELD_ENTER_USER_INFO.writeId(this, buffer);
		
		buffer.writeInt(_holder.getZoneId()); // nFieldID
		
		final List<ItemHolder> requiredItems = _holder.getRequiredItems();
		buffer.writeInt(requiredItems.size());
		for (ItemHolder item : requiredItems)
		{
			buffer.writeInt(item.getId());
			buffer.writeLong(item.getCount()); // Decode_FieldRequiredItem expects Long for count.
		}
		
		buffer.writeInt(_remainTime); // Seconds
	}
}
