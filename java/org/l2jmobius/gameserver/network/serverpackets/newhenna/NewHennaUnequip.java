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
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet is sent to the client to handle the removal of a {@code NewHenna} item.<br>
 * It informs the game client that the specific henna has been unequipped from the character.
 * @author Index, Serenitty
 */
public class NewHennaUnequip extends ServerPacket
{
	private final int _slotId;
	private final int _success;
	
	/**
	 * This method creates a new {@code NewHennaUnequip} packet.<br>
	 * It handles the removal of a henna item from a specific slot.<br>
	 * The packet informs the client if the action was successful.
	 * @param slotId The unique identifier for the equipment slot.
	 * @param success The result of the unequip attempt, typically {@code 1} for success or {@code 0} for failure.
	 */
	public NewHennaUnequip(int slotId, int success)
	{
		_slotId = slotId;
		_success = success;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_NEW_HENNA_UNEQUIP.writeId(this, buffer);
		buffer.writeByte(_slotId);
		buffer.writeByte(_success);
	}
}
