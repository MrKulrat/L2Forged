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
 * This packet is sent to the client to unlock a boss in the Aden Lab.<br>
 * It handles the visual and functional transition for the {@code ExAdenLabBossUnlock} event.
 * @author SaltyMike
 */
public class ExAdenLabBossUnlock extends ServerPacket
{
	private final int _bossId;
	private final boolean _success;
	
	/**
	 * This packet informs the client about a boss unlock attempt.<br>
	 * It sends the specific ID of the boss and whether the action was successful.
	 * @param bossId The unique identifier for the boss.
	 * @param success The result of the unlock attempt, either {@code true} or {@code false}.
	 */
	public ExAdenLabBossUnlock(int bossId, boolean success)
	{
		_bossId = bossId;
		_success = success;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_ADENLAB_UNLOCK_BOSS.writeId(this, buffer);
		
		buffer.writeInt(_bossId);
		buffer.writeByte((byte) (_success ? 1 : 0));
	}
}
