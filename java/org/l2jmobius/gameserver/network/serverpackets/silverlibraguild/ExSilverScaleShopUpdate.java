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
import org.l2jmobius.gameserver.data.holders.SilverLibraGuildHolder.SilverLibraSlot;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * Sends the current Silver Libra page list to the client.
 * @author Galagard
 */
public class ExSilverScaleShopUpdate extends ServerPacket
{
	private final Collection<SilverLibraGuildHolder> _groups;
	
	/**
	 * Constructor for Silver Scale Shop group update packet.
	 * @param groups the updated shop groups/pages belonging to the player
	 */
	public ExSilverScaleShopUpdate(Collection<SilverLibraGuildHolder> groups)
	{
		_groups = groups;
	}
	
	/** Writes the page list using the Silver Libra protocol format. */
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		// Assuming EX_SILVER_SCALE_SHOP_UPDATE is registered in your ServerPackets enum
		ServerPackets.EX_SILVER_SCALE_SHOP_UPDATE.writeId(this, buffer);
		
		// listGroups array size
		buffer.writeInt(_groups.size());
		for (SilverLibraGuildHolder group : _groups)
		{
			buffer.writeByte((byte) group.getGroupIndex());
			buffer.writeInt(group.getEndTime()); // nExpired
			buffer.writeByte(group.isShopChecked() ? (byte) 1 : (byte) 0);
			buffer.writeByte((byte) group.getDiscountAdded());
			
			// listSlots array size (Always 3 based on SHOP_SLOT_NUM)
			buffer.writeInt(group.getSlots().size());
			for (SilverLibraSlot slot : group.getSlots())
			{
				buffer.writeByte((byte) slot.getSlotIndex());
				buffer.writeByte((byte) slot.getState());
				buffer.writeInt(slot.getSellItemId());
				buffer.writeInt(slot.getSellAmount());
				buffer.writeByte((byte) slot.getDiscount());
				buffer.writeByte((byte) slot.getDiscountFixed());
				buffer.writeInt(slot.getPriceItemId());
				buffer.writeLong(slot.getTotalPrice()); // INT64 requires writeLong
			}
		}
	}
}
