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
package org.l2jmobius.gameserver.network.serverpackets.newhenna;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet provides information regarding the probability of opening a slot for {@code NewHennaPoten}.<br>
 * It is sent to the client to synchronize the specific slot opening mechanics.
 * @author smo2015
 */
public class NewHennaPotenOpenslotProbInfo extends ServerPacket
{
	private final int _slot;
	
	/**
	 * This constructor initializes the packet with specific player and slot data.<br>
	 * It is used to send information about a new henna potential open slot.
	 * @param player The {@code Player} object who triggered the action.
	 * @param slot The index of the inventory {@code slot}.
	 */
	public NewHennaPotenOpenslotProbInfo(Player player, int slot)
	{
		_slot = slot;
	}
	
	@Override
	protected void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_NEW_HENNA_POTEN_OPENSLOT_PROB_INFO.writeId(this, buffer);
		buffer.writeInt(_slot);
		buffer.writeInt(10000); // chance
		buffer.writeInt(0); // fee size
		buffer.writeInt(Inventory.ADENA_ID); // fee itemId
		buffer.writeLong(10000); // fee item count
	}
}
