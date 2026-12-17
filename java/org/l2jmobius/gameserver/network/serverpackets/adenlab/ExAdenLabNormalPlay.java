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
 * This packet handles the normal play state for the {@code ExAdenLab} instance.<br>
 * It is sent to the client to synchronize the game environment during standard gameplay.
 * @author SaltyMike
 */
public class ExAdenLabNormalPlay extends ServerPacket
{
	private final int _bossId;
	private final int _pageIndex;
	private final int _result;
	
	/**
	 * This method creates a new {@code ExAdenLabNormalPlay} packet.<br>
	 * It initializes the data for a normal play action in the Aden Lab.<br>
	 * The packet contains information about the boss, the slot, and the result.
	 * @param bossId The unique identifier of the boss.
	 * @param currentSlot The index of the current slot being accessed.
	 * @param result The outcome value of the action.
	 */
	public ExAdenLabNormalPlay(int bossId, int currentSlot, byte result)
	{
		_bossId = bossId;
		_pageIndex = currentSlot;
		_result = result;
	}
	
	@Override
	protected void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_ADENLAB_NORMAL_PLAY.writeId(this, buffer);
		buffer.writeInt(_bossId);
		buffer.writeInt(_pageIndex);
		buffer.writeInt(_result);
	}
}
