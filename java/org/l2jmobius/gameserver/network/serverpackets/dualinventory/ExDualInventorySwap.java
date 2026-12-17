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
package org.l2jmobius.gameserver.network.serverpackets.dualinventory;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet handles the swapping of items between dual inventories.<br>
 * It is sent to the client to synchronize inventory changes.
 * @author Mobius
 */
public class ExDualInventorySwap extends ServerPacket
{
	private final int _slot;
	
	/**
	 * Creates a new {@code ExDualInventorySwap} packet.<br>
	 * This packet handles the swapping of items between dual inventories.<br>
	 * It stores the specific inventory index to be swapped.
	 * @param slot The index of the inventory slot to swap.
	 */
	public ExDualInventorySwap(int slot)
	{
		_slot = slot;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_DUAL_INVENTORY_INFO.writeId(this, buffer);
		buffer.writeByte(_slot);
		buffer.writeByte(1); // Success.
		buffer.writeByte(1); // Stable swapping.
		
		// List SlotDBID.
		buffer.writeByte(0);
		buffer.writeInt(0); // Old object id?
		buffer.writeInt(0); // New object id?
		
		// List HennaPotenID.
		buffer.writeByte(0);
		buffer.writeInt(0);
		buffer.writeInt(0);
		buffer.writeByte(0);
		buffer.writeByte(0);
	}
}
