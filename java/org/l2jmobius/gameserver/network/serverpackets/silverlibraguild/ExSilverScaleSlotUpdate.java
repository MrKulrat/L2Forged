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
 * Sends updated slots for a Silver Libra page to the client.
 * @author Galagard
 */
public class ExSilverScaleSlotUpdate extends ServerPacket
{
	private final int _groupIndex;
	private final Collection<SilverLibraSlot> _slots;
	
	/**
	 * Constructor for Silver Scale Shop slot update packet.
	 * @param groupIndex the index of the shop group/page containing the slots
	 * @param slots the collection of updated slots to be synchronized with the client
	 */
	public ExSilverScaleSlotUpdate(int groupIndex, Collection<SilverLibraSlot> slots)
	{
		_groupIndex = groupIndex;
		_slots = slots;
	}
	
	/** Writes the slot updates using the Silver Libra protocol format. */
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_SILVER_SCALE_SLOT_UPDATE.writeId(this, buffer);
		
		buffer.writeByte((byte) _groupIndex); // cGroupIndex
		
		// listSlots Array (.Length)
		buffer.writeInt(_slots.size());
		for (SilverLibraGuildHolder.SilverLibraSlot slot : _slots)
		{
			buffer.writeByte((byte) slot.getSlotIndex()); // cSlotIndex
			buffer.writeByte((byte) slot.getState()); // cState
			buffer.writeInt(slot.getSellItemId()); // nSellItemId
			buffer.writeInt(slot.getSellAmount()); // nSellAmount
			buffer.writeByte((byte) slot.getDiscount()); // cDiscount
			buffer.writeByte((byte) slot.getDiscountFixed()); // cDiscountFixed
			buffer.writeInt(slot.getPriceItemId()); // nPriceItemId
			buffer.writeLong(slot.getTotalPrice()); // nTotalPrice (INT64 = writeLong!)
		}
	}
}