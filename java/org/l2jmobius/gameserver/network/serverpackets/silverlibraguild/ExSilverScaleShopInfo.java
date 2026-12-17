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
package org.l2jmobius.gameserver.network.serverpackets.silverlibraguild;

import java.util.Collection;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.holders.SilverLibraGuildHolder;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * Sends the complete Silver Libra shop state to the client.
 * @author Galagard
 */
public class ExSilverScaleShopInfo extends ServerPacket
{
	private final int _seasonStart;
	private final int _seasonEnd;
	private final Collection<SilverLibraGuildHolder> _groups;
	
	/**
	 * Creates a shop information packet.
	 * @param seasonStart the event start timestamp
	 * @param seasonEnd the event end timestamp
	 * @param groups the player's active pages
	 */
	public ExSilverScaleShopInfo(int seasonStart, int seasonEnd, Collection<SilverLibraGuildHolder> groups)
	{
		_seasonStart = seasonStart;
		_seasonEnd = seasonEnd;
		_groups = groups;
	}
	
	/** Writes the shop state using the Silver Libra protocol format. */
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_SILVER_SCALE_SHOP_INFO.writeId(this, buffer);
		
		buffer.writeInt(_seasonStart); // nSeasonStart
		buffer.writeInt(_seasonEnd); // nSeasonEnd
		
		SilverLibraGuildHolder[] groupsArray = _groups.toArray(new SilverLibraGuildHolder[0]);
		
		buffer.writeInt(groupsArray.length); // listGroups Array (.Length)
		
		for (int i = 0; i < groupsArray.length; i++)
		{
			SilverLibraGuildHolder group = groupsArray[i];
			if (group == null)
			{
				continue;
			}
			
			buffer.writeByte((byte) group.getGroupIndex()); // cGroupIndex
			buffer.writeInt(group.getEndTime()); // nExpired
			buffer.writeByte(group.isShopChecked() ? (byte) 1 : (byte) 0); // bShopChecked
			buffer.writeByte((byte) group.getDiscountAdded()); // cDiscountAdded
			
			// listSlots Array (.Length)
			buffer.writeInt(group.getSlots().size());
			for (SilverLibraGuildHolder.SilverLibraSlot slot : group.getSlots())
			{
				buffer.writeByte((byte) slot.getSlotIndex()); // cSlotIndex
				buffer.writeByte((byte) slot.getState()); // cState
				buffer.writeInt(slot.getSellItemId()); // nSellItemId
				buffer.writeInt(slot.getSellAmount()); // nSellAmount
				buffer.writeByte((byte) slot.getDiscount()); // cDiscount
				buffer.writeByte((byte) slot.getDiscountFixed()); // cDiscountFixed
				buffer.writeInt(slot.getPriceItemId()); // nPriceItemId
				buffer.writeLong(slot.getTotalPrice()); // nTotalPrice (INT64)
			}
		}
	}
}
