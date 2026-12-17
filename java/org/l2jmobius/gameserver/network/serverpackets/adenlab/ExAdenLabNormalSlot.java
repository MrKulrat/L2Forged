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
package org.l2jmobius.gameserver.network.serverpackets.adenlab;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * Represents a packet sent to the client for an ordinary slot in the Aden Lab.<br>
 * This class handles the data required to display normal laboratory slots.
 * @author SaltyMike
 */
public class ExAdenLabNormalSlot extends ServerPacket
{
	private final int _bossId;
	private final int _currentSlot;
	private final int _remainingCards;
	
	/**
	 * Creates a new {@code ExAdenLabNormalSlot} packet.<br>
	 * This constructor initializes the slot data for the Aden Lab.
	 * @param bossId The unique identifier of the boss.
	 * @param currentSlot The index of the current slot.
	 * @param remainingCards The number of cards left to be collected.
	 */
	public ExAdenLabNormalSlot(int bossId, int currentSlot, int remainingCards)
	{
		_bossId = bossId;
		_currentSlot = currentSlot;
		_remainingCards = remainingCards;
	}
	
	@Override
	protected void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_ADENLAB_NORMAL_SLOT.writeId(this, buffer);
		buffer.writeInt(_bossId);
		buffer.writeInt(_currentSlot);
		buffer.writeInt(_remainingCards);
	}
}
