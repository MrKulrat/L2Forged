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
package org.l2jmobius.gameserver.network.serverpackets.payback;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet is sent to the client to notify it of a reward being granted.<br>
 * It handles the visual and data updates for receiving items or currency during a payback event.
 */
public class PaybackGiveReward extends ServerPacket
{
	private final boolean _status;
	private final int _eventID;
	private final int _index;
	
	/**
	 * Creates a new {@code PaybackGiveReward} packet.<br>
	 * This packet handles reward distribution for specific events.
	 * @param status The success status of the operation.
	 * @param eventID The unique identifier for the event.
	 * @param index The position or index of the reward.
	 */
	public PaybackGiveReward(boolean status, int eventID, int index)
	{
		_status = status;
		_eventID = eventID;
		_index = index;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_PAYBACK_GIVE_REWARD.writeId(this, buffer);
		buffer.writeByte(_status);
		buffer.writeByte(_eventID);
		buffer.writeInt(_index);
	}
}
